# BlockModel

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/block/BlockModel.md)

`cn.jbge.block.BlockModel` (implements `Registrable<BlockModel>`, `Serializable`, `@ApiSign.ReadOnly`)

A block model resolved from JSON resources, containing textures, box elements and variants. Models are immutable after creation and can be shared by multiple block states.

## Constants and fields

- `MAXIMUM_RANGE_DIAMETER = (Section.SECTION_DIAMETER / 3) + 1`, `MAXIMUM_RANGE` is its cube; used to bound model coordinates outside a single block.
- `identifier`: model identifier (or the identifier of the block that loaded it).
- `modelSource`: raw `model_source` string.
- `textures`: unmodifiable `Map<String, TextureDefinition>`.
- `textureVariables`: declared variable names (without `#`).
- `resolvedTextureVariables`: resolved variable references including the `all` default; values still carry `#`.
- `elements`: resolved elements.
- `variants`: `Map<String, BlockModel>` in declaration order; empty for models loaded directly from a pure source or for a variant itself.
- `variantName`: variant name, or `null` for a base model.

## Loading and creation

| Method | Description |
| --- | --- |
| `BlockModel.loadFromFile(Identifier identifier)` | Reads the block definition `/assets/<namespace>/block/<path>.json`. A missing file yields an empty model; a missing `model_source` defaults to `jbge:models/empty`. |
| `BlockModel.loadFromSource(String modelSource)` | Loads directly from a model source. The path must start with `models/` or `block/`; `custom` is only valid in a file's `model_source` field. |
| `BlockModel.of(Identifier identifier)` | Returns an empty model for the identifier (no textures, variables, elements or variants; `modelSource="custom"`), suitable for invisible blocks such as air. |

The model constructor remains package-private. Runtime construction is available through the public `BlockModel.builder(Identifier)` or `new BlockModelBuilder(Identifier)`; `BlockModelBuilder` is marked `@ApiStatus.Experimental` (experimental API, subject to change).

Failures: `null` identifier or `modelSource` throws `NullPointerException`; blank source, invalid prefix, missing explicit source file, invalid JSON, circular inheritance, unknown texture references or unresolved face variables throw `IllegalArgumentException`; I/O errors are wrapped in `IllegalStateException`.

### Runtime construction (experimental)

`BlockModel.builder(Identifier)` and `new BlockModelBuilder(Identifier)` return a `BlockModelBuilder` (`@ApiStatus.Experimental`; the API may change) for assembling models at runtime without reading a model file. Chain `modelSource`, `texture`/`textures`, `textureVariable`/`textureVariables`, `element`/`elements` and `variant`, then call `build()`. `build()` validates with the same rules as file-loaded models and returns an immutable snapshot; the builder can still be modified afterwards. `BlockModelBuilder.of(Identifier)` is equivalent to directly creating an empty model.

## Model sources and inheritance

- `model_source` like `namespace:models/<path>` reads the pure model `/assets/<namespace>/models/block/<path>.json`.
- `namespace:block/<path>` reads a block definition and reuses its resolved state (cycles are rejected).
- `"custom"` means no inherited file; the current file provides everything itself.
- Omitting `model_source` inherits the empty model `jbge:models/empty`.
- Inheritance starts with the parent's state, then merges/overrides with the current file's `textures`, `texture_variable` and `elements`; if `elements` is present it replaces the parent's whole element list.

## JSON definition

A block definition file supports `model_source`, `textures`, `texture_variable`, `elements` and `variants`.

### textures

Each entry looks like `"grass_top": {"path": "jbge:block/base", "type": "base", "texture": "grass_top"}`. `path` is a texture directory identifier, `type` a semantic type (e.g. `base`, `normal`) and `texture` a file name without extension. The resulting resource is `/assets/<namespace>/textures/<path>/<name>.png`.

### texture_variable

An array whose entries may be:

- a string: declares a variable name only;
- an object `{"variable": "#texture"}`: declares a variable and references a texture in `textures`.

References must start with `#` and name an existing texture. `all` provides the default reference for declared variables without an explicit value. Later declarations/assignments in inheritance may override earlier ones.

### elements

Elements follow the Minecraft box format:

- `from`, `to`: `[x, y, z]` floats in block units; `0`–`1` spans one block, values outside extend beyond it.
- `rotation` (optional): `{"origin":[x,y,z],"axis":"x|y|z","angle":degrees,"rescale":boolean}`.
- `faces`: map of direction to face definition; directions are `north`, `south`, `east`, `west`, `up`, `down`.
- Face: `texture` required and must reference `#variable`; `uv` optional (four normalized floats, `0..1` spans the whole texture); `cullface` optional direction; `rotation` one of 0/90/180/270; `tintindex` optional (default `-1`).
- `shade` optional boolean (default `true`); `light_emission` optional non-negative integer (default `0`).

### variants

`variants` maps variant names to **independent model definitions** with the same fields as a base model (`model_source`, `textures`, `texture_variable`, `elements`). A variant does not implicitly inherit the base model; nested variants (`variants.variants`) are not supported. A loaded variant keeps the owning block's `identifier` and has `variantName` set to its name.

## Queries

| Method | Description |
| --- | --- |
| `getIdentifier()` / `quote()` | Model identifier / returns `this`. |
| `getTexture(String name)` | Looks up a texture by name, or `null`; `null` throws `NullPointerException`. |
| `getTextureForVariable(String variable)` | Resolves a variable name (without `#`) to a texture, or `null`. |
| `getFaceTexture(Face face)` | Resolves a face's `#variable` reference to a texture, or `null`. |
| `getElements()` | Returns the unmodifiable element list. |
| `getVariant(String name)` / `hasVariant(String name)` / `getVariants()` | Gets a variant, checks existence or returns all variants; `null` names throw `NullPointerException`. |

## Nested records

| Record | Key details |
| --- | --- |
| `TextureDefinition(name, path, type, texture)` | `resourcePath()` returns `/assets/<namespace>/textures/<path>/<texture>.png`. |
| `Vec3(x, y, z)` / `UV(u1, v1, u2, v2)` | Float vectors; all components must be finite. |
| `Rotation(origin, axis, angle, rescale)` | `axis` is `x`, `y` or `z`; origin/angle are validated. |
| `Face(uv, texture, cullface, rotation, tintIndex)` | `texture` must start with `#`; rotation 0/90/180/270; cullface one of the six directions; `variableName()` strips `#`. |
| `Element(from, to, rotation, faces, shade, lightEmission)` | `from` must not exceed `to` on any axis; `lightEmission` non-negative; coordinates validated; `faces` is an unmodifiable ordered map. |

All models and nested records are Java-serializable. Models currently carry data only and contain no rendering logic.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
