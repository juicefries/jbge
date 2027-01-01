# BuildTimeFill

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/BuildTimeFill.md)

`cn.jbge.api.BuildTimeFill`

A build-time filling annotation used to mark fields whose actual values are written during the build. It has runtime retention (`@Retention(RUNTIME)`) and targets fields (`@Target(FIELD)`).

```java
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface BuildTimeFill {

    String value();
}
```

## Purpose

`value` identifies the field reference to fill; using constants from [Fields](Fields.md) directly is recommended. The build script recognizes fields carrying this annotation and replaces their initializer with the real value.

For example:

```java
@BuildTimeFill(Fields.MOD_ID)
public final static String MOD_ID = "";
```

After the build, the field contains the current module's mod ID (for example `jbge-server`).

## Supported field types

Currently only two kinds are supported:

- String fields (`String`): for `Fields.VERSION`, `Fields.JAVA` and `Fields.MOD_ID`;
- String array fields (`String[]`): for `Fields.COMPATIBLES`.

If the field type does not match the content being filled, the build leaves the field unassigned and does not fail. For example, `Fields.COMPATIBLES` can only be placed on a `String[]` field, not on a plain `String`.

`Fields.COMPATIBLES` replaces the whole array initializer instead of appending to existing values; do not write other array elements in a field carrying this annotation. A string field's initializer is replaced with the actual string literal.

## Difference from JSON placeholders

The same `Fields` constants are used as placeholders in `mod.json` and `mod_loader.json`. JSON has no Java types, so `${compatibles}` follows the array element rules (remove the placeholder element, insert the compatible versions, keep existing elements and deduplicate). In Java source the value must be received by a `String[]` field.

The build script generates filled temporary copies only for files containing `@BuildTimeFill` and uses them for compilation; it does not modify the source tree or copy the entire project. See [Fields](Fields.md), [Version](Version.md) and [Module Dependency](../../mod/ModuleDependency.md).

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
