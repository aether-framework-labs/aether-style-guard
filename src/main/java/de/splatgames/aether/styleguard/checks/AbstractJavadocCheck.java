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

package de.splatgames.aether.styleguard.checks;

import com.google.errorprone.VisitorState;
import com.google.errorprone.bugpatterns.BugChecker;
import com.google.errorprone.util.ASTHelpers;
import com.sun.source.doctree.DocCommentTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.util.DocTrees;
import com.sun.source.util.JavacTask;
import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.code.Symbol;
import de.splatgames.aether.styleguard.util.GeneratedCodeDetector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.lang.model.element.Modifier;
import java.util.Set;

/**
 * Shared infrastructure for the two Javadoc-related checkers.
 *
 * <p>The checker split between {@link RequireJavadocPresent} (warning, "missing Javadoc") and
 * {@link RequireJavadocComplete} (error, "incomplete Javadoc") is a workaround for Error Prone's
 * one-severity-per-{@link com.google.errorprone.BugPattern BugPattern} limitation. Both
 * checkers rely on the same two building blocks:</p>
 *
 * <ul>
 *   <li>{@link #isInScope(MethodTree, VisitorState)} &mdash; decides whether a given method
 *       should be inspected at all. Only public and protected, non-synthetic, non-generated
 *       methods are in scope.</li>
 *   <li>{@link #docCommentFor(VisitorState)} &mdash; resolves the
 *       {@link DocCommentTree Javadoc comment tree} attached to the method at the current
 *       visitor path, or returns {@code null} when the method has no Javadoc.</li>
 * </ul>
 *
 * <p>This class is package-private and {@code abstract}; it exists purely to share code between
 * the two concrete checkers and is not itself registered with
 * {@link com.google.auto.service.AutoService &#64;AutoService}.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
abstract class AbstractJavadocCheck extends BugChecker implements BugChecker.MethodTreeMatcher {

    /**
     * Creates a new instance. Subclasses inherit this default constructor for Error Prone's
     * reflective loader.
     */
    protected AbstractJavadocCheck() {
    }

    /**
     * Returns whether the given method is in scope for Javadoc checking.
     *
     * <p>Only public and protected methods and constructors are in scope. Synthetic members
     * (for example record accessors or compiler-default constructors) and members inside
     * generated code are excluded because the author has no direct control over their shape.
     * </p>
     *
     * @param tree  the method tree to classify; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return {@code true} if the method should be inspected by Javadoc checks,
     * {@code false} otherwise
     */
    protected final boolean isInScope(@NotNull final MethodTree tree, @NotNull final VisitorState state) {
        final Set<Modifier> modifiers = tree.getModifiers().getFlags();
        if (!modifiers.contains(Modifier.PUBLIC) && !modifiers.contains(Modifier.PROTECTED)) {
            return false;
        }
        final Symbol.MethodSymbol sym = ASTHelpers.getSymbol(tree);
        if (sym == null) {
            return false;
        }
        if ((sym.flags() & Flags.SYNTHETIC) != 0 || (sym.flags() & Flags.GENERATEDCONSTR) != 0) {
            return false;
        }
        return !GeneratedCodeDetector.isGenerated(state.getPath(), state);
    }

    /**
     * Resolves the Javadoc comment tree attached to the method at the current visitor path.
     *
     * <p>The helper obtains a {@link DocTrees} instance from the running
     * {@link JavacTask} and delegates to
     * {@link DocTrees#getDocCommentTree(com.sun.source.util.TreePath)
     * DocTrees.getDocCommentTree}. It returns {@code null} either when the method has no
     * Javadoc attached or when no {@code JavacTask} is available from the current visitor
     * context (which should not happen in practice during a normal compilation).</p>
     *
     * @param state the current visitor state; must not be {@code null}
     * @return the parsed {@link DocCommentTree} for the current method, or {@code null} if no
     * Javadoc is attached
     */
    @Nullable
    protected final DocCommentTree docCommentFor(@NotNull final VisitorState state) {
        final JavacTask task = (JavacTask) state.context.get(JavacTask.class);
        if (task == null) {
            return null;
        }
        final DocTrees docTrees = DocTrees.instance(task);
        return docTrees.getDocCommentTree(state.getPath());
    }
}
