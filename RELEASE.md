# 🚀 **Aether Style Guard v0.1.0 - Initial Release**

The first public release of Aether Style Guard: an Error Prone compiler plugin that enforces five strict coding rules as guard rails for AI-generated Java code. Every rule ships with auto-fixes, a recognised-annotation registry spanning every major nullness library, and a selfcheck dogfood loop that verifies the plugin obeys its own rules.

---

## 🎯 Highlights in v0.1.0

- ✅ **Five Checkers** - `RequireThisPrefix`, `RequireParameterNullness`, `RequireFinalParameter`, `RequireMethodReturnNullness`, plus the two-part `RequireJavadocPresent` / `RequireJavadocComplete` pair
- ✅ **Auto-Fixes** - Every error-severity checker ships with an Error Prone `SuggestedFix` so violations can be patched in-place
- ✅ **Broad Annotation Support** - Nullness annotations from JetBrains, Jakarta, javax, Bean Validation, FindBugs, Android, Checker Framework, Spring, Lombok, and JSpecify are all recognised out of the box
- ✅ **Configurable** - `-XepOpt:AetherStyleGuard:NotNull=<fqn>` and `-XepOpt:AetherStyleGuard:Nullable=<fqn>` let a project choose its preferred annotation for auto-fixes
- ✅ **Dogfooding** - The `selfcheck` Maven profile rebuilds the plugin through itself as part of every release candidate
- ✅ **Release Infrastructure** - Maven Central publishing, GPG signing, CycloneDX SBOM, CodeQL, OWASP Dependency-Check, Dependabot

---

## 📦 Installation

> [!TIP]
> Aether Style Guard is published on **Maven Central** - no extra repository required.

Aether Style Guard is a **compile-time** plugin. It participates in the build through the `annotationProcessorPath` of the `maven-compiler-plugin` and does not ship any runtime code into the consuming application.

### Maven

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-compiler-plugin</artifactId>
      <configuration>
        <compilerArgs>
          <arg>-XDcompilePolicy=simple</arg>
          <arg>-Xplugin:ErrorProne</arg>
        </compilerArgs>
        <annotationProcessorPaths>
          <path>
            <groupId>com.google.errorprone</groupId>
            <artifactId>error_prone_core</artifactId>
            <version>2.36.0</version>
          </path>
          <path>
            <groupId>de.splatgames.aether.styleguard.labs</groupId>
            <artifactId>aether-style-guard</artifactId>
            <version>0.1.0</version>
          </path>
        </annotationProcessorPaths>
      </configuration>
    </plugin>
  </plugins>
</build>
```

### Gradle (Groovy)

```groovy
dependencies {
  errorprone 'com.google.errorprone:error_prone_core:2.36.0'
  errorprone 'de.splatgames.aether.styleguard.labs:aether-style-guard:0.1.0'
}
```

### Gradle (Kotlin)

```kotlin
dependencies {
  errorprone("com.google.errorprone:error_prone_core:2.36.0")
  errorprone("de.splatgames.aether.styleguard.labs:aether-style-guard:0.1.0")
}
```

---

## 🆕 What's New

### 🛡️ Five Strict Rules

| Rule                             | Severity | What it enforces                                                                                          | Auto-Fix |
|----------------------------------|----------|-----------------------------------------------------------------------------------------------------------|----------|
| `RequireThisPrefix`              | ERROR    | Every instance-field access must be qualified with `this.`.                                                | ✅        |
| `RequireParameterNullness`       | ERROR    | Every reference-type parameter must carry `@NotNull` or `@Nullable`.                                       | ✅        |
| `RequireFinalParameter`          | ERROR    | Every parameter that is not reassigned must be declared `final`.                                           | ✅        |
| `RequireMethodReturnNullness`    | ERROR    | Every non-void, non-primitive method return value must carry a nullness annotation.                        | ✅        |
| `RequireJavadocPresent`          | WARNING  | Public and protected methods should have a Javadoc comment.                                                | –        |
| `RequireJavadocComplete`         | ERROR    | Any Javadoc on a public or protected method must document every value parameter and the return value.     | –        |

### 🧩 Recognised Nullness Annotations

Aether Style Guard accepts nullness annotations from every major Java ecosystem, so adopting the plugin does not force a project to migrate off its current annotation library:

```
org.jetbrains.annotations.NotNull       org.jetbrains.annotations.Nullable
jakarta.annotation.Nonnull              jakarta.annotation.Nullable
javax.annotation.Nonnull                javax.annotation.Nullable
jakarta.validation.constraints.NotNull  javax.validation.constraints.NotNull
edu.umd.cs.findbugs.annotations.NonNull edu.umd.cs.findbugs.annotations.Nullable
androidx.annotation.NonNull             androidx.annotation.Nullable
android.support.annotation.NonNull      android.support.annotation.Nullable
org.checkerframework.*.NonNull          org.checkerframework.*.Nullable
org.springframework.lang.NonNull        org.springframework.lang.Nullable
lombok.NonNull
org.jspecify.annotations.NonNull        org.jspecify.annotations.Nullable
```

### 🍲 Selfcheck Dogfood Profile

Run the plugin on its own source tree as a final pre-release sanity check:

```bash
mvn clean install
mvn compile -Pselfcheck
```

A green selfcheck is part of the v0.1.0 release gate and will remain mandatory for every future release.

---

## 📋 Project Layout

| Package                                              | Purpose                                                            |
|------------------------------------------------------|--------------------------------------------------------------------|
| `de.splatgames.aether.styleguard.checks`             | The six `BugChecker` implementations and their shared base class   |
| `de.splatgames.aether.styleguard.util`               | Stateless helpers (annotation registry, AST utils, mutation scan)  |

---

## 📝 Changelog

**New in 0.1.0**

- Initial implementation of all five style-guard rules
- Recognised-annotation registry covering every major nullness library
- Auto-fixes for `this.` prefixes, nullness annotations, and `final` parameters
- Error Prone flag support for choosing the auto-fix annotation FQN
- Selfcheck Maven profile for dogfooding
- 43 tests across `CompilationTestHelper` and `BugCheckerRefactoringTestHelper` harnesses
- Complete JDK-style Javadoc on every public class
- Full release infrastructure: Maven Central publishing, GPG signing, CycloneDX SBOM, CodeQL, OWASP Dependency-Check, Dependabot, branch-flow enforcement

**Full Changelog:** [v0.1.0](https://github.com/aether-framework-labs/aether-style-guard/releases/tag/v0.1.0)

---

## 🗺️ Roadmap

### v0.2.0 (tentative)

- Additional checkers driven by feedback from the initial release
- Optional Lambda parameter enforcement for `RequireParameterNullness`
- Auto-fix stubs for the Javadoc checker

### v1.0.0 (future)

- **Stable Release** - Public API frozen with semantic versioning guarantees
- **Published Benchmark Suite** - Checker throughput on large codebases
- **Documentation Site** - Per-checker deep-dives with before/after examples

---

## 📜 License

**MIT** - see [`LICENSE`](LICENSE).
