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
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Symbol;
import de.splatgames.aether.styleguard.util.AstUtils;
import de.splatgames.aether.styleguard.util.GeneratedCodeDetector;
import org.jetbrains.annotations.NotNull;

import javax.lang.model.element.ElementKind;

/**
 * Enforces that instance fields are always accessed through an explicit {@code this.} prefix.
 *
 * <p>Qualifying every instance-field read and write with {@code this.} makes code uniform and
 * removes the ambiguity between parameters, local variables and field accesses at the call
 * site. This is especially valuable for AI-generated code where the model often has only local
 * context to work with. For example, the checker rewrites:</p>
 *
 * <pre>{@code
 * class Foo {
 *     int x;
 *     int read() { return x; }
 * }
 * }</pre>
 *
 * <p>into:</p>
 *
 * <pre>{@code
 * class Foo {
 *     int x;
 *     int read() { return this.x; }
 * }
 * }</pre>
 *
 * <p>The following cases are deliberately <em>not</em> reported:</p>
 *
 * <ul>
 *   <li>accesses to {@code static} fields &mdash; a {@code this.} prefix would be misleading;</li>
 *   <li>accesses inside a {@code static} execution context (a {@code static} method, block, or
 *       field initializer);</li>
 *   <li>accesses to fields of an outer class from an inner class &mdash; here the correct
 *       qualifier would be {@code Outer.this.} instead of plain {@code this.}, which is out of
 *       scope for this first checker iteration;</li>
 *   <li>accesses inside generated code (Lombok, annotation processors, &hellip;).</li>
 * </ul>
 *
 * <p>The checker reports matches with severity {@link BugPattern.SeverityLevel#ERROR ERROR} and
 * provides a one-shot auto-fix that inserts {@code this.} in front of the offending identifier.
 * </p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
@AutoService(BugChecker.class)
@BugPattern(
        summary = "Instance field accesses must be qualified with 'this.'",
        severity = BugPattern.SeverityLevel.ERROR,
        linkType = BugPattern.LinkType.CUSTOM,
        link = "https://software.splatgames.de/aether-style-guard/RequireThisPrefix"
)
public final class RequireThisPrefix extends BugChecker implements BugChecker.IdentifierTreeMatcher {

    /**
     * Creates a new checker instance.
     *
     * <p>Error Prone instantiates the checker reflectively via its public no-arg constructor,
     * so this constructor must exist and must be {@code public}.</p>
     */
    public RequireThisPrefix() {
    }

    /**
     * Matches identifier trees that reference an instance field of the enclosing class without
     * a {@code this.} qualifier and reports them with an auto-fix.
     *
     * <p>The method skips identifiers that are not instance-field references, identifiers in a
     * static execution context, identifiers in generated code, and the special {@code this}
     * and {@code super} keywords.</p>
     *
     * @param tree  the identifier tree under inspection; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return a {@link Description} with an auto-fix when the identifier requires a
     * {@code this.} prefix; otherwise {@link Description#NO_MATCH}
     */
    @Override
    @NotNull
    public Description matchIdentifier(@NotNull final IdentifierTree tree, @NotNull final VisitorState state) {
        if ("this".contentEquals(tree.getName()) || "super".contentEquals(tree.getName())) {
            return Description.NO_MATCH;
        }
        final Symbol sym = ASTHelpers.getSymbol(tree);
        if (sym == null || sym.getKind() != ElementKind.FIELD) {
            return Description.NO_MATCH;
        }
        if (sym.isStatic()) {
            return Description.NO_MATCH;
        }
        final TreePath path = state.getPath();
        if (AstUtils.isInStaticContext(path)) {
            return Description.NO_MATCH;
        }
        final ClassTree enclosingClass = AstUtils.enclosingClass(path);
        if (enclosingClass == null) {
            return Description.NO_MATCH;
        }
        final Symbol enclosingClassSymbol = ASTHelpers.getSymbol(enclosingClass);
        if (enclosingClassSymbol == null || !sym.owner.equals(enclosingClassSymbol)) {
            return Description.NO_MATCH;
        }
        if (GeneratedCodeDetector.isGenerated(path, state)) {
            return Description.NO_MATCH;
        }
        final SuggestedFix fix = SuggestedFix.prefixWith(tree, "this.");
        return this.describeMatch(tree, fix);
    }
}
