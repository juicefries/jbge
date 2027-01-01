# JBGE — Java Block Game Engine

Website of [JBGE](https://jbge.cn), served from the `gh-pages` branch and mapped to the `jbge.cn` domain via `CNAME`.

JBGE is a personal hobby project: a block game with mod support, which can barely be called half an engine. Updates are irregular and it is not recommended for actual use — if you want something to build with, check out other projects instead. The current focus is the game itself, on desktop only. It uses [LWJGL](https://www.lwjgl.org) as the base; the engine and its modules live in the main repository: [juicefries/jbge](https://github.com/juicefries/jbge).

## Pages

- `index.html` — landing page
- `docs.html` — documentation reader with version/language pickers, search and downloads
- `licenses.html` — dependencies and license texts

## Documentation

The docs reader no longer keeps a hand-maintained copy of the current catalogue. On load it fetches **`docs/index.json` from the main repository** (`juicefries/jbge`, branch `main`), trying jsDelivr first and `raw.githubusercontent.com` second. That file is the source of truth for the current release (currently `0.0.5`) and every version from `0.0.5` onward; publishing a new docs version only needs a main-repo change.

Every entry in the main index has the shape:

```json
{
  "schemaVersion": 1,
  "repo": "juicefries/jbge",
  "ref": "main",
  "source": "https://cdn.jsdelivr.net/gh/juicefries/jbge@main/docs",
  "fallback": "https://raw.githubusercontent.com/juicefries/jbge/main/docs",
  "versions": [
    {
      "id": "0.0.5",
      "label": "0.0.5",
      "available": true,
      "langs": [
        {
          "id": "zh_CN",
          "label": "中文",
          "groups": [
            { "title": "模组系统", "items": [{ "title": "模组简介", "path": "api/mod/ModuleIntroduction.md" }] }
          ]
        }
      ]
    }
  ]
}
```

### Legacy versions and redirects

Older releases were published before the main-repo index existed, so they need special handling:

- `0.0.4`, `0.0.3` and `0.0.2` are listed in the frozen local `assets/docs-legacy.json`. Their docs are still fetched from their own Git tags (`V0.0.4`, `V0.0.3`, `V0.0.2`); the legacy catalogue is merged **after** the main index and never overrides a version id present in the main index.
- `0.0.1` has no docs package and only survives as a local archive in this branch under `docs/<lang>/api/mod/0.0.1/`. Its legacy source is `docs`, so it is read from this branch. Old links that omit the `0.0.1/` segment (for example `#/0.0.1/zh_CN/api/mod/ModuleIntroduction.md`) redirect to the archived path (`api/mod/0.0.1/ModuleIntroduction.md`).
- A version missing from the main index but present in the legacy catalogue resolves through the legacy entry. If the main index cannot be fetched, the reader falls back to the legacy catalogue and shows the newest legacy version instead of a blank page.
- If a version/path is unknown, the reader redirects to the first document of the current (or newest legacy) version, keeping the page usable.

For local testing before pushing main, append `?mainBase=http://127.0.0.1:8124/__main` to `docs.html` (or set `window.JBGE_MAIN_BASE`) to serve a local copy of the main repository's root under that URL; otherwise no preview override is used. Normal deployments use the main-repo URLs directly.

The version, language and file index is no longer `assets/docs-index.json`; the only site-maintained catalogue left is `assets/docs-legacy.json`.

## Licenses

`licenses.html` no longer stores `LICENSE`, `NOTICE` or `licenses/` locally:

- The card list is parsed at runtime from **`NOTICE` in the main repository** (`raw.githubusercontent.com` first, jsDelivr fallback), including the `Fonts:` section.
- License full texts are fetched from `licenses/<dir>/<file>` in the main repository. The page reads the main repo tree via the GitHub tree API to find license files for newly added dependencies, with a small known-path map only for disambiguating current entries and for offline fallback. If a file cannot be matched, the card links to the main repo's `licenses/` directory instead.
- Project license/notice links point at the main repository (`blob/main/LICENSE` and `blob/main/NOTICE`).

Local preview: `python -m http.server 8000` from this branch, then open `http://127.0.0.1:8000/docs.html` or `/licenses.html`. The site needs outbound network access to the main repository (raw/CDN/GitHub API); nothing except `0.0.1` docs is served from this branch.

## Assets

- `assets/site.css` — shared styling including the redesigned docs tree
- `assets/i18n.js` — zh/en UI text
- `assets/docs.js` — docs reader, Markdown renderer, search and download
- `assets/docs-legacy.json` — frozen catalogue for pre-index releases
