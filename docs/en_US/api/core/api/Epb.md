# Epb

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Epb.md)

`cn.jbge.api.Epb` (marker annotation)

Experimental placeholder bit: marks fields, methods, types and so on as belonging to the **reserved stage**. Reserved content is not used officially; it only represents ideas that might be adopted, and is not guaranteed to remain.

## Attribute

`since()`: version in which the reserved placeholder was introduced; defaults to an empty string. Use e.g. `@Epb(since = "0.0.4")`.

## Meta-information

- `@Documented`, `@Retention(RUNTIME)`
- Targets: `TYPE`, `FIELD`, `PACKAGE`, `TYPE_USE`, `PARAMETER`, `CONSTRUCTOR`

The whole `cn.jbge.world` package is currently marked `@Epb(since = "0.0.4")`; see [WorldTemplate](../world/WorldTemplate.md).

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
