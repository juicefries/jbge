# LanguageType

若需要英文版请见 [English](/docs/en_US/api/core/language/LanguageType.md)

`cn.jbge.language.LanguageType`（实现 `Registrable<LanguageType>`、`Serializable`）

由名称声明的语言类型。名称在默认命名空间 `jbge` 下派生标识符，例如 `zh_cn` → `jbge:zh_cn`、`en_us` → `jbge:en_us`。实例不可变。

## 字段与构造

- `public final String name`：语言名称。
- `new LanguageType(String name)`：`name` 为 `null` 抛 `NullPointerException`，为空白抛 `IllegalArgumentException`。

## 方法

| 方法 | 说明 |
| --- | --- |
| `getIdentifier()` | 返回 `Identifier.withDefaultNamespace(name)`。 |
| `getName()` | 返回名称。 |
| `quote()` | 返回 `this`。 |
| `toString()` | 返回名称。 |
| `equals(Object)` / `hashCode()` | 按名称比较与计算哈希。 |

Java 反序列化时通过自定义 `readObject` 再次校验名称，非法名称会被拒绝。内置语言类型登记在 `JavaBlockGameEngine.LanguageTypes`，并保存在 `Registries.LANGUAGE_TYPE`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
