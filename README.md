# JBGE — Java Block Game Engine

Website of [JBGE](https://jbge.cn), served from the `gh-pages` branch and mapped to the `jbge.cn` domain via `CNAME`.

JBGE is a personal hobby project: a block game with mod support, which can barely be called half an engine. Updates are irregular and it is not recommended for actual use — if you want something to build with, check out other projects instead. The current focus is the game itself, on desktop only. It uses [LWJGL](https://www.lwjgl.org) as the base; the engine and its modules live in the main repository: [juicefries/jbge](https://github.com/juicefries/jbge).

## Pages

- `index.html` — landing page
- `docs.html` — documentation reader with version and language pickers
- `licenses.html` — dependencies and license texts

## Documentation

The docs reader does not keep its own copy of the current docs. It reads Markdown from the main repository (`juicefries/jbge`, branch `main`):

- current (`0.0.4`): `docs/<lang>/...`
- `0.0.3`: read from the `V0.0.3` Git tag (`docs/<lang>/...`), not stored in this branch
- `0.0.2`: read from the `V0.0.2` Git tag (`docs/<lang>/...`), not stored in this branch
- archived `0.0.1`: `docs/<lang>/api/mod/0.0.1/*.md`, kept in this branch as a frozen snapshot

The primary source is jsDelivr (`https://cdn.jsdelivr.net/gh/juicefries/jbge@main/docs`) with `raw.githubusercontent.com` as the fallback. A version can override `source`/`fallback` (as `0.0.3` and `0.0.2` do) to point at its own tag. The version, language and file index is `assets/docs-index.json`; update it when a new documentation version is published.

`0.0.1` uses a version subdirectory; from `0.0.2` on, the docs directory only holds the current version.
