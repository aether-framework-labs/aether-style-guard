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

/**
 * Error Prone {@link com.google.errorprone.bugpatterns.BugChecker BugChecker} implementations
 * that enforce the Aether Style Guard rules.
 *
 * <p>Each checker in this package is registered with Error Prone via
 * {@link com.google.auto.service.AutoService &#64;AutoService} and becomes active automatically
 * when the plugin JAR is placed on the {@code annotationProcessorPath} of the javac compiler
 * plugin. The full set of rules enforced here is:</p>
 *
 * <ol>
 *   <li>{@link de.splatgames.aether.styleguard.checks.RequireThisPrefix} &mdash; every
 *       instance-field access must be qualified with {@code this.} (error, auto-fixable).</li>
 *   <li>{@link de.splatgames.aether.styleguard.checks.RequireParameterNullness} &mdash; every
 *       reference-type parameter must carry {@code @NotNull} or {@code @Nullable} (error,
 *       auto-fixable).</li>
 *   <li>{@link de.splatgames.aether.styleguard.checks.RequireFinalParameter} &mdash; every
 *       parameter that is not reassigned inside the body must be declared {@code final} (error,
 *       auto-fixable).</li>
 *   <li>{@link de.splatgames.aether.styleguard.checks.RequireMethodReturnNullness} &mdash; every
 *       non-void, non-primitive method return value must carry {@code @NotNull} or
 *       {@code @Nullable} (error, auto-fixable).</li>
 *   <li>{@link de.splatgames.aether.styleguard.checks.RequireJavadocPresent} &mdash; public and
 *       protected methods should have a Javadoc comment (warning).</li>
 *   <li>{@link de.splatgames.aether.styleguard.checks.RequireJavadocComplete} &mdash; any Javadoc
 *       on a public or protected method must document every value parameter and the return
 *       value (error).</li>
 * </ol>
 *
 * <p>The Javadoc rule is intentionally split across two checkers
 * ({@link de.splatgames.aether.styleguard.checks.RequireJavadocPresent RequireJavadocPresent}
 * and
 * {@link de.splatgames.aether.styleguard.checks.RequireJavadocComplete RequireJavadocComplete})
 * because Error Prone allows only a single severity per
 * {@link com.google.errorprone.BugPattern &#64;BugPattern}. The two checkers share an
 * abstract base class, {@code AbstractJavadocCheck}, that encapsulates the scope test and the
 * Javadoc-resolution plumbing.</p>
 *
 * @since 0.1.0
 */
package de.splatgames.aether.styleguard.checks;
