# JavaBlockGameEngine

若需要英文版请见 [English](/docs/en_US/api/core/java/JavaBlockGameEngine.md)

`cn.jbge.JavaBlockGameEngine`（实现 `ModInitializer`）

核心模组 `jbge` 的入口，也是内置方块、方块模型、语言类型与基础语言提供者的登记处。

## 初始化

`onInitialize()` 按以下顺序执行：

1. 加载并登记基础模型 `jbge:empty`、`jbge:complete` 到 `Registries.BLOCK_MODEL`。
2. 为 `jbge:air`、`jbge:grass`、`jbge:model_placeholder_block`、`jbge:dirt` 加载方块属性与模型，创建 `Block` 并登记到 `Registries.BLOCK`。空气、草方块、泥土使用 `BlockProperties.loadFromFile`（失败时回退到常规方块属性）；占位方块使用锁定的空属性 `BlockProperties.lockoutOf()`。
3. 加载 `jbge:language_provider` 并登记到 `Registries.LANGUAGE_PROVIDER`。

`MOD_ID` = `"jbge"`。

## BlockIDs

`JavaBlockGameEngine.BlockIDs` 保存内置方块标识符：

| 常量 | 标识符 | 说明 |
| --- | --- | --- |
| `AIR` | `jbge:air` | 空气方块。 |
| `GRASS` | `jbge:grass` | 草方块。 |
| `DIRT` | `jbge:dirt` | 泥土方块。 |
| `MODEL_PLACEHOLDER_BLOCK` | `jbge:model_placeholder_block` | 复杂模型的占位方块，本身是空属性、空模型的壳；运行时属性由实际对应的复杂方块决定。 |

- `BlockIDs.get(Identifier identifier)`：从 `Registries.BLOCK` 取方块，标识符为 `null` 抛 `NullPointerException`。
- `BlockIDs` 的登记方法私有；如需新增内置方块，需要在引擎初始化流程中添加。

占位方块的设计约定：一个逻辑方块只占一个格子；当复杂模型超出所属方块格子时，才用占位方块占用周围空间，以便统一进行碰撞检测。占位方块本身只占一个位置，不承载自己的属性；模型填满单个立方体时不需要占位方块。当前只提供标识符与空壳登记，还没有放置或渲染逻辑。

## BlockModelIDs

| 常量 / 方法 | 说明 |
| --- | --- |
| `COMPLETE` | `jbge:complete`，完整立方体基础模型。 |
| `EMPTY` | `jbge:empty`，空基础模型。 |
| `loadAndRegisterFromFile(Identifier identifier)` | 从方块模型文件加载并登记到 `Registries.BLOCK_MODEL`；标识符为 `null` 抛 `NullPointerException`。 |
| `get(Identifier identifier)` | 从 `Registries.BLOCK_MODEL` 查询，不存在返回 `null`；标识符为 `null` 抛 `NullPointerException`。 |

模型文件格式与解析规则见 [BlockModel](../block/BlockModel.md)。

## LanguageTypes

| 常量 | 名称 |
| --- | --- |
| `ZH_CN` | `zh_cn` → `jbge:zh_cn` |
| `EN_US` | `en_us` → `jbge:en_us` |

类型登记到 `Registries.LANGUAGE_TYPE`，供语言提供者使用。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
