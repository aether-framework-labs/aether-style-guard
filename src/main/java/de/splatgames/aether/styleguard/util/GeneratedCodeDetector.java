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
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Symbol;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;

/**
 * Detects source elements produced by well-known code generators.
 *
 * <p>The style guard deliberately skips generated code because the human author has no direct
 * control over its shape: demanding {@code this.}-qualified field reads, nullness annotations,
 * or complete Javadoc on machine-generated members would be pointless noise. The detector
 * currently recognises the following marker annotations:</p>
 *
 * <ul>
 *   <li>{@code @lombok.Generated} &mdash; emitted by the Lombok annotation processor for every
 *       method it generates;</li>
 *   <li>{@code @javax.annotation.processing.Generated} &mdash; the standard Java SE marker
 *       shipped with JDK 9 and later;</li>
 *   <li>{@code @javax.annotation.Generated} &mdash; the legacy JSR-250 marker still emitted by
 *       some tooling.</li>
 * </ul>
 *
 * <p>A source element is considered generated if the marker is present either on the element
 * itself or on any enclosing class. This matches the typical Lombok case where the
 * {@code @Generated} marker sits on a generated method directly, as well as the
 * {@code @Generated}-on-the-class convention used by many annotation processors.</p>
 *
 * <p>This class is declared {@code final}, has a private constructor and must not be
 * instantiated.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
public final class GeneratedCodeDetector {

    @NotNull
    private static final String LOMBOK_GENERATED = "lombok.Generated";

    @NotNull
    private static final String JAKARTA_GENERATED = "javax.annotation.processing.Generated";

    @NotNull
    private static final String JAVAX_GENERATED = "javax.annotation.Generated";

    private GeneratedCodeDetector() {
        throw new AssertionError("GeneratedCodeDetector is a utility class and must not be instantiated");
    }

    /**
     * Returns whether the element at the given tree path is generated code.
     *
     * <p>The method walks {@code path} upwards from the current leaf and returns {@code true}
     * as soon as it finds a {@link MethodTree} or {@link ClassTree} whose symbol carries one
     * of the recognised {@code @Generated} marker annotations.</p>
     *
     * @param path  the tree path of the element to inspect; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return {@code true} if the element at the path or any of its enclosing classes or
     * methods is marked as generated, {@code false} otherwise
     */
    public static boolean isGenerated(@NotNull final TreePath path, @NotNull final VisitorState state) {
        TreePath current = path;
        while (current != null) {
            final Tree leaf = current.getLeaf();
            if (leaf instanceof MethodTree method && hasGeneratedMarker(ASTHelpers.getSymbol(method))) {
                return true;
            }
            if (leaf instanceof ClassTree classTree && hasGeneratedMarker(ASTHelpers.getSymbol(classTree))) {
                return true;
            }
            current = current.getParentPath();
        }
        return false;
    }

    private static boolean hasGeneratedMarker(@Nullable final Symbol sym) {
        if (sym == null) {
            return false;
        }
        for (final AnnotationMirror mirror : sym.getAnnotationMirrors()) {
            final String fqn = fqn(mirror);
            if (fqn == null) {
                continue;
            }
            if (LOMBOK_GENERATED.equals(fqn) || JAKARTA_GENERATED.equals(fqn) || JAVAX_GENERATED.equals(fqn)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static String fqn(@NotNull final AnnotationMirror mirror) {
        final Element element = mirror.getAnnotationType().asElement();
        if (element instanceof TypeElement typeElement) {
            return typeElement.getQualifiedName().toString();
        }
        return null;
    }
}
