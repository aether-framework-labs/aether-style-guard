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

class RequireJavadocCompleteTest {

    private CompilationTestHelper helper;

    @BeforeEach
    void setUp() {
        this.helper = CompilationTestHelper.newInstance(RequireJavadocComplete.class, this.getClass());
    }

    @Test
    void flagsMissingParamTag() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "public class Foo {",
                        "  /**",
                        "   * Runs something.",
                        "   * @return always zero",
                        "   */",
                        "  // BUG: Diagnostic contains: document every parameter",
                        "  public int run(int value) { return 0; }",
                        "}")
                .doTest();
    }

    @Test
    void flagsMissingReturnTag() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "public class Foo {",
                        "  /**",
                        "   * Runs something.",
                        "   * @param value the value",
                        "   */",
                        "  // BUG: Diagnostic contains: return",
                        "  public int run(int value) { return 0; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsCompleteJavadoc() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "public class Foo {",
                        "  /**",
                        "   * Runs something.",
                        "   * @param value the value",
                        "   * @return always zero",
                        "   */",
                        "  public int run(int value) { return 0; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsMissingJavadocEntirely() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "public class Foo {",
                        "  public int run(int value) { return 0; }",
                        "}")
                .doTest();
    }

    @Test
    void allowsConstructorWithoutReturnTag() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "public class Foo {",
                        "  /**",
                        "   * Creates a Foo.",
                        "   * @param value the value",
                        "   */",
                        "  public Foo(int value) {}",
                        "}")
                .doTest();
    }

    @Test
    void flagsInheritDocAsInsufficient() {
        this.helper
                .addSourceLines(
                        "Foo.java",
                        "public class Foo {",
                        "  public static class Parent {",
                        "    /**",
                        "     * Runs.",
                        "     * @param value value",
                        "     * @return zero",
                        "     */",
                        "    public int run(int value) { return 0; }",
                        "  }",
                        "  public static class Child extends Parent {",
                        "    /** {@inheritDoc} */",
                        "    // BUG: Diagnostic contains: document every parameter",
                        "    @Override public int run(int value) { return 1; }",
                        "  }",
                        "}")
                .doTest();
    }
}
