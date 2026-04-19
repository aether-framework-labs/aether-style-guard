/*
 * Copyright (c) 2025 Splatgames.de Software and Contributors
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

import com.google.errorprone.BugCheckerRefactoringTestHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RequireParameterNullnessRefactoringTest {

    private BugCheckerRefactoringTestHelper helper;

    @BeforeEach
    void setUp() {
        this.helper = BugCheckerRefactoringTestHelper.newInstance(RequireParameterNullness.class, this.getClass());
    }

    @Test
    void insertsNotNullBeforePlainParameter() {
        this.helper
                .addInputLines(
                        "Foo.java",
                        "class Foo {",
                        "  void take(String value) {}",
                        "}")
                .addOutputLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "  void take(@NotNull String value) {}",
                        "}")
                .doTest();
    }

    @Test
    void insertsNotNullBeforeFinalKeyword() {
        this.helper
                .addInputLines(
                        "Foo.java",
                        "class Foo {",
                        "  void take(final String value) {}",
                        "}")
                .addOutputLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "  void take(@NotNull final String value) {}",
                        "}")
                .doTest();
    }
}
