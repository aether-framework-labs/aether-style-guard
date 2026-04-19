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

import com.google.common.collect.ImmutableSet;
import org.jetbrains.annotations.NotNull;

/**
 * Central registry of nullness-annotation fully-qualified names understood by the Aether Style
 * Guard.
 *
 * <p>The guard recognises nullness annotations from every major Java ecosystem so that a project
 * which already uses Jakarta, JSpecify, the Checker Framework, Spring, FindBugs, Android or
 * Lombok does not have to migrate just to satisfy the guard. The recognised fully-qualified
 * names are exposed as two immutable sets:</p>
 *
 * <ul>
 *   <li>{@link #NOT_NULL_FQNS} &mdash; everything the guard treats as "this reference can never
 *       be {@code null}";</li>
 *   <li>{@link #NULLABLE_FQNS} &mdash; everything the guard treats as "this reference is allowed
 *       to be {@code null}".</li>
 * </ul>
 *
 * <p>When the guard needs to <em>insert</em> an annotation itself (through a
 * {@link com.google.errorprone.fixes.SuggestedFix SuggestedFix}), it defaults to the JetBrains
 * annotations {@link #DEFAULT_NOT_NULL} and {@link #DEFAULT_NULLABLE} because those are the most
 * widely available in existing Java codebases. Individual checkers expose the Error Prone flag
 * {@code -XepOpt:AetherStyleGuard:NotNull=<fqn>} (and the matching
 * {@code -XepOpt:AetherStyleGuard:Nullable=<fqn>}) so that a project can steer the auto-fix
 * towards its preferred flavour without having to rebuild the plugin.</p>
 *
 * <p>This class is a pure constant holder. It is declared {@code final}, has a private
 * constructor and must not be instantiated.</p>
 *
 * @author Erik Pförtner
 * @since 0.1.0
 */
public final class Annotations {

    /**
     * Fully-qualified name of the annotation inserted by auto-fixes for non-null parameters and
     * return values.
     *
     * <p>The default is {@code org.jetbrains.annotations.NotNull}. A project may override it per
     * build via the Error Prone flag
     * {@code -XepOpt:AetherStyleGuard:NotNull=<fqn>}.</p>
     */
    @NotNull
    public static final String DEFAULT_NOT_NULL = "org.jetbrains.annotations.NotNull";

    /**
     * Fully-qualified name of the annotation inserted by auto-fixes for nullable parameters and
     * return values.
     *
     * <p>The default is {@code org.jetbrains.annotations.Nullable}. A project may override it
     * per build via the Error Prone flag
     * {@code -XepOpt:AetherStyleGuard:Nullable=<fqn>}.</p>
     */
    @NotNull
    public static final String DEFAULT_NULLABLE = "org.jetbrains.annotations.Nullable";

    /**
     * Immutable set of fully-qualified names that the guard treats as "non-null" annotations.
     *
     * <p>Any annotation whose fully-qualified name appears in this set satisfies the non-null
     * requirement of both
     * {@link de.splatgames.aether.styleguard.checks.RequireParameterNullness} and
     * {@link de.splatgames.aether.styleguard.checks.RequireMethodReturnNullness}. The set
     * currently contains:</p>
     *
     * <ul>
     *   <li>{@code org.jetbrains.annotations.NotNull}</li>
     *   <li>{@code jakarta.annotation.Nonnull}</li>
     *   <li>{@code javax.annotation.Nonnull}</li>
     *   <li>{@code jakarta.validation.constraints.NotNull}</li>
     *   <li>{@code javax.validation.constraints.NotNull}</li>
     *   <li>{@code edu.umd.cs.findbugs.annotations.NonNull}</li>
     *   <li>{@code androidx.annotation.NonNull}</li>
     *   <li>{@code android.support.annotation.NonNull}</li>
     *   <li>{@code org.checkerframework.checker.nullness.qual.NonNull}</li>
     *   <li>{@code org.springframework.lang.NonNull}</li>
     *   <li>{@code lombok.NonNull}</li>
     *   <li>{@code org.jspecify.annotations.NonNull}</li>
     * </ul>
     */
    @NotNull
    public static final ImmutableSet<String> NOT_NULL_FQNS = ImmutableSet.of(
            "org.jetbrains.annotations.NotNull",
            "jakarta.annotation.Nonnull",
            "javax.annotation.Nonnull",
            "jakarta.validation.constraints.NotNull",
            "javax.validation.constraints.NotNull",
            "edu.umd.cs.findbugs.annotations.NonNull",
            "androidx.annotation.NonNull",
            "android.support.annotation.NonNull",
            "org.checkerframework.checker.nullness.qual.NonNull",
            "org.springframework.lang.NonNull",
            "lombok.NonNull",
            "org.jspecify.annotations.NonNull"
    );

    /**
     * Immutable set of fully-qualified names that the guard treats as "nullable" annotations.
     *
     * <p>Any annotation whose fully-qualified name appears in this set satisfies the nullness
     * requirement of the parameter and return-value checkers. The set currently contains:</p>
     *
     * <ul>
     *   <li>{@code org.jetbrains.annotations.Nullable}</li>
     *   <li>{@code jakarta.annotation.Nullable}</li>
     *   <li>{@code javax.annotation.Nullable}</li>
     *   <li>{@code edu.umd.cs.findbugs.annotations.Nullable}</li>
     *   <li>{@code androidx.annotation.Nullable}</li>
     *   <li>{@code android.support.annotation.Nullable}</li>
     *   <li>{@code org.checkerframework.checker.nullness.qual.Nullable}</li>
     *   <li>{@code org.springframework.lang.Nullable}</li>
     *   <li>{@code org.jspecify.annotations.Nullable}</li>
     * </ul>
     */
    @NotNull
    public static final ImmutableSet<String> NULLABLE_FQNS = ImmutableSet.of(
            "org.jetbrains.annotations.Nullable",
            "jakarta.annotation.Nullable",
            "javax.annotation.Nullable",
            "edu.umd.cs.findbugs.annotations.Nullable",
            "androidx.annotation.Nullable",
            "android.support.annotation.Nullable",
            "org.checkerframework.checker.nullness.qual.Nullable",
            "org.springframework.lang.Nullable",
            "org.jspecify.annotations.Nullable"
    );

    private Annotations() {
        throw new AssertionError("Annotations is a utility class and must not be instantiated");
    }
}
