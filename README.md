# JBGE — Java Block Game Engine

Website of [JBGE](https://jbge.cn), served from the `gh-pages` branch and mapped to the `jbge.cn` domain via `CNAME`.

JBGE is a block game that is half game, half engine. It uses [LWJGL](https://www.lwjgl.org) as the base; the engine and its modules live in the main repository: [juicefries/jbge](https://github.com/juicefries/jbge).

## Pages

- `index.html` — landing page
- `docs.html` — documentation reader with version and language pickers
- `licenses.html` — dependencies and license texts
- `mini_game/zjxn.html` — mini game

## Documentation

The docs reader does not keep its own copy of the current docs. It reads Markdown from the main repository (`juicefries/jbge`, branch `main`):

- current version: `docs/<lang>/api/mod/*.md`
- archived `0.0.1`: `docs/<lang>/api/mod/0.0.1/*.md`, kept in this branch as a frozen snapshot

The primary source is jsDelivr (`https://cdn.jsdelivr.net/gh/juicefries/jbge@main/docs`) with `raw.githubusercontent.com` as the fallback. The version, language and file index is `assets/docs-index.json`; update it when a new documentation version is published.

`0.0.1` uses a version subdirectory; from `0.0.2` on, the docs directory only holds the current version.
