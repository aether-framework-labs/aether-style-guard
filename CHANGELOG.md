# Changelog

All notable changes to this project will be documented in this file.

This project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [Unreleased]

_No unreleased changes yet._

---

## [0.1.1] - 2026-04-19

### Fixed

- **`RequireParameterNullness`** no longer flags varargs with a primitive element type (e.g. `int... values`, `boolean... flags`). The compiler synthesises the backing array at the call site, so such parameters are never `null` under normal invocation and an annotation would only add noise. Reference-type varargs (`String...`) are still flagged because the array reference itself can legitimately be `null`.

---

## [0.1.0] - 2026-04-11

### 🎉 Initial Release

First public release of **Aether Style Guard**, an Error Prone compiler plugin that enforces strict coding rules as guard rails for AI-generated Java code.

### Added

#### Five BugCheckers (`de.splatgames.aether.styleguard.checks`)

- **`RequireThisPrefix`** (ERROR) - Every instance-field access must be qualified with `this.`. Ships with an `IdentifierTreeMatcher`-based implementation that excludes `static` fields, `static` execution contexts, `this`/`super` keywords, outer-class field references, and code produced by recognised code generators. Auto-fix inserts `this.` in front of the offending identifier.
- **`RequireParameterNullness`** (ERROR) - Every reference-type parameter of every method and constructor must carry `@NotNull` or `@Nullable`. Primitives and the hidden `this` receiver parameter are exempt. Auto-fix inserts `@NotNull` together with the corresponding import. The inserted FQN is configurable via `-XepOpt:AetherStyleGuard:NotNull=<fqn>`.
- **`RequireFinalParameter`** (ERROR) - Every parameter that is never reassigned or mutated inside the method body must be declared `final`. Abstract, interface and native methods are exempt because they have no body. Mutation detection covers direct assignment, compound assignment, and pre/post-increment/decrement. Auto-fix inserts `final` in front of the parameter declaration.
- **`RequireMethodReturnNullness`** (ERROR) - Every non-void, non-primitive method return value must carry a nullness annotation on the method declaration or on the return-type tree. Constructors and synthetic members (e.g. record accessors) are exempt. Auto-fix inserts `@NotNull` on the return type.
- **`RequireJavadocPresent`** (WARNING) and **`RequireJavadocComplete`** (ERROR) - Public and protected methods should have a Javadoc comment (warning); any Javadoc that is present must document every value parameter and the return value (error). The split across two checkers exists because Error Prone allows only one severity per `@BugPattern`. `{@inheritDoc}` is deliberately not accepted as a substitute for missing `@param` / `@return` tags.

#### Nullness Annotation Registry (`de.splatgames.aether.styleguard.util.Annotations`)

- Central `ImmutableSet` of recognised fully-qualified names for non-null and nullable annotations spanning JetBrains, Jakarta, javax, Bean Validation, FindBugs, Android, Checker Framework, Spring, Lombok, and JSpecify.
- Default auto-fix target is JetBrains `org.jetbrains.annotations.NotNull` / `Nullable`.

#### Helper Infrastructure (`de.splatgames.aether.styleguard.util`)

- **`NullnessAnnotations`** - Detects recognised nullness annotations on `Symbol`, `VariableTree`, and `MethodTree`, including TYPE_USE annotations on return-type trees.
- **`AstUtils`** - Tree-path navigation helpers (`isInStaticContext`, `enclosingClass`).
- **`ParameterMutationAnalyzer`** - `TreeScanner`-based mutation detector used by `RequireFinalParameter`.
- **`GeneratedCodeDetector`** - Filters out elements produced by Lombok (`@lombok.Generated`) and standard `@Generated` annotations.

#### Dogfooding

- **`selfcheck` Maven profile** that rebuilds `src/main/java` through the installed plugin as a release gate. The entire plugin source tree is verified to satisfy all five rules it enforces.

#### Build & Release Infrastructure

- Maven build targeting Java 17 with `source`/`target` (required because the plugin legitimately consumes `com.sun.tools.javac.*` APIs, which `--release` would hide).
- Release profile with Maven Central publishing via `central-publishing-maven-plugin`, GPG signing via `maven-gpg-plugin`, and automatic sources/Javadoc jars.
- QA profile with JaCoCo coverage, Checkstyle, OWASP Dependency-Check, and CycloneDX SBOM generation.
- GitHub Actions for CI (PR + push), release, CodeQL, Dependency Review, OWASP Dependency-Check, Dependabot auto-PRs, branch-flow enforcement, and PR auto-retargeting.

#### Tests

- 43 tests across six test classes using Error Prone's `CompilationTestHelper` and `BugCheckerRefactoringTestHelper`, covering positive matches, negative cases, auto-fixes, and constructor-parameter handling for every checker.

---
