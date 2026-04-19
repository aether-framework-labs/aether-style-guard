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
 * Aether Style Guard &mdash; an Error Prone compiler plugin that enforces strict coding rules as
 * guard rails for AI-generated Java code.
 *
 * <p>The plugin installs a small, focused set of
 * {@link com.google.errorprone.bugpatterns.BugChecker BugChecker}s that turn a handful of
 * stylistic conventions into compile-time diagnostics:</p>
 *
 * <ul>
 *   <li>every instance-field access must be qualified with {@code this.};</li>
 *   <li>every reference-type method or constructor parameter must carry an explicit
 *       {@code @NotNull} or {@code @Nullable} annotation;</li>
 *   <li>every parameter that is never reassigned must be declared {@code final};</li>
 *   <li>every non-void, non-primitive method return value must carry a nullness annotation;</li>
 *   <li>every public or protected method should have a Javadoc comment, and any Javadoc that is
 *       present must document every parameter and the return value.</li>
 * </ul>
 *
 * <p>The checkers live in {@link de.splatgames.aether.styleguard.checks} and rely on the shared
 * helpers in {@link de.splatgames.aether.styleguard.util}. The plugin itself dogfoods every rule
 * it enforces &mdash; its own source tree is verified with the {@code selfcheck} Maven profile
 * after each release build.</p>
 *
 * @since 0.1.0
 */
package de.splatgames.aether.styleguard;
