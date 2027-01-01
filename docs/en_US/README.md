# JBGE English Documentation (0.0.5)

If you need the Chinese version, see [中文](/docs/zh_CN/README.md)

These docs cover the `jbge-core` and `jbge-client` APIs in 0.0.5, plus the mod system: build-time placeholders and field filling, manifest and dependency validation, environment types, the mod loader and the server entry point. The server standard material library and the survival/adventure pack have not been started; `jbge-server` currently provides only the server entry points for mod loading and initialization (`main` and `server`), and the full server has not been formally developed. `cn.jbge.world` is currently a reserved placeholder marked with `@Epb`; the world module has not been formally developed. The client is only at the **test rendering** stage; temporary demo code in the launcher package is not an official API—see [Client](api/client/Client.md#rendering-status).

## Mod system

- [Mod Introduction](api/mod/ModuleIntroduction.md)
- [Mod Entrypoints](api/mod/ModuleEntrypoints.md)
- [Mod Dependencies](api/mod/ModuleDependency.md)
- [Mod Registry](api/mod/ModuleRegistry.md)
- [Mod Loader](api/mod/ModuleLoader.md)

## Core module jbge-core

### Entry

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

### world (`@Epb` reserved placeholders; not formally developed)

- [WorldTemplate](api/core/world/WorldTemplate.md)
- [Section](api/core/world/Section.md)
- [Chunk](api/core/world/Chunk.md)

## Client module jbge-client

### Entry and api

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

The temporary 3D demo in the launcher package is only for testing rendering and input; a formal renderer has not been written and the demo is not part of the official API docs.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
