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

import com.google.auto.service.AutoService;
import com.google.errorprone.BugPattern;
import com.google.errorprone.VisitorState;
import com.google.errorprone.bugpatterns.BugChecker;
import com.google.errorprone.matchers.Description;
import com.google.errorprone.util.ASTHelpers;
import com.sun.source.doctree.DocCommentTree;
import com.sun.source.doctree.DocTree;
import com.sun.source.doctree.ParamTree;
import com.sun.source.doctree.ReturnTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import org.jetbrains.annotations.NotNull;

import javax.lang.model.type.TypeKind;
import java.io.Serial;
import java.util.HashSet;
import java.util.Set;

/**
 * Reports an error when a public or protected method carries Javadoc that is missing a
 * {@code @param} tag for any of its value parameters, or a {@code @return} tag when the return
 * type is non-void.
 *
 * <p>Methods without <em>any</em> Javadoc are intentionally ignored here and reported by
 * {@link RequireJavadocPresent} at a softer severity (warning). The deliberate split between
 * the two checkers is a workaround for Error Prone's
 * one-severity-per-{@link BugPattern &#64;BugPattern} limitation.</p>
 *
 * <p>The checker explicitly does <em>not</em> honour {@code {@inheritDoc}} as a substitute for
 * missing tags: overrides must repeat {@code @param} and {@code @return} to remain
 * self-documenting. This is a conscious choice driven by the style guard's goal of producing
 * AI-friendly Javadoc where every method can be understood in isolation.</p>
 *
 * <p>Only value parameters are inspected. Type parameters declared via {@code @param <T>} are
 * currently ignored; a future release may tighten this if the need arises.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
@AutoService(BugChecker.class)
@BugPattern(
        summary = "Javadoc on public and protected methods must document every parameter and the return value",
        severity = BugPattern.SeverityLevel.ERROR,
        linkType = BugPattern.LinkType.CUSTOM,
        link = "https://software.splatgames.de/aether-style-guard/RequireJavadocComplete"
)
public final class RequireJavadocComplete extends AbstractJavadocCheck {

    /**
     * Serial version UID for serialization compatibility with Error Prone's
     * {@link BugChecker} base class.
     */
    @Serial
    private static final long serialVersionUID = -7474487737457162454L;

    /**
     * Creates a new instance.
     *
     * <p>Required by Error Prone's reflective loader and therefore must exist with public
     * visibility.</p>
     */
    public RequireJavadocComplete() {
    }

    /**
     * Inspects the Javadoc of the given method and reports any missing {@code @param} or
     * {@code @return} tags.
     *
     * <p>The method first walks the doc comment's block tags to build a set of documented
     * parameter names and to discover whether a {@code @return} tag is present. It then
     * compares that set against the method's declared value parameters, and finally checks the
     * {@code @return} requirement for non-void, non-constructor methods.</p>
     *
     * @param tree  the method tree under inspection; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return a {@link Description} when the Javadoc is incomplete; otherwise
     * {@link Description#NO_MATCH}
     */
    @Override
    @NotNull
    public Description matchMethod(@NotNull final MethodTree tree, @NotNull final VisitorState state) {
        if (!this.isInScope(tree, state)) {
            return Description.NO_MATCH;
        }
        final DocCommentTree doc = this.docCommentFor(state);
        if (doc == null) {
            return Description.NO_MATCH;
        }
        final Set<String> documentedParams = new HashSet<>();
        boolean hasReturnTag = false;
        for (final DocTree blockTag : doc.getBlockTags()) {
            if (blockTag instanceof ParamTree paramTree && !paramTree.isTypeParameter()) {
                documentedParams.add(paramTree.getName().getName().toString());
            } else if (blockTag instanceof ReturnTree) {
                hasReturnTag = true;
            }
        }
        for (final VariableTree parameter : tree.getParameters()) {
            if (!documentedParams.contains(parameter.getName().toString())) {
                return this.describeMatch(tree);
            }
        }
        if (this.needsReturnTag(tree) && !hasReturnTag) {
            return this.describeMatch(tree);
        }
        return Description.NO_MATCH;
    }

    private boolean needsReturnTag(@NotNull final MethodTree tree) {
        final Symbol.MethodSymbol sym = ASTHelpers.getSymbol(tree);
        if (sym == null || sym.isConstructor()) {
            return false;
        }
        final Tree returnType = tree.getReturnType();
        if (returnType == null) {
            return false;
        }
        final Type type = ASTHelpers.getType(returnType);
        return type != null && type.getKind() != TypeKind.VOID;
    }
}
