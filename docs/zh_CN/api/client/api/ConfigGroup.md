# ConfigGroup

若需要英文版请见 [English](/docs/en_US/api/client/api/ConfigGroup.md)

`cn.jbge.client.api.ConfigGroup`（实现 `Registrable<ConfigGroup>`）

一组配置，对应 `<home>/config.json` 中的一个顶级段。段名是 `identifier.toString()`，文件形如：

```json
{
  "example-mod:settings": {
    "volume": 0.8,
    "window": { "width": 1280, "height": 720 }
  }
}
```

配置里的每个值都是 [ConfigValue](ConfigValue.md)，每个对象都是 [ConfigBlock](ConfigBlock.md)。

## 常量

- `CONFIG_GROUP_FILE_NAME` = `"config"`，对应文件 `config.json`。
- `EXPECTED_TEMPLATE` = `"ExpectedTemplate"`、`READ_CACHE` = `"ReadCache"`、`MODIFY_CACHE` = `"ModifyCache"`，建议的 Block 名称。

## 构造与字段

```java
new ConfigGroup(Identifier identifier, Block expectedTemplate)
```

- `identifier` 或 `expectedTemplate` 为 `null` 抛 `NullPointerException`。
- `expectedTemplate` 必须已调用 `lockout()`，否则抛 `IllegalStateException`。
- `expectedTemplate.name` 不是 `ExpectedTemplate` 时只记录警告。
- 构造后 `modifyCache` 指向 `expectedTemplate`。

公开字段：`identifier`、`expectedTemplate`。`getIdentifier()`、`getExpectedTemplate()` 返回对应对象；`oneself()`、`quote()` 返回 `this`。

## 缓存

- `expectedTemplate`：预期模板。读取时用于补全、纠正类型和提供默认值。
- `readCache`：上次读取或写入的结果。`getReadCache()` 在首次 `read()` / `write()` 成功前返回 `null`；返回的 Block 已锁定。
- `modifyCache`：写入时使用的内容，初始为 `expectedTemplate`。

`setModifyCache(Block modifyCache)`：替换 `modifyCache`。传入 `null` 抛 `NullPointerException`；传入的 Block 必须已经锁定，否则抛 `IllegalStateException`。

`syncFromField()`：取 `modifyCache` 的副本，若已有 `readCache` 则用 `readCache` 中的值覆盖同名项，把结果设为 `modifyCache` 并返回。

`syncFromFile()`：取 `modifyCache` 的副本，调用 `read()`，用读取结果覆盖同名项，把结果设为 `modifyCache` 并返回。

## read()

`Block read() throws IOException`：读取 `config.json` 中本组对应的段，按预期模板合并后返回，同时更新 `readCache`。返回的 Block 已锁定。不修改 `modifyCache`。

合并规则：

| 模板值 | 配置文件中的值 | 结果 |
| --- | --- | --- |
| `Block` | JSON 对象 | 递归合并 |
| `Block` | 缺失或不是 JSON 对象 | 使用模板 Block |
| `String` | JSON 字符串 | 使用配置值 |
| `Boolean` | JSON 布尔值 | 使用配置值 |
| `Number` | JSON 数字 | 按模板的数字类型转换后使用：`Integer` / `Long` / `Double` / `Float` 分别取对应值，其他 `Number` 类型取 `getAsNumber()` |
| 其他原始值 | 缺失、数组、非原始值或类型不匹配 | 使用模板值 |

配置里多出来、模板中没有的键不会进入 `readCache`。如果文件不存在、段不存在或段不是 JSON 对象，则直接使用模板，并立即把模板写入该段。

## write()

`Block write() throws IOException`：把 `modifyCache` 的副本（已锁定）写入本组对应的段，同时更新并返回这份副本，作为新的 `readCache`。不修改 `modifyCache`。

- 文件中的其他配置段保持不变。
- 本段中写入内容没有的键会保留；两边同名且类型都是 JSON 对象时递归保留嵌套的多余键；同名冲突以写入内容为准。
- 字符串以 UTF-8 写入，JSON 使用格式化输出。

`read()` 和 `write()` 在同一把文件锁内读写，避免交叉修改。

## 示例

```java
Block template = Block.buildExpectedTemplateBlock();
template.put("volume", 0.8f);

Block window = new Block("window");
window.put("width", 1280);
window.put("height", 720);
window.lockout();
template.put(window);

template.lockout();

ConfigGroup group = new ConfigGroup(
        Identifier.withNamespace("example-mod", "settings"), template);
ClientRegistries.CONFIG_GROUP.register(group);

Block read = group.read();
float volume = ((Number) read.get("volume").getValue()).floatValue();

Block modify = group.syncFromField();
modify.put("volume", 0.5f);
group.write();
```

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
