# JBGE 中文文档（0.0.5）

若需要英文版请见 [English](/docs/en_US/README.md)

当前文档覆盖 `jbge-core` 与 `jbge-client` 的 0.0.5 API，以及模组系统：构建期占位符与字段填充、清单与依赖校验、环境类型、模组加载器和服务端入口。服务端标准材质库、生存与冒险包尚未开始开发；`jbge-server` 目前只提供模组加载与初始化的服务端入口（`main` 与 `server`），完整服务端尚未正式开发。`cn.jbge.world` 目前是带 `@Epb` 标记的预留占位，世界模块尚未正式开发。客户端目前只是**测试渲染**，启动包中的临时演示代码不属于正式 API，详见 [Client](api/client/Client.md#渲染状态)。

## 模组系统

- [模组简介](api/mod/ModuleIntroduction.md)
- [模组入口点](api/mod/ModuleEntrypoints.md)
- [模组依赖](api/mod/ModuleDependency.md)
- [模组注册表](api/mod/ModuleRegistry.md)
- [模组加载器](api/mod/ModuleLoader.md)

## 核心模块 jbge-core

### 入口

- [JavaBlockGameEngine](api/core/java/JavaBlockGameEngine.md)

### api

- [Identifier](api/core/api/Identifier.md)
- [WithIdentifier](api/core/api/WithIdentifier.md)
- [RegistryKey](api/core/api/RegistryKey.md)
- [Registries](api/core/api/Registries.md)
- [Registrable](api/core/api/Registrable.md)
- [Registrable2](api/core/api/Registrable2.md)
- [AbstractRegistrable](api/core/api/AbstractRegistrable.md)
- [AbstractRegistrable2](api/core/api/AbstractRegistrable2.md)
- [AbstractRegistrable3](api/core/api/AbstractRegistrable3.md)
- [Lockable](api/core/api/Lockable.md)
- [Invoke](api/core/api/Invoke.md)
- [Epb](api/core/api/Epb.md)
- [Properties](api/core/api/Properties.md)
- [PropertiesType](api/core/api/PropertiesType.md)
- [ColorRGBA](api/core/api/ColorRGBA.md)
- [ModInitializer](api/core/api/ModInitializer.md)
- [ClientModInitializer](api/core/api/ClientModInitializer.md)
- [ServerModInitializer](api/core/api/ServerModInitializer.md)
- [ModLoader](api/core/api/ModLoader.md)
- [ModInfo](api/core/api/ModInfo.md)
- [ModEntry](api/core/api/ModEntry.md)
- [BuildTimeFill](api/core/api/BuildTimeFill.md)
- [Fields](api/core/api/Fields.md)
- [Version](api/core/api/Version.md)
- [EnvironmentType](api/core/api/EnvironmentType.md)

### asset

- [AssetsManager](api/core/asset/AssetsManager.md)
- [Reloadable](api/core/asset/Reloadable.md)
- [ReloadFailureException](api/core/asset/ReloadFailureException.md)

### block

- [Block](api/core/block/Block.md)
- [BlockProperties](api/core/block/BlockProperties.md)
- [BlockState](api/core/block/BlockState.md)
- [BlockGroup](api/core/block/BlockGroup.md)
- [BlockStateGroup](api/core/block/BlockStateGroup.md)
- [BlockModel](api/core/block/BlockModel.md)

### language

- [LanguageType](api/core/language/LanguageType.md)
- [LanguageProvider](api/core/language/LanguageProvider.md)

### light

- [LightLevel](api/core/light/LightLevel.md)

### util

- [MathUtil](api/core/util/MathUtil.md)

### world（`@Epb` 预留占位，尚未正式开发）

- [WorldTemplate](api/core/world/WorldTemplate.md)
- [Section](api/core/world/Section.md)
- [Chunk](api/core/world/Chunk.md)

## 客户端模块 jbge-client

### 入口与 api

- [Client](api/client/Client.md)
- [ClientRegistries](api/client/api/ClientRegistries.md)
- [ConfigGroup](api/client/api/ConfigGroup.md)
- [ConfigBlock](api/client/api/ConfigBlock.md)
- [ConfigValue](api/client/api/ConfigValue.md)
- [Function](api/client/api/Function.md)
- [Host](api/client/api/Host.md)

### event

- [Publisher](api/client/event/Publisher.md)
- [Subscriber](api/client/event/Subscriber.md)
- [ClientEvent](api/client/event/ClientEvent.md)
- [Publishers](api/client/event/Publishers.md)

### launcher

- [WindowHost](api/client/launcher/WindowHost.md)
- [RuntimeContext](api/client/launcher/RuntimeContext.md)
- [DesktopAssetsManager](api/client/launcher/DesktopAssetsManager.md)

启动包内的临时 3D 演示仅用于测试渲染与输入，尚未正式编写渲染；不列入正式 API 文档。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2027-01-01
