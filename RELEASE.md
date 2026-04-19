# 🐛 **Aether Style Guard v0.1.1 - Primitive Varargs Fix**

A small patch release that fixes a false positive in `RequireParameterNullness`: primitive varargs parameters (e.g. `int... values`) were being flagged as missing `@NotNull` even though the compiler synthesises the backing array at every call site and the reference can therefore never be `null`.

---

## 🔧 What's Fixed

### `RequireParameterNullness` — primitive varargs are no longer flagged

`int... values` is syntactically `int[]`, so `Type.isPrimitive()` returns `false` and the checker previously required a nullness annotation. In practice the backing array is created by the compiler at the call site, so primitive varargs are never `null` under normal invocation and an annotation would only add noise.

Reference-type varargs (`String...`) remain flagged because the array reference itself can legitimately be `null`.

```java
// Before v0.1.1: flagged (false positive)
// v0.1.1+:       accepted
void sum(int... values) { /* ... */ }

// Still flagged as expected (array reference can be null):
void join(String... parts) { /* ... */ }
```

Covered by two new tests in `RequireParameterNullnessTest`:
- `allowsPrimitiveVarargs` — `int...`, `boolean...`, `byte...`
- `flagsReferenceVarargs` — `String...` is still flagged

---

## 📦 Installation

> [!TIP]
> Aether Style Guard is published on **Maven Central** — no extra repository required.

### Maven

```xml
<path>
  <groupId>de.splatgames.aether.styleguard.labs</groupId>
  <artifactId>aether-style-guard</artifactId>
  <version>0.1.1</version>
</path>
```

### Gradle (Groovy)

```groovy
errorprone 'de.splatgames.aether.styleguard.labs:aether-style-guard:0.1.1'
```

### Gradle (Kotlin)

```kotlin
errorprone("de.splatgames.aether.styleguard.labs:aether-style-guard:0.1.1")
```

---

## 📝 Changelog

**Fixed in 0.1.1**

- `RequireParameterNullness` no longer flags varargs with a primitive element type.

**Full Changelog:** [v0.1.0...v0.1.1](https://github.com/aether-framework-labs/aether-style-guard/compare/v0.1.0...v0.1.1)

---

## 📜 License

**MIT** — see [`LICENSE`](LICENSE).
