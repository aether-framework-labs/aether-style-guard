/*
 * Copyright (c) 2026 Splatgames.de Software and Contributors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package de.splatgames.aether.styleguard.util;

import com.google.errorprone.VisitorState;
import com.google.errorprone.util.ASTHelpers;
import com.sun.source.tree.AnnotatedTypeTree;
import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.tools.javac.code.Symbol;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import java.util.List;

/**
 * Detects whether a symbol or a source tree carries a nullness annotation recognised by
 * {@link Annotations}.
 *
 * <p>The helpers accept both {@link Symbol} and {@link Tree} flavours so that callers can pick
 * whichever representation is already in hand inside a
 * {@link com.google.errorprone.bugpatterns.BugChecker BugChecker} match path. All methods are
 * stateless, side-effect free and safe to call from any thread: internally they iterate the
 * annotation mirrors of the supplied element exactly once and compare fully-qualified names
 * against {@link Annotations#NOT_NULL_FQNS} and {@link Annotations#NULLABLE_FQNS}, which is
 * noticeably cheaper than N separate calls to
 * {@link ASTHelpers#hasAnnotation(Symbol, String, VisitorState) ASTHelpers.hasAnnotation}.</p>
 *
 * <p>For method return types the helper {@link #hasAnyReturnNullnessAnnotation(MethodTree,
 * VisitorState)} additionally inspects {@link AnnotatedTypeTree} wrappers so that TYPE_USE
 * annotations (JetBrains, JSpecify, Checker Framework) are detected even when they are not
 * attached to the method symbol itself.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
public final class NullnessAnnotations {

    private NullnessAnnotations() {
        throw new AssertionError("NullnessAnnotations is a utility class and must not be instantiated");
    }

    /**
     * Returns whether the given symbol carries a recognised non-null annotation.
     *
     * <p>The check walks {@link Symbol#getAnnotationMirrors()} once and compares each
     * fully-qualified annotation name against {@link Annotations#NOT_NULL_FQNS}.</p>
     *
     * @param sym the symbol to inspect; may be {@code null}, in which case this method returns
     *            {@code false}
     * @return {@code true} if and only if a recognised non-null annotation is present on the
     * symbol
     * @see Annotations#NOT_NULL_FQNS
     */
    public static boolean hasNotNull(@Nullable final Symbol sym) {
        if (sym == null) {
            return false;
        }
        return matches(sym.getAnnotationMirrors(), Annotations.NOT_NULL_FQNS);
    }

    /**
     * Returns whether the given symbol carries a recognised nullable annotation.
     *
     * <p>The check walks {@link Symbol#getAnnotationMirrors()} once and compares each
     * fully-qualified annotation name against {@link Annotations#NULLABLE_FQNS}.</p>
     *
     * @param sym the symbol to inspect; may be {@code null}, in which case this method returns
     *            {@code false}
     * @return {@code true} if and only if a recognised nullable annotation is present on the
     * symbol
     * @see Annotations#NULLABLE_FQNS
     */
    public static boolean hasNullable(@Nullable final Symbol sym) {
        if (sym == null) {
            return false;
        }
        return matches(sym.getAnnotationMirrors(), Annotations.NULLABLE_FQNS);
    }

    /**
     * Returns whether the given symbol carries either a non-null or a nullable annotation that is
     * recognised by the guard.
     *
     * <p>This is the most common entry point for the parameter and return checkers and is
     * equivalent to {@code hasNotNull(sym) || hasNullable(sym)} but walks the annotation mirrors
     * only once.</p>
     *
     * @param sym the symbol to inspect; may be {@code null}, in which case this method returns
     *            {@code false}
     * @return {@code true} if and only if a recognised nullness annotation is present on the
     * symbol
     */
    public static boolean hasAnyNullnessAnnotation(@Nullable final Symbol sym) {
        if (sym == null) {
            return false;
        }
        final List<? extends AnnotationMirror> mirrors = sym.getAnnotationMirrors();
        return matches(mirrors, Annotations.NOT_NULL_FQNS)
                || matches(mirrors, Annotations.NULLABLE_FQNS);
    }

    /**
     * Returns whether the given variable tree carries any recognised nullness annotation.
     *
     * <p>The helper first consults the resolved {@link Symbol} and, if nothing is found there,
     * also inspects the textual annotation list that precedes the variable declaration in the
     * source. This covers the rare case where the symbol has not yet been fully populated by
     * the compiler but the annotation is still visible as a {@link AnnotationTree} on the
     * modifiers.</p>
     *
     * @param tree  the variable tree (typically a parameter declaration); must not be
     *              {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return {@code true} if a recognised nullness annotation is present on the variable or its
     * modifiers
     */
    public static boolean hasAnyNullnessAnnotation(@NotNull final VariableTree tree,
                                                   @NotNull final VisitorState state) {
        final Symbol sym = ASTHelpers.getSymbol(tree);
        if (hasAnyNullnessAnnotation(sym)) {
            return true;
        }
        return containsNullnessAnnotation(tree.getModifiers().getAnnotations(), state);
    }

    /**
     * Returns whether the given method tree has any recognised nullness annotation on its return
     * value.
     *
     * <p>The check looks in three places, in order:</p>
     *
     * <ol>
     *   <li>the method symbol itself &mdash; this catches classic declaration-level annotations
     *       such as {@code @Nonnull} from {@code jakarta.annotation};</li>
     *   <li>the modifier annotation list on the method tree &mdash; a defensive fallback for
     *       partially populated symbols;</li>
     *   <li>the return-type tree, if it is wrapped in an {@link AnnotatedTypeTree}
     *       &mdash; this catches TYPE_USE annotations such as JetBrains' {@code @NotNull}
     *       placed directly on the return type.</li>
     * </ol>
     *
     * @param tree  the method tree; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return {@code true} if and only if any recognised nullness annotation is present on the
     * return value
     */
    public static boolean hasAnyReturnNullnessAnnotation(@NotNull final MethodTree tree,
                                                         @NotNull final VisitorState state) {
        final Symbol sym = ASTHelpers.getSymbol(tree);
        if (hasAnyNullnessAnnotation(sym)) {
            return true;
        }
        if (containsNullnessAnnotation(tree.getModifiers().getAnnotations(), state)) {
            return true;
        }
        final Tree returnType = tree.getReturnType();
        if (returnType instanceof AnnotatedTypeTree annotated) {
            return containsNullnessAnnotation(annotated.getAnnotations(), state);
        }
        return false;
    }

    private static boolean matches(@NotNull final List<? extends AnnotationMirror> mirrors,
                                   @NotNull final Iterable<String> fqns) {
        for (final AnnotationMirror mirror : mirrors) {
            final String fqn = annotationFqn(mirror);
            if (fqn == null) {
                continue;
            }
            for (final String candidate : fqns) {
                if (candidate.equals(fqn)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    private static String annotationFqn(@NotNull final AnnotationMirror mirror) {
        final Element element = mirror.getAnnotationType().asElement();
        if (element instanceof TypeElement typeElement) {
            return typeElement.getQualifiedName().toString();
        }
        return null;
    }

    private static boolean containsNullnessAnnotation(@NotNull final List<? extends AnnotationTree> annotations,
                                                      @NotNull final VisitorState state) {
        for (final AnnotationTree annotation : annotations) {
            final Symbol sym = ASTHelpers.getSymbol(annotation);
            if (sym == null) {
                continue;
            }
            final String fqn = sym.getQualifiedName().toString();
            if (Annotations.NOT_NULL_FQNS.contains(fqn) || Annotations.NULLABLE_FQNS.contains(fqn)) {
                return true;
            }
        }
        return false;
    }
}
