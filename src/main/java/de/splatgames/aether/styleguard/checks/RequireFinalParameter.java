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
import com.google.errorprone.fixes.SuggestedFix;
import com.google.errorprone.matchers.Description;
import com.google.errorprone.util.ASTHelpers;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.VariableTree;
import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.code.Symbol;
import de.splatgames.aether.styleguard.util.GeneratedCodeDetector;
import de.splatgames.aether.styleguard.util.ParameterMutationAnalyzer;
import org.jetbrains.annotations.NotNull;

import javax.lang.model.element.Modifier;

/**
 * Enforces that method and constructor parameters are declared {@code final} whenever they are
 * not reassigned or mutated inside the body.
 *
 * <p>The checker inspects each parameter of a method and reports it if <em>all</em> of the
 * following hold:</p>
 *
 * <ul>
 *   <li>the method is not a <em>compact</em> record constructor &mdash; those do not have an
 *       explicit parameter list in the source, and their synthetic parameters mirror the record
 *       header components, on which {@code final} is not syntactically allowed;</li>
 *   <li>the parameter does not already carry the {@link Modifier#FINAL FINAL} modifier;</li>
 *   <li>the parameter is never reassigned or mutated inside the body &mdash; mutation is
 *       detected by {@link ParameterMutationAnalyzer}, which looks for direct assignment,
 *       compound assignment and pre/post-increment/decrement expressions that target the
 *       parameter. Body-less methods (abstract, interface and native declarations) have no
 *       mutation site, so every parameter is considered non-mutated and the rule still
 *       fires;</li>
 *   <li>the enclosing method is not generated code &mdash; see {@link GeneratedCodeDetector}.
 *       </li>
 * </ul>
 *
 * <p>Abstract, interface and native method declarations are intentionally <em>not</em>
 * exempt: although {@code final} on a body-less parameter has no runtime effect, the rule
 * treats signatures as a documentation contract. Making the keyword mandatory at the
 * declaration site keeps every call site in the codebase visually consistent and removes
 * a drift vector for AI-generated code, which is the whole point of this plugin.</p>
 *
 * <p>Matches are reported per parameter via
 * {@link VisitorState#reportMatch(Description) VisitorState.reportMatch} so that each offender
 * is highlighted individually. The auto-fix inserts {@code final } in front of the parameter
 * declaration.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
@AutoService(BugChecker.class)
@BugPattern(
        summary = "Parameters that are never reassigned must be declared final",
        severity = BugPattern.SeverityLevel.ERROR,
        linkType = BugPattern.LinkType.CUSTOM,
        link = "https://software.splatgames.de/aether-style-guard/RequireFinalParameter"
)
public final class RequireFinalParameter extends BugChecker implements BugChecker.MethodTreeMatcher {

    /**
     * Creates a new checker instance.
     *
     * <p>Error Prone instantiates the checker reflectively via its public no-arg constructor,
     * so this constructor must exist and must be {@code public}.</p>
     */
    public RequireFinalParameter() {
    }

    /**
     * Inspects parameters of the given method and reports any that are not declared
     * {@code final} while also not being reassigned inside the body.
     *
     * <p>Matches are emitted individually via
     * {@link VisitorState#reportMatch(Description)}. The return value is therefore always
     * {@link Description#NO_MATCH} &mdash; callers should not infer "no problems found" from
     * the return value.</p>
     *
     * @param tree  the method tree under inspection; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return always {@link Description#NO_MATCH}; individual parameter matches are reported
     * through {@code state}
     */
    @Override
    @NotNull
    public Description matchMethod(@NotNull final MethodTree tree, @NotNull final VisitorState state) {
        final Symbol.MethodSymbol methodSym = ASTHelpers.getSymbol(tree);
        if (methodSym != null && (methodSym.flags() & Flags.COMPACT_RECORD_CONSTRUCTOR) != 0L) {
            return Description.NO_MATCH;
        }
        if (GeneratedCodeDetector.isGenerated(state.getPath(), state)) {
            return Description.NO_MATCH;
        }
        for (final VariableTree parameter : tree.getParameters()) {
            if (parameter.getModifiers().getFlags().contains(Modifier.FINAL)) {
                continue;
            }
            final Symbol sym = ASTHelpers.getSymbol(parameter);
            if (!(sym instanceof Symbol.VarSymbol varSym)) {
                continue;
            }
            if (ParameterMutationAnalyzer.isReassignedOrMutated(varSym, tree)) {
                continue;
            }
            // Prefix the type (not the whole parameter) so that `final` lands *after* any
            // existing annotations like `@NotNull` / `@Nullable`. The desired source order is
            // `@NotNull final Type name` rather than `final @NotNull Type name`.
            final SuggestedFix fix = SuggestedFix.prefixWith(parameter.getType(), "final ");
            state.reportMatch(this.describeMatch(parameter, fix));
        }
        return Description.NO_MATCH;
    }
}
