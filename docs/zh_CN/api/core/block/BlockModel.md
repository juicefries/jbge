# BlockModel

若需要英文版请见 [English](/docs/en_US/api/core/block/BlockModel.md)

`cn.jbge.block.BlockModel`（实现 `Registrable<BlockModel>`、`Serializable`，`@ApiSign.ReadOnly`）

从 JSON 资源解析出的方块模型，包含纹理、元素盒子和变体。模型一经创建不可修改，可供多个方块状态共享。

## 常量与字段

- `MAXIMUM_RANGE_DIAMETER = (Section.SECTION_DIAMETER / 3) + 1`，`MAXIMUM_RANGE` 为其立方；用于限制超出单体方块的模型坐标范围。
- `identifier`：模型标识符（或加载它的方块标识符）。
- `modelSource`：原始 `model_source` 字符串。
- `textures`：`Map<String, TextureDefinition>`，纹理名到定义的只读映射。
- `textureVariables`：声明的纹理变量名集合（不含 `#`）。
- `resolvedTextureVariables`：解析后的变量引用，包括 `all` 提供的默认值；值仍带 `#`。
- `elements`：解析后的元素列表。
- `variants`：`Map<String, BlockModel>`，按声明顺序保存的变体；由纯模型或变体自身加载时为空。
- `variantName`：当前模型对应的变体名；基础模型为 `null`。

## 加载与创建

| 方法 | 说明 |
| --- | --- |
| `BlockModel.loadFromFile(Identifier identifier)` | 读取 `/assets/<namespace>/block/<path>.json` 方块定义。文件不存在返回空模型；`model_source` 缺省为 `jbge:models/empty`。 |
| `BlockModel.loadFromSource(String modelSource)` | 直接从模型源加载。路径前缀必须是 `models/` 或 `block/`；`custom` 只能出现在文件的 `model_source` 字段中。 |
| `BlockModel.of(Identifier identifier)` | 返回指定标识符的空模型（无纹理、无变量、无元素、无变体，`modelSource="custom"`）。适合空气等不需要可见模型的方块。 |

模型构造器仍为包内可见。运行时创建可通过公开的 `BlockModel.builder(Identifier)` 或 `new BlockModelBuilder(Identifier)`；`BlockModelBuilder` 标记为 `@ApiStatus.Experimental`，属于实验性 API，未来可能变动。

加载失败：`identifier` 或 `modelSource` 为 `null` 抛 `NullPointerException`；空字符串、非法前缀、缺失的显式源文件、非法 JSON、循环继承、未知纹理引用、未解析的面变量等抛 `IllegalArgumentException`；I/O 读取异常包装为 `IllegalStateException`。

### 运行时构建（实验性）

`BlockModel.builder(Identifier)` 与 `new BlockModelBuilder(Identifier)` 返回一个 `BlockModelBuilder`（`@ApiStatus.Experimental`，API 可能变化），用于不读取模型文件、直接在运行时拼装模型。链式设置 `modelSource`、`texture`/`textures`、`textureVariable`/`textureVariables`、`element`/`elements`、`variant`，最后调用 `build()`；`build()` 用与文件模型相同的规则校验并返回不可变快照，builder 之后仍可继续修改。`BlockModelBuilder.of(Identifier)` 等价于直接创建一个空模型。

## 模型源与继承

- `model_source` 形如 `namespace:models/<path>`：读取 `/assets/<namespace>/models/block/<path>.json` 的纯模型。
- `model_source` 形如 `namespace:block/<path>`：读取方块定义并复用其解析结果（不能形成环）。
- `model_source` 为 `"custom"`：不继承其他文件，当前文件自带全部数据。
- 未写 `model_source` 时继承空模型 `jbge:models/empty`。
- 继承时先取父模型状态，再用当前文件的 `textures`、`texture_variable`、`elements` 合并或覆盖；`elements` 存在时整体替换父模型的元素列表。

## JSON 定义

方块定义文件的可用字段：`model_source`、`textures`、`texture_variable`、`elements`、`variants`。

### textures

每个条目形如 `"grass_top": {"path": "jbge:block/base", "type": "base", "texture": "grass_top"}`。`path` 是纹理目录标识符，`type` 是语义类型（如 `base`、`normal`），`texture` 是文件名（不含扩展名）。最终资源路径为 `/assets/<namespace>/textures/<path>/<name>.png`。

### texture_variable

数组，每项可以是：

- 字符串：只声明变量名；
- 对象 `{"变量名": "#纹理名"}`：声明变量并把它指向 `textures` 中的纹理。

引用必须以 `#` 开头且指向已存在的纹理名；`all` 作为未显式赋值变量的默认引用。同一变量名再次声明或引用可在继承中覆盖。

### elements

元素对象沿用 Minecraft 盒体格式：

- `from`、`to`：`[x, y, z]` 浮点坐标，单位为方块，`0` 到 `1` 覆盖一个方块，超出表示伸出方块外的盒子；
- `rotation`（可选）：`{"origin":[x,y,z],"axis":"x|y|z","angle":角度,"rescale":布尔}`；
- `faces`：方向名到面定义的映射，方向限于 `north`、`south`、`east`、`west`、`up`、`down`；
- 面定义：`texture` 必填写 `#变量名`；`uv`（可选，4 个归一化浮点，`0..1` 表示整张纹理）；`cullface`（可选方向）；`rotation`（0/90/180/270 度）；`tintindex`（可选，默认 `-1`）；
- `shade`（可选布尔，默认 `true`）；`light_emission`（可选非负整数，默认 `0`）。

### variants

`variants` 是以变体名为键的对象，值是与主模型同结构、同字段的**独立模型定义**，可使用自己的 `model_source`、`textures`、`texture_variable`、`elements`。变体不会隐式继承主模型；不要内嵌 `variants.variants`（不支持嵌套变体）。变体加载后的 `identifier` 仍为所属方块的标识符，`variantName` 为变体名。

## 查询

| 方法 | 说明 |
| --- | --- |
| `getIdentifier()` / `quote()` | 模型标识符 / 返回 `this`。 |
| `getTexture(String name)` | 按纹理名查询，不存在返回 `null`；`name` 为 `null` 抛 `NullPointerException`。 |
| `getTextureForVariable(String variable)` | 按变量名（不含 `#`）解析对应纹理，未解析返回 `null`。 |
| `getFaceTexture(Face face)` | 取面定义 `#变量` 对应的纹理，未解析返回 `null`。 |
| `getElements()` | 返回不可修改的解析后元素列表。 |
| `getVariant(String name)` / `hasVariant(String name)` / `getVariants()` | 按名称取变体、判断或获取全部变体映射；名称为 `null` 抛 `NullPointerException`。 |

## 嵌套记录

| 记录 | 关键内容 |
| --- | --- |
| `TextureDefinition(name, path, type, texture)` | 纹理定义；`resourcePath()` 返回完整 PNG 路径。 |
| `Vec3(x, y, z)` / `UV(u1, v1, u2, v2)` | 浮点向量；分量必须有限。 |
| `Rotation(origin, axis, angle, rescale)` | `axis` 只能是 `x/y/z`；原点与角度受坐标/有限值校验。 |
| `Face(uv, texture, cullface, rotation, tintIndex)` | `texture` 必须以 `#` 开头；`rotation` 限 0/90/180/270；`cullface` 限六个方向；`variableName()` 返回去掉 `#` 的变量名。 |
| `Element(from, to, rotation, faces, shade, lightEmission)` | `from` 各轴不得大于 `to`；`lightEmission` 非负；坐标校验范围；`faces` 为不可修改的有序映射。 |

所有模型与嵌套记录均可 Java 序列化。模型、元素与记录当前只提供数据，不直接包含渲染逻辑。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
