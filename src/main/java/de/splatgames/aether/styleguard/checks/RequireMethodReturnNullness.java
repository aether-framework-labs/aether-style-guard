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
import com.google.errorprone.ErrorProneFlags;
import com.google.errorprone.VisitorState;
import com.google.errorprone.bugpatterns.BugChecker;
import com.google.errorprone.fixes.SuggestedFix;
import com.google.errorprone.matchers.Description;
import com.google.errorprone.util.ASTHelpers;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.tree.JCTree;
import de.splatgames.aether.styleguard.util.Annotations;
import de.splatgames.aether.styleguard.util.GeneratedCodeDetector;
import de.splatgames.aether.styleguard.util.NullnessAnnotations;
import org.jetbrains.annotations.NotNull;

import javax.lang.model.type.TypeKind;

/**
 * Enforces that every non-void, non-primitive method return value carries an explicit nullness
 * annotation on the method declaration.
 *
 * <p>The checker inspects every method declaration it sees and reports the method when
 * <em>all</em> of the following are true:</p>
 *
 * <ul>
 *   <li>the method is not a constructor &mdash; constructors implicitly return the
 *       newly-constructed instance and never return {@code null};</li>
 *   <li>the method is not synthetic &mdash; javac-generated accessors such as the record
 *       accessors are skipped because the author cannot influence their annotations
 *       directly;</li>
 *   <li>the method is not located inside generated code &mdash; see
 *       {@link GeneratedCodeDetector};</li>
 *   <li>the return type is neither {@code void} nor a primitive;</li>
 *   <li>no annotation listed in {@link Annotations#NOT_NULL_FQNS} or
 *       {@link Annotations#NULLABLE_FQNS} is present on the method symbol or on the return-type
 *       tree (the latter case handles TYPE_USE annotations such as JetBrains' {@code @NotNull}).
 *       </li>
 * </ul>
 *
 * <p>The auto-fix inserts the configured non-null annotation
 * (default: JetBrains {@link Annotations#DEFAULT_NOT_NULL &#64;NotNull}) in front of the
 * return-type tree together with the matching import. Projects that prefer a different
 * flavour can override the inserted annotation with the Error Prone flag
 * {@code -XepOpt:AetherStyleGuard:NotNull=<fqn>}.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
@AutoService(BugChecker.class)
@BugPattern(
        summary = "Methods with a non-void reference return type must be annotated with @NotNull or @Nullable",
        severity = BugPattern.SeverityLevel.ERROR,
        linkType = BugPattern.LinkType.CUSTOM,
        link = "https://software.splatgames.de/aether-style-guard/RequireMethodReturnNullness"
)
public final class RequireMethodReturnNullness extends BugChecker implements BugChecker.MethodTreeMatcher {

    @NotNull
    private final String notNullFqn;

    /**
     * Creates a checker with default settings.
     *
     * <p>Required by Error Prone's reflective loader. Delegates to
     * {@link #RequireMethodReturnNullness(ErrorProneFlags)} with an
     * {@link ErrorProneFlags#empty() empty} flag bag.</p>
     */
    public RequireMethodReturnNullness() {
        this(ErrorProneFlags.empty());
    }

    /**
     * Creates a checker with the supplied Error Prone flags.
     *
     * <p>Error Prone invokes this constructor when flags are present on the command line. The
     * constructor reads {@code -XepOpt:AetherStyleGuard:NotNull} and falls back to
     * {@link Annotations#DEFAULT_NOT_NULL} when the flag is not set.</p>
     *
     * @param flags the Error Prone flag bag provided by the compiler plugin; must not be
     *              {@code null}
     */
    public RequireMethodReturnNullness(@NotNull final ErrorProneFlags flags) {
        this.notNullFqn = flags.get("AetherStyleGuard:NotNull").orElse(Annotations.DEFAULT_NOT_NULL);
    }

    /**
     * Inspects the given method and reports a missing nullness annotation on its return type.
     *
     * @param tree  the method tree under inspection; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return a {@link Description} carrying an auto-fix when the return annotation is missing;
     * otherwise {@link Description#NO_MATCH}
     */
    @Override
    @NotNull
    public Description matchMethod(@NotNull final MethodTree tree, @NotNull final VisitorState state) {
        final Symbol.MethodSymbol sym = ASTHelpers.getSymbol(tree);
        if (sym == null) {
            return Description.NO_MATCH;
        }
        if (sym.isConstructor()) {
            return Description.NO_MATCH;
        }
        if ((sym.flags() & Flags.SYNTHETIC) != 0 || (sym.flags() & Flags.GENERATEDCONSTR) != 0) {
            return Description.NO_MATCH;
        }
        if (GeneratedCodeDetector.isGenerated(state.getPath(), state)) {
            return Description.NO_MATCH;
        }
        final Tree returnTypeTree = tree.getReturnType();
        if (returnTypeTree == null) {
            return Description.NO_MATCH;
        }
        final Type returnType = ASTHelpers.getType(returnTypeTree);
        if (returnType == null || returnType.getKind() == TypeKind.VOID || returnType.isPrimitive()) {
            return Description.NO_MATCH;
        }
        if (NullnessAnnotations.hasAnyReturnNullnessAnnotation(tree, state)) {
            return Description.NO_MATCH;
        }
        // Prefer the declaration-level location: insert `@NotNull\n<indent>` before the whole
        // method tree so the annotation lives on its own line above the method, matching the
        // JDK's own style (`@Override\npublic Foo foo()`) rather than squeezing it into the
        // middle of the signature as `public @NotNull Foo foo()`. For compact one-liner
        // methods (multiple declarations on the same source line) we fall back to an inline
        // `@NotNull ` prefix so the single-line style is preserved.
        final SuggestedFix fix = SuggestedFix.builder()
                .prefixWith(tree, annotationInsertion(tree, state))
                .addImport(this.notNullFqn)
                .build();
        return this.describeMatch(tree, fix);
    }

    /**
     * Computes the exact text the auto-fix should prepend to the method tree in order to place
     * the {@code @NotNull} annotation on its own line above the method. Falls back to an inline
     * {@code "@NotNull "} prefix when the method starts mid-line (which happens for compact
     * one-liner methods and other non-canonical layouts).
     *
     * @param tree  the method tree about to be patched; must not be {@code null}
     * @param state the current visitor state; must not be {@code null}
     * @return the string to insert at the start of the method tree
     */
    @NotNull
    private static String annotationInsertion(@NotNull final MethodTree tree, @NotNull final VisitorState state) {
        final int startPos = ((JCTree) tree).getStartPosition();
        if (startPos < 0) {
            return "@NotNull ";
        }
        final CharSequence source = state.getSourceCode();
        if (source == null) {
            return "@NotNull ";
        }
        int lineStart = startPos;
        while (lineStart > 0 && source.charAt(lineStart - 1) != '\n') {
            lineStart--;
        }
        for (int cursor = lineStart; cursor < startPos; cursor++) {
            final char ch = source.charAt(cursor);
            if (ch != ' ' && ch != '\t') {
                return "@NotNull ";
            }
        }
        final String indent = source.subSequence(lineStart, startPos).toString();
        return "@NotNull\n" + indent;
    }
}
