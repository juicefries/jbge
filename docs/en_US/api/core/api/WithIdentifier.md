# WithIdentifier

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/WithIdentifier.md)

`cn.jbge.api.WithIdentifier` (functional interface)

An interface for objects with an identifier. It has a single method:

```java
Identifier getIdentifier();
```

The returned identifier should be a fixed field, preferably `final`, and should stay unchanged for the object's lifetime. The interface is generally not needed on its own; it mainly exists as the parent of `Registrable`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
