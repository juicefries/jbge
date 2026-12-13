# Module Entrypoints

If you need the Chinese version, see [中文](/docs/zh_CN/api/mod/ModuleEntrypoints.md)

## Introduction

Entry points describe where a mod starts executing at runtime.

Starting with 0.0.2, there are two kinds of entry points:

* `main` The main entry point, executed on both the server and the client.
* `client` The client entry point, executed on the client only.

A mod may declare only one of them, or both.

## Declaration

Fill them in `entrypoints` of `mod.json`:

* A single entry point may be written as a string or as an array of strings.
* Entry points in an array are executed in order.
* The same entry class is executed only once.

```json
{
  "entrypoints" : {
    "main" : "org.example.ExampleMod",
    "client" : ["org.example.ExampleClientMod"]
  }
}
```

A `main` entry class must implement `cn.jbge.api.ModInitializer`.
A `client` entry class must implement `cn.jbge.api.ClientModInitializer`.

## Timing

The loader sorts mods by their dependencies first, then initializes in phases:

1. `main` phase: every mod's `main` entry points are executed in order.
2. `client` phase: after the `main` phase finishes, a client host executes every mod's `client` entry points.

A pure server host only runs the `main` phase and never touches `client` entry points.

## Mods without entry points

A mod that declares no entry point is still discovered and sorted, and the host
writes it into `mods/index.json`, but it is not initialized. The log shows
"discovered but not initialized".

## Class loading

Entry classes are loaded only when their phase actually runs, never during discovery.
So when a client mod is put on a server, the server does not fail because the client
classes are missing, as long as it never runs that mod's `client` entry point.

If an entry class really cannot be found, or does not implement the required
interface, loading fails with the mod ID, the entry point kind and the class name.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash(AI)

##### Date-2026-12-12
