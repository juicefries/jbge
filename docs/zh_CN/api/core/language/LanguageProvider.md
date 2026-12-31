# LanguageProvider

若需要英文版请见 [English](/docs/en_US/api/core/language/LanguageProvider.md)

`cn.jbge.language.LanguageProvider`（实现 `Registrable<LanguageProvider>`、`Serializable`）

按“语言 → 分类 → 键 → 文本”保存翻译的语言提供者。翻译键使用 `Identifier`，例如分类 `jbge:block`、键 `jbge:air`。查找在期望 O(1) 时间完成，迭代保持插入顺序；不使用并发容器，不是线程安全的。

## 字段与构造

- `public final Identifier identifier`：提供者标识符。
- `public final LanguageType defaultLanguage`：缺失翻译时的回退语言。
- `new LanguageProvider(Identifier identifier, LanguageType defaultLanguage)`：任一参数为 `null` 抛 `NullPointerException`；`defaultLanguage` 未登记到 `Registries.LANGUAGE_TYPE` 抛 `IllegalArgumentException`。
- `new LanguageProvider(Identifier identifier)`：默认语言使用 `jbge:en_us`。

`checkLanguageType(LanguageType type)` 静态方法：类型非空且已登记，并且登记的实例与传入对象 `equals` 时返回 `true`。

## 写入与移除

| 方法 | 说明 |
| --- | --- |
| `put(LanguageType language, Identifier category, Identifier key, String value)` | 保存或替换翻译，返回旧文本或 `null`。任一参数为 `null` 抛 `NullPointerException`。 |
| `put(Identifier category, Identifier key, String value)` | 写入默认语言。 |
| `remove(LanguageType language, Identifier category, Identifier key)` | 移除指定翻译并返回旧值；不存在返回 `null`。 |
| `remove(Identifier category, Identifier key)` | 从默认语言移除。 |
| `clear()` | 清空所有语言与翻译。 |

## 查询

| 方法 | 说明 |
| --- | --- |
| `get(LanguageType language, Identifier category, Identifier key)` | 先查指定语言；缺失且不是默认语言时回退到默认语言；都没有返回 `null`。 |
| `get(Identifier category, Identifier key)` | 仅在默认语言中查询（使用上面的回退规则时语言等于默认语言）。 |
| `contains(LanguageType, Identifier, Identifier)` | 仅在指定语言中直接判断是否存在，不进行回退。 |
| `size()` / `isEmpty()` | 所有语言合计的翻译数与是否为空。 |
| `languages()` | 已存储翻译的语言类型不可修改视图。 |
| `categories(LanguageType language)` | 指定语言下已存储的分类视图，不回退默认语言；无数据返回空集合。 |
| `entries(LanguageType language, Identifier category)` | 指定语言、分类下的键到文本的不可修改视图；无数据返回空映射。 |

所有查询方法对 `null` 参数抛 `NullPointerException`（`contains` 等包含性查询对语义见上；`languages()` 不接受参数）。`getIdentifier()`、`quote()` 返回提供者标识符与 `this`。

## 从语言文件加载

| 方法 | 说明 |
| --- | --- |
| `loadFromFile(Identifier identifier)` | 以 `en_us` 为默认语言加载。 |
| `loadFromFile(Identifier identifier, LanguageType defaultLanguage)` | 指定默认语言。`identifier` 或默认语言为 `null` 抛 `NullPointerException`；默认语言未登记抛 `IllegalArgumentException`。 |

- 提供者标识符的命名空间决定资源目录：`/assets/<namespace>/lang/<language.name>.json`。
- 遍历 `Registries.LANGUAGE_TYPE` 中登记的语言类型；仍有效的每个类型尝试读取对应文件。
- 文件顶层必须是 JSON 对象：分类键是 `namespace:path` 形式的标识符，分类值是对象；分类内每个键也是标识符，值必须是 JSON 字符串（不是字符串、对象等会判为无效）。
- 文件缺失则跳过；I/O 读取失败或内容校验失败时记录 WARN 并跳过该语言文件，不影响其余语言加载。

```json
{
  "jbge:block": {
    "jbge:air": "Air",
    "jbge:grass": "Grass Block"
  }
}
```

核心初始化会加载 `/assets/jbge/lang/zh_cn.json` 与 `en_us.json`，以 `jbge:language_provider` 登记；当前语言文件中的缺失项不会报错。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
