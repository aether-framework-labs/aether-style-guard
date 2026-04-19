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
import com.sun.source.tree.MethodTree;
import org.jetbrains.annotations.NotNull;

/**
 * Reports a warning when a public or protected method has no Javadoc at all.
 *
 * <p>This checker takes care of the "missing Javadoc" half of the Aether Style Guard Javadoc
 * rule. Incomplete Javadoc &mdash; that is, Javadoc which is present but does not document every
 * parameter or the return value &mdash; is handled by {@link RequireJavadocComplete} at error
 * severity so that the two concerns can be reported at different severities in spite of Error
 * Prone's one-severity-per-{@link BugPattern &#64;BugPattern} limitation.</p>
 *
 * <p>Only public and protected members are inspected. Private and package-private members are
 * intentionally exempt because their API is not part of the contract that downstream users
 * read.</p>
 *
 * <p>The checker does not currently offer an auto-fix &mdash; inserting a meaningful Javadoc
 * stub requires context that the checker cannot reasonably infer.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
@AutoService(BugChecker.class)
@BugPattern(
        summary = "Public and protected methods should have Javadoc",
        severity = BugPattern.SeverityLevel.WARNING,
        linkType = BugPattern.LinkType.CUSTOM,
        link = "https://software.splatgames.de/aether-style-guard/RequireJavadocPresent"
)
public final class RequireJavadocPresent extends AbstractJavadocCheck {

    /**
     * Creates a new instance.
     *
     * <p>Required by Error Prone's reflective loader and therefore must exist with public
     * visibility.</p>
     */
    public RequireJavadocPresent() {
    }

    /**
     * Emits a warning if the inspected method is in scope and has no Javadoc at all.
     *
     * @param tree  the method tree under inspection; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return a {@link Description} when Javadoc is missing on the method; otherwise
     * {@link Description#NO_MATCH}
     */
    @Override
    @NotNull
    public Description matchMethod(@NotNull final MethodTree tree, @NotNull final VisitorState state) {
        if (!this.isInScope(tree, state)) {
            return Description.NO_MATCH;
        }
        if (this.docCommentFor(state) != null) {
            return Description.NO_MATCH;
        }
        return this.describeMatch(tree);
    }
}
