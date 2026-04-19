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
import com.sun.source.tree.VariableTree;
import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import de.splatgames.aether.styleguard.util.Annotations;
import de.splatgames.aether.styleguard.util.GeneratedCodeDetector;
import de.splatgames.aether.styleguard.util.NullnessAnnotations;
import org.jetbrains.annotations.NotNull;

/**
 * Enforces that every reference-type parameter of every method and constructor carries an
 * explicit nullness annotation.
 *
 * <p>The checker walks each method declaration, iterates its value parameters, and reports any
 * parameter that satisfies <em>all</em> of the following:</p>
 *
 * <ul>
 *   <li>the parameter type is a reference type &mdash; primitives are skipped because they can
 *       never be {@code null};</li>
 *   <li>the parameter is not a varargs with a primitive element type &mdash; the compiler
 *       synthesises the backing array at the call site, so an {@code int...} parameter is never
 *       {@code null} under normal invocation and an annotation would only add noise;</li>
 *   <li>the parameter does not yet carry any annotation listed in
 *       {@link Annotations#NOT_NULL_FQNS} or {@link Annotations#NULLABLE_FQNS};</li>
 *   <li>the parameter is not the hidden {@code this} receiver parameter of an inner method;</li>
 *   <li>the enclosing method is not generated code &mdash; see
 *       {@link GeneratedCodeDetector}.</li>
 * </ul>
 *
 * <p>Matches are reported per parameter via
 * {@link VisitorState#reportMatch(Description) VisitorState.reportMatch} so that Error Prone
 * highlights each offender individually. The auto-fix inserts
 * {@link Annotations#DEFAULT_NOT_NULL &#64;NotNull} together with the corresponding import.
 * A project that prefers a different flavour of {@code @NotNull} can override the inserted
 * annotation via the Error Prone flag
 * {@code -XepOpt:AetherStyleGuard:NotNull=<fqn>}.</p>
 *
 * <p>Lambda parameters are intentionally <em>not</em> checked: their types are very often
 * inferred, and placing an annotation before an inferred type is syntactically awkward. A
 * future release may add an opt-in flag for lambdas.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
@AutoService(BugChecker.class)
@BugPattern(
        summary = "Parameters must be annotated with @NotNull or @Nullable",
        severity = BugPattern.SeverityLevel.ERROR,
        linkType = BugPattern.LinkType.CUSTOM,
        link = "https://software.splatgames.de/aether-style-guard/RequireParameterNullness"
)
public final class RequireParameterNullness extends BugChecker implements BugChecker.MethodTreeMatcher {

    @NotNull
    private final String notNullFqn;

    /**
     * Creates a checker with default settings.
     *
     * <p>Required by Error Prone's reflective loader. Delegates to
     * {@link #RequireParameterNullness(ErrorProneFlags)} with an
     * {@link ErrorProneFlags#empty() empty} flag bag.</p>
     */
    public RequireParameterNullness() {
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
    public RequireParameterNullness(@NotNull final ErrorProneFlags flags) {
        this.notNullFqn = flags.get("AetherStyleGuard:NotNull").orElse(Annotations.DEFAULT_NOT_NULL);
    }

    /**
     * Reports any parameter of the inspected method that lacks a recognised nullness
     * annotation.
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
        if (GeneratedCodeDetector.isGenerated(state.getPath(), state)) {
            return Description.NO_MATCH;
        }
        final Symbol.MethodSymbol methodSym = ASTHelpers.getSymbol(tree);
        if (methodSym != null && (methodSym.flags() & Flags.COMPACT_RECORD_CONSTRUCTOR) != 0L) {
            return Description.NO_MATCH;
        }
        for (final VariableTree parameter : tree.getParameters()) {
            if (this.shouldSkipParameter(parameter, state)) {
                continue;
            }
            final SuggestedFix fix = SuggestedFix.builder()
                    .prefixWith(parameter, "@NotNull ")
                    .addImport(this.notNullFqn)
                    .build();
            state.reportMatch(this.describeMatch(parameter, fix));
        }
        return Description.NO_MATCH;
    }

    private boolean shouldSkipParameter(@NotNull final VariableTree parameter,
                                        @NotNull final VisitorState state) {
        if ("this".contentEquals(parameter.getName())) {
            return true;
        }
        final Type type = ASTHelpers.getType(parameter.getType());
        if (type == null || type.isPrimitive()) {
            return true;
        }
        if (isPrimitiveVarargs(parameter, type)) {
            return true;
        }
        return NullnessAnnotations.hasAnyNullnessAnnotation(parameter, state);
    }

    private static boolean isPrimitiveVarargs(@NotNull final VariableTree parameter,
                                              @NotNull final Type type) {
        final Symbol sym = ASTHelpers.getSymbol(parameter);
        if (sym == null || (sym.flags() & Flags.VARARGS) == 0L) {
            return false;
        }
        return type instanceof Type.ArrayType arr
                && arr.elemtype != null
                && arr.elemtype.isPrimitive();
    }
}
