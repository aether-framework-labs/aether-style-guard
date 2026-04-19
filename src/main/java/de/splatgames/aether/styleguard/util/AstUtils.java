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

import com.sun.source.tree.BlockTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.TreePath;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.lang.model.element.Modifier;

/**
 * Small, stateless helpers for navigating and classifying trees encountered during style-guard
 * checks.
 *
 * <p>The helpers answer two recurring questions asked by several checkers:</p>
 *
 * <ul>
 *   <li><em>"Am I inside a static execution context?"</em> &mdash; see
 *       {@link #isInStaticContext(TreePath)}. A lambda body is <em>not</em> static just because
 *       it lives inside an instance method; this helper returns {@code true} only for the three
 *       truly static contexts recognised by the Java Language Specification: a {@code static}
 *       method, a {@code static} initializer block, and the initializer expression of a
 *       {@code static} field.</li>
 *   <li><em>"Which class encloses the current tree?"</em> &mdash; see
 *       {@link #enclosingClass(TreePath)}, which walks the path upwards until it hits the first
 *       {@link ClassTree}.</li>
 * </ul>
 *
 * <p>This class is declared {@code final}, has a private constructor and must not be
 * instantiated.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
public final class AstUtils {

    private AstUtils() {
        throw new AssertionError("AstUtils is a utility class and must not be instantiated");
    }

    /**
     * Determines whether the given tree path is located inside a static execution context.
     *
     * <p>Only the following three contexts are considered "static":</p>
     *
     * <ul>
     *   <li>a {@code static} method &mdash; the nearest enclosing {@link MethodTree} has the
     *       {@link Modifier#STATIC STATIC} modifier;</li>
     *   <li>the initializer expression of a {@code static} field &mdash; the path contains a
     *       {@link VariableTree} whose immediate parent is a {@link ClassTree} and that carries
     *       the {@code STATIC} modifier;</li>
     *   <li>a {@code static} initializer block &mdash; the path contains a {@link BlockTree}
     *       whose immediate parent is a {@link ClassTree} (the JLS rules guarantee that such
     *       blocks are always static initializers).</li>
     * </ul>
     *
     * <p>Lambdas and anonymous classes inherit the execution context of the code that created
     * them. This helper therefore walks <em>through</em> lambda and anonymous-class boundaries
     * and only stops at the enclosing method or field.</p>
     *
     * @param path the tree path to inspect; must not be {@code null}
     * @return {@code true} if the path is located inside a static execution context,
     * {@code false} otherwise
     */
    public static boolean isInStaticContext(@NotNull final TreePath path) {
        TreePath current = path;
        while (current != null) {
            final Tree leaf = current.getLeaf();
            if (leaf instanceof MethodTree method) {
                return method.getModifiers().getFlags().contains(Modifier.STATIC);
            }
            if (leaf instanceof VariableTree variable && current.getParentPath() != null
                    && current.getParentPath().getLeaf() instanceof ClassTree) {
                return variable.getModifiers().getFlags().contains(Modifier.STATIC);
            }
            if (leaf instanceof BlockTree && current.getParentPath() != null
                    && current.getParentPath().getLeaf() instanceof ClassTree classTree) {
                for (final Tree member : classTree.getMembers()) {
                    if (member == leaf) {
                        return true;
                    }
                }
            }
            current = current.getParentPath();
        }
        return false;
    }

    /**
     * Returns the nearest enclosing {@link ClassTree} for the given path.
     *
     * <p>The walk starts at the leaf of {@code path} and moves upwards towards the compilation
     * unit. The first {@code ClassTree} encountered is returned. If the path is not currently
     * located inside any class declaration (which is unusual but possible for top-level
     * metadata trees), {@code null} is returned.</p>
     *
     * @param path the tree path to inspect; must not be {@code null}
     * @return the nearest enclosing class tree, or {@code null} if the path is not inside a
     * class declaration
     */
    @Nullable
    public static ClassTree enclosingClass(@NotNull final TreePath path) {
        TreePath current = path;
        while (current != null) {
            if (current.getLeaf() instanceof ClassTree classTree) {
                return classTree;
            }
            current = current.getParentPath();
        }
        return null;
    }
}
