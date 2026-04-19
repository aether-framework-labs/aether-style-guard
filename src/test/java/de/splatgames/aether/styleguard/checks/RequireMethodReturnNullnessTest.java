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

import com.google.errorprone.CompilationTestHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RequireMethodReturnNullnessTest {

    private CompilationTestHelper helper;

    @BeforeEach
    void setUp() {
        this.helper = CompilationTestHelper.newInstance(RequireMethodReturnNullness.class, this.getClass());
    }

    @Test
    void flagsUnannotatedStringReturn() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  // BUG: Diagnostic contains: @NotNull or @Nullable",
                        "  String value() { return \"\"; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsVoidReturn() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  void run() {}",
                        "}")
                .doTest();
    }

    @Test
    void allowsPrimitiveReturn() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int value() { return 0; }",
                        "  long big() { return 0L; }",
                        "  boolean flag() { return false; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsConstructor() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  Foo() {}",
                        "}")
                .doTest();
    }

    @Test
    void allowsAnnotatedReturn() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "  @NotNull String value() { return \"\"; }",
                        "}")
                .doTest();
    }

    @Test
    void flagsGenericReturn() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "import java.util.List;",
                        "class Foo {",
                        "  // BUG: Diagnostic contains: @NotNull or @Nullable",
                        "  List<String> values() { return null; }",
                        "}")
                .doTest();
    }
}
