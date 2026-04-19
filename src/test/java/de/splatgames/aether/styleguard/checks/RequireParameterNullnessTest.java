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

class RequireParameterNullnessTest {

    private CompilationTestHelper helper;

    @BeforeEach
    void setUp() {
        this.helper = CompilationTestHelper.newInstance(RequireParameterNullness.class, this.getClass());
    }

    @Test
    void flagsUnannotatedReferenceParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  // BUG: Diagnostic contains: @NotNull or @Nullable",
                        "  void take(String value) {}",
                        "}")
                .doTest();
    }

    @Test
    void allowsPrimitiveParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  void take(int value) {}",
                        "}")
                .doTest();
    }

    @Test
    void allowsAllPrimitiveParameters() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  void take(boolean a, byte b, short c, int d, long e, float f, double g, char h) {}",
                        "  void mixed(int x, final long y) {}",
                        "}")
                .doTest();
    }

    @Test
    void allowsPrimitiveVarargs() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  void sum(int... values) {}",
                        "  void flags(boolean... values) {}",
                        "  void bytes(byte... values) {}",
                        "}")
                .doTest();
    }

    @Test
    void flagsReferenceVarargs() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  // BUG: Diagnostic contains: @NotNull or @Nullable",
                        "  void take(String... values) {}",
                        "}")
                .doTest();
    }

    @Test
    void allowsJetBrainsNotNull() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "  void take(@NotNull String value) {}",
                        "}")
                .doTest();
    }

    @Test
    void allowsJetBrainsNullable() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.Nullable;",
                        "class Foo {",
                        "  void take(@Nullable String value) {}",
                        "}")
                .doTest();
    }

    @Test
    void flagsMissingAnnotationOnOverride() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "  static class Parent { void take(@NotNull String s) {} }",
                        "  static class Child extends Parent {",
                        "    @Override",
                        "    // BUG: Diagnostic contains: @NotNull or @Nullable",
                        "    void take(String s) {}",
                        "  }",
                        "}")
                .doTest();
    }

    @Test
    void flagsConstructorParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  // BUG: Diagnostic contains: @NotNull or @Nullable",
                        "  Foo(String value) {}",
                        "}")
                .doTest();
    }

    @Test
    void skipsCompactRecordConstructor() {
        this.helper
                .addSourceLines(
                        "Named.java",
                        "record Named(String first, String last) {",
                        "  public Named {",
                        "    if (first == null || last == null) throw new IllegalArgumentException();",
                        "  }",
                        "}")
                .doTest();
    }
}
