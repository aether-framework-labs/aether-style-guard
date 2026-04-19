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

class RequireFinalParameterTest {

    private CompilationTestHelper helper;

    @BeforeEach
    void setUp() {
        this.helper = CompilationTestHelper.newInstance(RequireFinalParameter.class, this.getClass());
    }

    @Test
    void flagsNonFinalImmutableParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  // BUG: Diagnostic contains: final",
                        "  int read(int value) { return value; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsFinalParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int read(final int value) { return value; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsMutatedParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int read(int value) { value = value + 1; return value; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsCompoundAssignedParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int read(int value) { value += 1; return value; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsIncrementedParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int read(int value) { value++; return value; }",
                        "}")
                .doTest();
    }

    @Test
    void flagsAbstractMethodParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "abstract class Foo {",
                        "  // BUG: Diagnostic contains: final",
                        "  abstract int read(int value);",
                        "}")
                .doTest();
    }

    @Test
    void flagsInterfaceAbstractMethodParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "interface Foo {",
                        "  // BUG: Diagnostic contains: final",
                        "  int read(int value);",
                        "}")
                .doTest();
    }

    @Test
    void flagsInterfaceDefaultMethodParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "interface Foo {",
                        "  // BUG: Diagnostic contains: final",
                        "  default int read(int value) { return value; }",
                        "}")
                .doTest();
    }

    @Test
    void flagsInterfaceStaticMethodParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "interface Foo {",
                        "  // BUG: Diagnostic contains: final",
                        "  static int read(int value) { return value; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsFinalAbstractMethodParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "abstract class Foo {",
                        "  abstract int read(final int value);",
                        "}")
                .doTest();
    }

    @Test
    void allowsFinalInterfaceAbstractMethodParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "interface Foo {",
                        "  int read(final int value);",
                        "}")
                .doTest();
    }

    @Test
    void flagsNonFinalConstructorParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int x;",
                        "  // BUG: Diagnostic contains: final",
                        "  Foo(int value) { this.x = value; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsFinalConstructorParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int x;",
                        "  Foo(final int value) { this.x = value; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsMutatedConstructorParameter() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "class Foo {",
                        "  int x;",
                        "  Foo(int value) { value = value + 1; this.x = value; }",
                        "}")
                .doTest();
    }

    @Test
    void skipsCompactRecordConstructor() {
        this.helper
                .addSourceLines(
                        "Point.java",
                        "record Point(int x, int y) {",
                        "  public Point {",
                        "    if (x < 0 || y < 0) throw new IllegalArgumentException();",
                        "  }",
                        "}")
                .doTest();
    }

    @Test
    void skipsHeaderOnlyRecord() {
        this.helper
                .addSourceLines(
                        "Point.java",
                        "record Point(int x, int y) {}")
                .doTest();
    }
}
