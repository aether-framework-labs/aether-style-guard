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
 * Utility classes shared by the Aether Style Guard checkers.
 *
 * <p>The classes in this package provide the stateless building blocks that every checker in
 * {@link de.splatgames.aether.styleguard.checks} reuses:</p>
 *
 * <ul>
 *   <li>{@link de.splatgames.aether.styleguard.util.Annotations} &mdash; central registry of every
 *       nullness-annotation fully-qualified name understood by the guard, plus the defaults that
 *       auto-fixes insert when no explicit choice exists.</li>
 *   <li>{@link de.splatgames.aether.styleguard.util.NullnessAnnotations} &mdash; detection helpers
 *       that answer "does this symbol or tree carry {@code @NotNull} or {@code @Nullable}?" with
 *       a single pass over the annotation mirrors.</li>
 *   <li>{@link de.splatgames.aether.styleguard.util.AstUtils} &mdash; tree-path navigation and
 *       classification helpers (enclosing class, static context, &hellip;).</li>
 *   <li>{@link de.splatgames.aether.styleguard.util.ParameterMutationAnalyzer} &mdash; a
 *       {@link com.sun.source.util.TreeScanner TreeScanner} that decides whether a particular
 *       method parameter is reassigned or mutated anywhere inside its method body.</li>
 *   <li>{@link de.splatgames.aether.styleguard.util.GeneratedCodeDetector} &mdash; filters out
 *       source elements produced by well-known code generators such as Lombok or annotation
 *       processors so that the checkers do not flag machine-generated members.</li>
 * </ul>
 *
 * <p>All types in this package are stateless, thread-safe and not part of the public plugin API.
 * They may be adjusted without notice between releases.</p>
 *
 * @since 0.1.0
 */
package de.splatgames.aether.styleguard.util;
