# Invoke

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Invoke.md)

`cn.jbge.api.Invoke` (functional interface)

A registrable no-argument invocation entry. The core stores them in `Registries.INVOKE`; callers can look one up by identifier and invoke it.

```java
void onInvoke();
```

## Static methods

| Method | Description |
| --- | --- |
| `Invoke.register(Identifier identifier, Invoke invoke)` | Registers in `Registries.INVOKE` and returns the value. A `null` argument throws `NullPointerException`; a duplicate identifier throws `IllegalStateException`. |
| `Invoke.get(Identifier identifier)` | Looks up by identifier; returns `null` if absent; a `null` identifier throws `NullPointerException`. |

The interface does not provide a shared dispatcher; callers decide how to invoke a retrieved entry.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
