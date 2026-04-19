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

class RequireThisPrefixTest {

    private CompilationTestHelper helper;

    @BeforeEach
    void setUp() {
        this.helper = CompilationTestHelper.newInstance(RequireThisPrefix.class, this.getClass());
    }

    @Test
    void flagsFieldAccessInMethodWithoutThis() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int x;",
                        "  int read() {",
                        "    // BUG: Diagnostic contains: this.",
                        "    return x;",
                        "  }",
                        "}")
                .doTest();
    }

    @Test
    void flagsFieldAccessInConstructor() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int x = 1;",
                        "  int y;",
                        "  Foo() {",
                        "    // BUG: Diagnostic contains: this.",
                        "    y = x + 1;",
                        "  }",
                        "}")
                .doTest();
    }

    @Test
    void allowsExplicitThisPrefix() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int x;",
                        "  int read() {",
                        "    return this.x;",
                        "  }",
                        "}")
                .doTest();
    }

    @Test
    void allowsStaticFieldWithoutThis() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  static int x;",
                        "  static int read() {",
                        "    return x;",
                        "  }",
                        "}")
                .doTest();
    }

    @Test
    void allowsLocalVariable() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int read() {",
                        "    int x = 42;",
                        "    return x;",
                        "  }",
                        "}")
                .doTest();
    }

    @Test
    void allowsParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int read(int x) {",
                        "    return x;",
                        "  }",
                        "}")
                .doTest();
    }

    @Test
    void allowsStaticContextAccessingStaticField() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  static int x = 1;",
                        "  static final int Y = x + 1;",
                        "}")
                .doTest();
    }

    @Test
    void flagsFieldAccessInsideLambda() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "import java.util.function.Supplier;",
                        "class Foo {",
                        "  int x;",
                        "  Supplier<Integer> read() {",
                        "    // BUG: Diagnostic contains: this.",
                        "    return () -> x;",
                        "  }",
                        "}")
                .doTest();
    }
}
