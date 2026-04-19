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

import com.google.errorprone.util.ASTHelpers;
import com.sun.source.tree.AssignmentTree;
import com.sun.source.tree.CompoundAssignmentTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.UnaryTree;
import com.sun.source.util.TreeScanner;
import com.sun.tools.javac.code.Symbol;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Scans a method body to determine whether a specific parameter is reassigned or mutated in
 * place.
 *
 * <p>A parameter is considered mutated if any of the following occurs anywhere inside the
 * method body:</p>
 *
 * <ul>
 *   <li>direct assignment &mdash; {@code p = &hellip;};</li>
 *   <li>compound assignment &mdash; {@code p += &hellip;}, {@code p -= &hellip;},
 *       {@code p *= &hellip;} and friends;</li>
 *   <li>pre- or post-increment/decrement &mdash; {@code p++}, {@code ++p}, {@code p--},
 *       {@code --p}.</li>
 * </ul>
 *
 * <p>This information feeds
 * {@link de.splatgames.aether.styleguard.checks.RequireFinalParameter}: only parameters that are
 * <em>never</em> mutated are required to be declared {@code final}.</p>
 *
 * <p>Mutations inside nested lambdas or anonymous classes are naturally irrelevant: captures of
 * an outer parameter are already implicitly {@code final} and the Java compiler rejects any
 * attempt to reassign them before the style guard ever runs. The scanner therefore deliberately
 * does not stop at lambda boundaries &mdash; any occurrence that survived javac cannot be a
 * capture, which means treating it as a mutation of the outer parameter is still correct.</p>
 *
 * <p>This class is declared {@code final}, has a private constructor and must not be
 * instantiated.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
public final class ParameterMutationAnalyzer {

    private ParameterMutationAnalyzer() {
        throw new AssertionError("ParameterMutationAnalyzer is a utility class and must not be instantiated");
    }

    /**
     * Returns whether the given parameter symbol is reassigned or mutated anywhere inside the
     * body of the supplied method.
     *
     * <p>The method returns {@code false} for abstract, interface and native methods (those have
     * no body) because there is no possible mutation site to inspect.</p>
     *
     * @param parameter the parameter symbol to look for; must not be {@code null}
     * @param method    the enclosing method tree; must not be {@code null}
     * @return {@code true} if the parameter is mutated anywhere inside the method body,
     * {@code false} if the body is absent or no mutation occurs
     */
    public static boolean isReassignedOrMutated(@NotNull final Symbol.VarSymbol parameter,
                                                @NotNull final MethodTree method) {
        if (method.getBody() == null) {
            return false;
        }
        final MutationScanner scanner = new MutationScanner(parameter);
        final Boolean result = scanner.scan(method.getBody(), null);
        return Boolean.TRUE.equals(result);
    }

    /**
     * Internal {@link TreeScanner} that walks a method body and returns {@link Boolean#TRUE} as
     * soon as it encounters a mutation of the tracked parameter.
     */
    private static final class MutationScanner extends TreeScanner<Boolean, Void> {

        @NotNull
        private final Symbol.VarSymbol target;

        private MutationScanner(@NotNull final Symbol.VarSymbol target) {
            this.target = target;
        }

        /**
         * Visits an assignment expression and short-circuits with {@link Boolean#TRUE} if the
         * left-hand side is the tracked parameter.
         *
         * @param node   the assignment tree; must not be {@code null}
         * @param unused the second visitor state slot inherited from {@link TreeScanner} that is
         *               not used by this scanner; may be {@code null}
         * @return {@link Boolean#TRUE} if this assignment targets the tracked parameter,
         * otherwise the recursive scan of the children
         */
        @Override
        @Nullable
        public Boolean visitAssignment(@NotNull final AssignmentTree node, @Nullable final Void unused) {
            if (this.matches(node.getVariable())) {
                return Boolean.TRUE;
            }
            return super.visitAssignment(node, unused);
        }

        /**
         * Visits a compound assignment expression (such as {@code p += 1}) and short-circuits
         * with {@link Boolean#TRUE} if the left-hand side is the tracked parameter.
         *
         * @param node   the compound assignment tree; must not be {@code null}
         * @param unused the second visitor state slot inherited from {@link TreeScanner} that is
         *               not used by this scanner; may be {@code null}
         * @return {@link Boolean#TRUE} if this compound assignment targets the tracked
         * parameter, otherwise the recursive scan of the children
         */
        @Override
        @Nullable
        public Boolean visitCompoundAssignment(@NotNull final CompoundAssignmentTree node,
                                               @Nullable final Void unused) {
            if (this.matches(node.getVariable())) {
                return Boolean.TRUE;
            }
            return super.visitCompoundAssignment(node, unused);
        }

        /**
         * Visits a unary expression and short-circuits with {@link Boolean#TRUE} if the
         * expression is a pre- or post-increment/decrement of the tracked parameter. All other
         * unary expressions are treated as non-mutating and delegated to the default scanner.
         *
         * @param node   the unary tree; must not be {@code null}
         * @param unused the second visitor state slot inherited from {@link TreeScanner} that is
         *               not used by this scanner; may be {@code null}
         * @return {@link Boolean#TRUE} if this unary expression mutates the tracked parameter,
         * otherwise the recursive scan of the children
         */
        @Override
        @Nullable
        public Boolean visitUnary(@NotNull final UnaryTree node, @Nullable final Void unused) {
            switch (node.getKind()) {
                case POSTFIX_INCREMENT:
                case PREFIX_INCREMENT:
                case POSTFIX_DECREMENT:
                case PREFIX_DECREMENT:
                    if (this.matches(node.getExpression())) {
                        return Boolean.TRUE;
                    }
                    break;
                default:
                    break;
            }
            return super.visitUnary(node, unused);
        }

        /**
         * Combines two sibling scan results with a logical OR so that a mutation found in either
         * subtree propagates upwards through the visitor.
         *
         * @param left  the result from the first subtree; may be {@code null}, which is
         *              interpreted as "no mutation found"
         * @param right the result from the second subtree; may be {@code null}, which is
         *              interpreted as "no mutation found"
         * @return {@link Boolean#TRUE} if either argument is {@link Boolean#TRUE}, otherwise
         * {@link Boolean#FALSE}
         */
        @Override
        @NotNull
        public Boolean reduce(@Nullable final Boolean left, @Nullable final Boolean right) {
            return Boolean.TRUE.equals(left) || Boolean.TRUE.equals(right);
        }

        private boolean matches(@NotNull final Tree expression) {
            final Symbol sym = ASTHelpers.getSymbol(expression);
            return sym != null && sym.equals(this.target);
        }
    }
}
