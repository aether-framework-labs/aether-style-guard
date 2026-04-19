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

class RequireMethodReturnNullnessRefactoringTest {

    private BugCheckerRefactoringTestHelper helper;

    @BeforeEach
    void setUp() {
        this.helper = BugCheckerRefactoringTestHelper.newInstance(RequireMethodReturnNullness.class, this.getClass());
    }

    @Test
    void insertsNotNullOnOwnLineAboveInstanceMethod() {
        this.helper
                .addInputLines(
                        "Foo.java",
                        "class Foo {",
                        "    String value() { return \"\"; }",
                        "}")
                .addOutputLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "    @NotNull",
                        "    String value() { return \"\"; }",
                        "}")
                .doTest();
    }

    @Test
    void insertsNotNullAboveExistingOverrideAnnotation() {
        this.helper
                .addInputLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "    static class Parent {",
                        "        @NotNull",
                        "        public String value() { return \"\"; }",
                        "    }",
                        "    static class Child extends Parent {",
                        "        @Override",
                        "        public String value() { return \"x\"; }",
                        "    }",
                        "}")
                .addOutputLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "    static class Parent {",
                        "        @NotNull",
                        "        public String value() { return \"\"; }",
                        "    }",
                        "    static class Child extends Parent {",
                        "        @NotNull",
                        "        @Override",
                        "        public String value() { return \"x\"; }",
                        "    }",
                        "}")
                .doTest();
    }

    @Test
    void fallsBackToInlineAnnotationForCompactOneLinerMethod() {
        this.helper
                .addInputLines(
                        "Foo.java",
                        "class Foo { String value() { return \"\"; } }")
                .addOutputLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo { @NotNull String value() { return \"\"; } }")
                .doTest();
    }

    @Test
    void insertsNotNullBelowJavadoc() {
        this.helper
                .addInputLines(
                        "Foo.java",
                        "class Foo {",
                        "    /**",
                        "     * Returns a value.",
                        "     * @return always non-null",
                        "     */",
                        "    public String value() { return \"\"; }",
                        "}")
                .addOutputLines(
                        "Foo.java",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "    /**",
                        "     * Returns a value.",
                        "     * @return always non-null",
                        "     */",
                        "    @NotNull",
                        "    public String value() { return \"\"; }",
                        "}")
                .doTest();
    }

    @Test
    void insertsNotNullOnGenericReturn() {
        this.helper
                .addInputLines(
                        "Foo.java",
                        "import java.util.List;",
                        "class Foo {",
                        "    List<String> values() { return null; }",
                        "}")
                .addOutputLines(
                        "Foo.java",
                        "import java.util.List;",
                        "import org.jetbrains.annotations.NotNull;",
                        "class Foo {",
                        "    @NotNull",
                        "    List<String> values() { return null; }",
                        "}")
                .doTest();
    }
}
