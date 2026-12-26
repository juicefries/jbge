# JBGE 中文文档（0.0.3）

若需要英文版请见 [English](/docs/en_US/README.md)

当前只覆盖 `jbge-core` 与 `jbge-client` 的现有 API。场景包暂不编写；服务端模块尚未实现，不在本次范围内。英文版见 [English](/docs/en_US/README.md)。

## 模组系统

- [模组简介](api/mod/ModuleIntroduction.md)
- [模组入口点](api/mod/ModuleEntrypoints.md)
- [模组依赖](api/mod/ModuleDependency.md)
- [模组注册表](api/mod/ModuleRegistry.md)
- [模组加载器](api/mod/ModuleLoader.md)

## 核心模块 jbge-core

### api

- [Identifier](api/core/api/Identifier.md)
- [RegistryKey](api/core/api/RegistryKey.md)
- [Registries](api/core/api/Registries.md)
- [Registrable](api/core/api/Registrable.md)
- [ColorRGBA](api/core/api/ColorRGBA.md)
- [ModInitializer](api/core/api/ModInitializer.md)
- [ClientModInitializer](api/core/api/ClientModInitializer.md)
- [ModLoader](api/core/api/ModLoader.md)
- [ModInfo](api/core/api/ModInfo.md)
- [ModEntry](api/core/api/ModEntry.md)

### asset

- [AssetsManager](api/core/asset/AssetsManager.md)

## 客户端模块 jbge-client

### 入口与 api

- [Client](api/client/Client.md)
- [ConfigGroup](api/client/api/ConfigGroup.md)
- [ConfigBlock](api/client/api/ConfigBlock.md)
- [ConfigValue](api/client/api/ConfigValue.md)
- [ClientRegistries](api/client/api/ClientRegistries.md)
- [Function](api/client/api/Function.md)
- [Host](api/client/api/Host.md)
- [Lockable](api/client/api/Lockable.md)

### event

- [Publisher](api/client/event/Publisher.md)
- [Subscriber](api/client/event/Subscriber.md)
- [ClientEvent](api/client/event/ClientEvent.md)
- [Publishers](api/client/event/Publishers.md)

### launcher

- [WindowHost](api/client/launcher/WindowHost.md)
- [RuntimeContext](api/client/launcher/RuntimeContext.md)
- [DesktopAssetsManager](api/client/launcher/DesktopAssetsManager.md)

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
