/* JBGE website — documentation reader.
 * A small, dependency-free Markdown renderer plus the docs page controller.
 * Current docs and their index live in the main repository (juicefries/jbge/docs):
 * docs/index.json describes the current release, while older releases that ship
 * an index are discovered automatically from the repository's version tags.
 * Releases older than that have no index in their tags, so their catalogue stays
 * frozen in assets/docs-legacy.json; 0.0.1 is read from this branch's docs/. */
(function () {
    'use strict';

    var MAIN_REPO = 'juicefries/jbge';
    var MAIN_REF = 'main';
    var MAIN_INDEX_URLS = [
        'https://cdn.jsdelivr.net/gh/' + MAIN_REPO + '@' + MAIN_REF + '/docs/index.json',
        'https://raw.githubusercontent.com/' + MAIN_REPO + '/' + MAIN_REF + '/docs/index.json'
    ];
    var TAGS_API_URL = 'https://api.github.com/repos/' + MAIN_REPO + '/tags?per_page=100';
    var TAG_CACHE_KEY = 'jbge-docs-tags-v1';
    var TAG_CACHE_TTL_MS = 5 * 60 * 1000;
    var LEGACY_INDEX_URL = 'assets/docs-legacy.json';
    var LEGACY_SOURCES = {
        '0.0.4': {
            source: 'https://cdn.jsdelivr.net/gh/juicefries/jbge@V0.0.4/docs',
            fallback: 'https://raw.githubusercontent.com/juicefries/jbge/V0.0.4/docs'
        },
        '0.0.3': {
            source: 'https://cdn.jsdelivr.net/gh/juicefries/jbge@V0.0.3/docs',
            fallback: 'https://raw.githubusercontent.com/juicefries/jbge/V0.0.3/docs'
        },
        '0.0.2': {
            source: 'https://cdn.jsdelivr.net/gh/juicefries/jbge@V0.0.2/docs',
            fallback: 'https://raw.githubusercontent.com/juicefries/jbge/V0.0.2/docs'
        },
        '0.0.1': {
            source: 'docs',
            fallback: ''
        }
    };

    function T(key) {
        return (window.JBGE_I18N && window.JBGE_I18N.t(key)) || key;
    }

    function siteLang() {
        return window.JBGE_I18N ? window.JBGE_I18N.lang : 'zh';
    }

    function docLangOf(site) {
        return site === 'en' ? 'en_US' : 'zh_CN';
    }

    function siteLangOf(docLang) {
        return docLang === 'en_US' ? 'en' : 'zh';
    }

    /* ------------------------------------------------------------------ */
    /* Markdown renderer                                                   */
    /* ------------------------------------------------------------------ */

    function esc(s) {
        return String(s)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function escAttr(s) {
        return esc(s).replace(/"/g, '&quot;');
    }

    var JAVA_KW = new Set((
        'abstract assert boolean break byte case catch char class const continue default do double ' +
        'else enum extends final finally float for goto if implements import instanceof int interface ' +
        'long native new package private protected public return short static strictfp super switch ' +
        'synchronized this throw throws transient try void volatile while var record sealed permits ' +
        'yield true false null'
    ).split(/\s+/));

    var JSON_KW = new Set(['true', 'false', 'null']);

    function highlight(code, lang) {
        var isJson = lang === 'json';
        var out = '';
        var i = 0;
        var n = code.length;

        while (i < n) {
            var ch = code[i];
            var next = code[i + 1];

            if (!isJson && ch === '/' && next === '/') {
                var eol = code.indexOf('\n', i);
                if (eol < 0) eol = n;
                out += '<span class="tok-com">' + esc(code.slice(i, eol)) + '</span>';
                i = eol;
                continue;
            }

            if (!isJson && ch === '/' && next === '*') {
                var endc = code.indexOf('*/', i + 2);
                endc = endc < 0 ? n : endc + 2;
                out += '<span class="tok-com">' + esc(code.slice(i, endc)) + '</span>';
                i = endc;
                continue;
            }

            if (ch === '"' || ch === "'") {
                var j = i + 1;
                while (j < n) {
                    if (code[j] === '\\') { j += 2; continue; }
                    if (code[j] === ch) { j += 1; break; }
                    if (code[j] === '\n') break;
                    j += 1;
                }
                out += '<span class="tok-str">' + esc(code.slice(i, j)) + '</span>';
                i = j;
                continue;
            }

            if (ch === '@' && !isJson) {
                var k = i + 1;
                while (k < n && /[A-Za-z0-9_$]/.test(code[k])) k += 1;
                out += '<span class="tok-ann">' + esc(code.slice(i, k)) + '</span>';
                i = k;
                continue;
            }

            if (/[0-9]/.test(ch) && (i === 0 || /[^A-Za-z0-9_$]/.test(code[i - 1]))) {
                var m = i + 1;
                while (m < n && /[0-9a-fA-FxX._]/.test(code[m])) m += 1;
                if (m < n && (code[m] === 'e' || code[m] === 'E')) {
                    m += 1;
                    if (m < n && (code[m] === '+' || code[m] === '-')) m += 1;
                    while (m < n && /[0-9]/.test(code[m])) m += 1;
                }
                while (m < n && /[lLfFdD]/.test(code[m])) m += 1;
                out += '<span class="tok-num">' + esc(code.slice(i, m)) + '</span>';
                i = m;
                continue;
            }

            if (/[A-Za-z_$]/.test(ch)) {
                var w = i + 1;
                while (w < n && /[A-Za-z0-9_$]/.test(code[w])) w += 1;
                var word = code.slice(i, w);
                if (isJson ? JSON_KW.has(word) : JAVA_KW.has(word)) {
                    out += '<span class="tok-kw">' + esc(word) + '</span>';
                } else {
                    out += esc(word);
                }
                i = w;
                continue;
            }

            out += esc(ch);
            i += 1;
        }
        return out;
    }

    function inline(text) {
        var codes = [];
        var s = String(text).replace(/`([^`\n]+)`/g, function (m, c) {
            codes.push(c);
            return '\u0000C' + (codes.length - 1) + '\u0000';
        });

        s = esc(s);

        s = s.replace(/\[([^\]]*)\]\(([^)\s]+)\)/g, function (m, label, href) {
            var raw = href.replace(/&amp;/g, '&');
            var attrs = 'href="' + escAttr(raw) + '"';
            if (/^https?:\/\//i.test(raw)) {
                attrs += ' target="_blank" rel="noopener"';
            }
            return '<a ' + attrs + '>' + label + '</a>';
        });

        s = s.replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>');
        s = s.replace(/(^|[^*])\*([^*\n]+)\*/g, '$1<em>$2</em>');

        s = s.replace(/\u0000C(\d+)\u0000/g, function (m, idx) {
            return '<code>' + esc(codes[+idx]) + '</code>';
        });

        return s;
    }

    function renderMarkdown(src) {
        var lines = String(src).replace(/\r\n?/g, '\n').split('\n');
        var out = [];
        var i = 0;

        function isFence(line) {
            return /^ {0,3}(`{3,}|~{3,})/.test(line);
        }
        function isHeading(line) {
            return /^ {0,3}#{1,6}\s+/.test(line);
        }
        function isUl(line) {
            return /^ {0,3}[-*+]\s+/.test(line);
        }
        function isOl(line) {
            return /^ {0,3}\d+\.\s+/.test(line);
        }
        function isQuote(line) {
            return /^ {0,3}>\s?/.test(line);
        }
        function isHr(line) {
            return /^ {0,3}(?:-{3,}|\*{3,}|_{3,})\s*$/.test(line);
        }
        function isTableSep(line) {
            return /^\s*\|?[\s:|-]+\|[\s:|-]*$/.test(line) && line.indexOf('-') >= 0;
        }
        function isBlockStart(line) {
            return isFence(line) || isHeading(line) || isUl(line) || isOl(line) ||
                isQuote(line) || isHr(line) || isTableSep(line);
        }

        while (i < lines.length) {
            var line = lines[i];

            if (!line.trim()) { i += 1; continue; }

            /* fenced code block */
            if (isFence(line)) {
                var fm = line.match(/^ {0,3}(`{3,}|~{3,})\s*([\w+-]*)\s*$/);
                if (!fm) { out.push('<p>' + inline(line) + '</p>'); i += 1; continue; }
                var marker = fm[1];
                var lang = fm[2] || '';
                var tick = marker.charAt(0);
                var closeRe = new RegExp('^ {0,3}' + tick.replace(/[\\^$.*+?()[\]{}|]/g, '\\$&') + '{' + marker.length + ',}\\s*$');
                var buf = [];
                i += 1;
                while (i < lines.length && !closeRe.test(lines[i])) {
                    buf.push(lines[i]);
                    i += 1;
                }
                i += 1;
                var cls = lang ? ' class="language-' + escAttr(lang) + '"' : '';
                out.push('<pre><code' + cls + '>' + highlight(buf.join('\n'), lang) + '</code></pre>');
                continue;
            }

            /* heading */
            var hm = line.match(/^ {0,3}(#{1,6})\s+(.*?)\s*#*\s*$/);
            if (hm) {
                var lv = hm[1].length;
                out.push('<h' + lv + '>' + inline(hm[2]) + '</h' + lv + '>');
                i += 1;
                continue;
            }

            /* horizontal rule */
            if (isHr(line)) {
                out.push('<hr>');
                i += 1;
                continue;
            }

            /* blockquote */
            if (isQuote(line)) {
                var qs = [];
                while (i < lines.length && isQuote(lines[i])) {
                    qs.push(lines[i].replace(/^ {0,3}>\s?/, ''));
                    i += 1;
                }
                out.push('<blockquote>' + renderMarkdown(qs.join('\n')) + '</blockquote>');
                continue;
            }

            /* table */
            if (line.indexOf('|') >= 0 && isTableSep(lines[i + 1] || '') && /^\s*\|.*\|\s*$/.test(line)) {
                var cells = function (row) {
                    row = row.trim();
                    if (row.charAt(0) === '|') row = row.slice(1);
                    if (row.charAt(row.length - 1) === '|') row = row.slice(0, -1);
                    return row.split('|').map(function (c) { return c.trim(); });
                };
                var head = cells(line);
                var aligns = cells(lines[i + 1] || '').map(function (c) {
                    var left = c.charAt(0) === ':';
                    var right = c.charAt(c.length - 1) === ':';
                    return left && right ? 'center' : right ? 'right' : left ? 'left' : '';
                });
                var rows = [];
                var j = i + 2;
                while (j < lines.length && /^\s*\|.*\|\s*$/.test(lines[j])) {
                    rows.push(cells(lines[j]));
                    j += 1;
                }
                var t = '<table><thead><tr>';
                head.forEach(function (c, k) {
                    t += '<th' + (aligns[k] ? ' style="text-align:' + aligns[k] + '"' : '') + '>' + inline(c) + '</th>';
                });
                t += '</tr></thead><tbody>';
                rows.forEach(function (r) {
                    t += '<tr>';
                    for (var k = 0; k < head.length; k += 1) {
                        t += '<td' + (aligns[k] ? ' style="text-align:' + aligns[k] + '"' : '') + '>' + inline(r[k] || '') + '</td>';
                    }
                    t += '</tr>';
                });
                t += '</tbody></table>';
                out.push(t);
                i = j;
                continue;
            }

            /* unordered list */
            if (isUl(line)) {
                i = renderList(i, false, out);
                continue;
            }

            /* ordered list */
            if (isOl(line)) {
                i = renderList(i, true, out);
                continue;
            }

            /* paragraph */
            var ps = [];
            while (i < lines.length && lines[i].trim() && !isBlockStart(lines[i])) {
                ps.push(lines[i]);
                i += 1;
            }
            out.push('<p>' + inline(ps.join(' ')) + '</p>');
        }

        return out.join('\n');

        function renderList(start, ordered, sink) {
            var re = ordered ? /^ {0,3}\d+\.\s+(.*)$/ : /^ {0,3}[-*+]\s+(.*)$/;
            var items = [];
            var k = start;
            while (k < lines.length) {
                var mm = lines[k].match(re);
                if (mm) {
                    items.push(mm[1]);
                    k += 1;
                    continue;
                }
                if (items.length && lines[k].trim() && !isBlockStart(lines[k])) {
                    items[items.length - 1] += ' ' + lines[k].trim();
                    k += 1;
                    continue;
                }
                break;
            }
            var tag = ordered ? 'ol' : 'ul';
            sink.push('<' + tag + '>' + items.map(function (it) {
                return '<li>' + inline(it) + '</li>';
            }).join('') + '</' + tag + '>');
            return k;
        }
    }

    /* ------------------------------------------------------------------ */
    /* Docs page controller                                                */
    /* ------------------------------------------------------------------ */

    var article = document.getElementById('doc-article');
    var tocBox = document.getElementById('doc-toc');
    var pagerBox = document.getElementById('doc-pager');
    var sidebarNav = document.getElementById('doc-tree');
    var sidebar = document.getElementById('doc-sidebar');
    var langBox = document.getElementById('lang-switch');
    var versionBox = document.getElementById('version-switch');
    var metaBox = document.getElementById('doc-meta');

    var state = { index: null, version: null, lang: null, path: null };
    var docRequestId = 0;
    var treeState = {};
    var docCache = {};
    var searchIndexCache = {};
    var searchIndexLoading = {};
    var releasesCache = null;
    var downloadBusy = false;
    var MAX_SEARCH_LENGTH = 120;
    var searchBox = document.getElementById('doc-search-box');
    var searchInput = document.getElementById('doc-search');
    var searchClear = document.getElementById('doc-search-clear');
    var searchResults = document.getElementById('doc-search-results');
    var downloadBtn = document.getElementById('doc-download');
    var downloadStatus = document.getElementById('doc-download-status');

    function versions() {
        return (state.index && state.index.versions) || [];
    }

    function findVersion(id) {
        var list = versions();
        for (var i = 0; i < list.length; i += 1) {
            if (list[i].id === id) return list[i];
        }
        return null;
    }

    function currentVersion() {
        var v = findVersion(state.version);
        if (v) return v;
        var list = versions();
        for (var i = 0; i < list.length; i += 1) {
            if (list[i].available) return list[i];
        }
        return list[0] || null;
    }

    function findLang(version, langId) {
        if (!version || !version.langs) return null;
        for (var i = 0; i < version.langs.length; i += 1) {
            if (version.langs[i].id === langId) return version.langs[i];
        }
        return null;
    }

    function findDoc(version, langId, path) {
        var lang = findLang(version, langId);
        if (!lang) return null;
        for (var g = 0; g < lang.groups.length; g += 1) {
            var items = lang.groups[g].items;
            for (var k = 0; k < items.length; k += 1) {
                if (items[k].path === path) {
                    return { group: lang.groups[g], item: items[k], index: k };
                }
            }
        }
        return null;
    }

    function firstDoc(version, langId) {
        var lang = findLang(version, langId);
        if (!lang || !lang.groups.length || !lang.groups[0].items.length) return null;
        return { group: lang.groups[0], item: lang.groups[0].items[0] };
    }

    function defaultLangOf(version) {
        if (!version || !version.langs || !version.langs.length) return null;
        var preferred = docLangOf(siteLang());
        if (findLang(version, preferred)) return preferred;
        return version.langs[0].id;
    }

    function flatDocs(version, langId) {
        var lang = findLang(version, langId);
        var out = [];
        if (!lang) return out;
        lang.groups.forEach(function (g) {
            g.items.forEach(function (it) {
                out.push({ group: g, item: it });
            });
        });
        return out;
    }

    function versionSource(version) {
        var source = (version && version.source) || (state.index && state.index.source) || '';
        return String(source).replace(/\/+$/, '');
    }

    function versionFallback(version) {
        var fallback = (version && version.fallback) || (state.index && state.index.fallback) || '';
        return String(fallback).replace(/\/+$/, '');
    }

    function docUrl(version, langId, path) {
        return versionSource(version) + '/' + langId + '/' + path;
    }

    function fallbackUrl(version, langId, path) {
        var base = versionFallback(version);
        return base ? base + '/' + langId + '/' + path : null;
    }

    function sourceLabel(version) {
        var raw = versionSource(version);
        if (!raw) return T('docs.sourceMain');
        if (!/^https?:\/\//i.test(raw)) return T('docs.sourceLocal');
        var cdn = /@([^/]+)\/docs\/?$/.exec(raw);
        var rawRef = /\/jbge\/([^/]+)\/docs\/?$/.exec(raw);
        var ref = (cdn && cdn[1]) || (rawRef && rawRef[1]) || MAIN_REF;
        if (!ref || ref === MAIN_REF) return T('docs.sourceMain');
        return T('docs.sourceTag').replace('{tag}', ref);
    }

    var FETCH_TIMEOUT_MS = 10000;

    function fetchText(url, timeoutMs) {
        var controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
        var timer = null;
        if (controller) {
            timer = setTimeout(function () { controller.abort(); }, timeoutMs || FETCH_TIMEOUT_MS);
        }
        var options = { cache: 'no-cache' };
        if (controller) options.signal = controller.signal;
        return fetch(url, options).then(function (res) {
            if (timer) clearTimeout(timer);
            if (!res.ok) throw new Error('HTTP ' + res.status);
            return res.text();
        }).catch(function (err) {
            if (timer) clearTimeout(timer);
            if (err && err.name === 'AbortError') throw new Error('timeout');
            throw new Error((err && err.message) || 'fetch failed');
        });
    }

    function getMainBaseOverride() {
        var raw = null;
        try {
            raw = new URLSearchParams(window.location.search).get('mainBase');
        } catch (e) { /* ignore */ }
        if (!raw && window.JBGE_MAIN_BASE) raw = window.JBGE_MAIN_BASE;
        return raw ? String(raw).replace(/\/+$/, '') : '';
    }

    function fetchFirstText(urls) {
        var index = 0;
        function attempt() {
            if (index >= urls.length) return Promise.reject(new Error('all sources failed'));
            var url = urls[index];
            index += 1;
            return fetchText(url).catch(function (err) {
                if (index < urls.length) return attempt();
                throw err;
            });
        }
        return attempt();
    }

    function copyObject(value) {
        var out = {};
        if (!value || typeof value !== 'object') return out;
        Object.keys(value).forEach(function (key) { out[key] = value[key]; });
        return out;
    }

    function normalizeTagVersion(tagName) {
        var name = String(tagName || '').trim();
        if (!/^[vV]?\d+(?:\.\d+)+(?:[-+][0-9A-Za-z.-]+)?$/.test(name)) return null;
        return name.replace(/^[vV](?=\d)/, '');
    }

    function buildTagMap(tags) {
        var map = {};
        (Array.isArray(tags) ? tags : []).forEach(function (entry) {
            var tag = entry && entry.name ? String(entry.name) : '';
            var version = normalizeTagVersion(tag);
            if (version && !map[version]) map[version] = tag;
        });
        return map;
    }

    function tagBaseUrls(tag) {
        var encoded = encodeURIComponent(tag);
        return {
            source: 'https://cdn.jsdelivr.net/gh/' + MAIN_REPO + '@' + encoded + '/docs',
            fallback: 'https://raw.githubusercontent.com/' + MAIN_REPO + '/' + encoded + '/docs'
        };
    }

    function tagIndexUrls(tag) {
        var bases = tagBaseUrls(tag);
        return [bases.source + '/index.json', bases.fallback + '/index.json'];
    }

    function bindVersionToTag(version, tag) {
        if (!version || version.source || !tag) return version;
        var bases = tagBaseUrls(tag);
        version.source = bases.source;
        version.fallback = bases.fallback;
        return version;
    }

    function compareVersionIds(a, b) {
        var left = String(a || '').replace(/^[vV](?=\d)/, '').split(/[.+-]/);
        var right = String(b || '').replace(/^[vV](?=\d)/, '').split(/[.+-]/);
        var len = Math.max(left.length, right.length);
        for (var i = 0; i < len; i += 1) {
            var ln = parseInt(left[i], 10);
            var rn = parseInt(right[i], 10);
            if (!isNaN(ln) && !isNaN(rn)) {
                if (ln !== rn) return ln - rn;
            } else if (String(left[i] || '') !== String(right[i] || '')) {
                return String(left[i] || '').localeCompare(String(right[i] || ''));
            }
        }
        return 0;
    }

    function normalizeLegacyVersion(version) {
        var copy = copyObject(version);
        var known = LEGACY_SOURCES[String(copy.id || '')];
        if (known) {
            if (!copy.source && known.source) copy.source = known.source;
            if (!copy.fallback && known.fallback) copy.fallback = known.fallback;
        }
        return copy;
    }

    /*
     * Merge order: the main index first, then indexes discovered from version
     * tags, then the frozen legacy catalogue. A version id present more than
     * once keeps its first occurrence. Versions without an explicit source are
     * bound to their own version tag, so releasing a newer version never makes
     * an old catalogue point at the newer docs directory.
     */
    function mergeIndexes(mainIndex, legacyIndex, tagIndexes, tagsByVersion) {
        var main = mainIndex && typeof mainIndex === 'object' ? mainIndex : null;
        var legacy = legacyIndex && typeof legacyIndex === 'object' ? legacyIndex : null;
        var tags = tagsByVersion || {};
        var discovered = Array.isArray(tagIndexes) ? tagIndexes : [];
        var defaultSource = 'https://cdn.jsdelivr.net/gh/' + MAIN_REPO + '@' + MAIN_REF + '/docs';
        var defaultFallback = 'https://raw.githubusercontent.com/' + MAIN_REPO + '/' + MAIN_REF + '/docs';
        var previewBase = getMainBaseOverride();
        if (previewBase) {
            defaultSource = previewBase + '/docs';
            defaultFallback = previewBase + '/docs';
        }

        var versions = [];
        var seen = {};
        function push(version) {
            if (!version || typeof version !== 'object' || !version.id) return;
            var id = String(version.id);
            if (seen[id]) return;
            seen[id] = true;
            versions.push(version);
        }

        if (main && Array.isArray(main.versions)) {
            main.versions.forEach(function (version) {
                var copy = copyObject(version);
                if (!copy.source && copy.id) bindVersionToTag(copy, tags[String(copy.id)]);
                push(copy);
            });
        }
        discovered.forEach(function (entry) {
            if (!entry || !entry.index || !Array.isArray(entry.index.versions)) return;
            entry.index.versions.forEach(function (version) {
                var copy = copyObject(version);
                if (!copy.source) bindVersionToTag(copy, tags[String(copy.id)] || entry.tag);
                push(copy);
            });
        });
        if (legacy && Array.isArray(legacy.versions)) {
            legacy.versions.forEach(function (version) { push(normalizeLegacyVersion(version)); });
        }
        versions.sort(function (a, b) { return compareVersionIds(b.id, a.id); });

        var topSource = previewBase ? previewBase + '/docs' : ((main && main.source) || defaultSource);
        var topFallback = previewBase ? previewBase + '/docs' : ((main && main.fallback) || defaultFallback);
        return {
            schemaVersion: (main && main.schemaVersion) || 1,
            repo: (main && main.repo) || MAIN_REPO,
            ref: (main && main.ref) || MAIN_REF,
            source: topSource,
            fallback: topFallback,
            versions: versions
        };
    }

    function loadRepoTags() {
        try {
            var cached = JSON.parse(window.sessionStorage.getItem(TAG_CACHE_KEY) || 'null');
            if (cached && Array.isArray(cached.tags) && cached.at && Date.now() - cached.at < TAG_CACHE_TTL_MS) {
                return Promise.resolve(cached.tags);
            }
        } catch (e) { /* ignore storage errors */ }
        return fetchText(TAGS_API_URL).then(function (text) {
            var list = JSON.parse(text);
            if (!Array.isArray(list)) throw new Error('bad tags response');
            try {
                window.sessionStorage.setItem(TAG_CACHE_KEY, JSON.stringify({ at: Date.now(), tags: list }));
            } catch (e) { /* ignore storage errors */ }
            return list;
        }).catch(function (err) {
            if (window.console && console.warn) console.warn('JBGE docs: repository tags unavailable.', err);
            return [];
        });
    }

    function loadDocsIndex() {
        var mainUrls = [];
        var previewBase = getMainBaseOverride();
        if (previewBase) {
            mainUrls.push(previewBase + '/docs/index.json');
        } else {
            mainUrls = MAIN_INDEX_URLS.slice();
        }
        var mainTask = fetchFirstText(mainUrls).then(function (text) {
            return JSON.parse(text);
        }).catch(function (err) {
            if (window.console && console.warn) console.warn('JBGE docs: main index unavailable, using legacy catalogue only.', err);
            return null;
        });
        var legacyTask = fetchText(LEGACY_INDEX_URL).then(function (text) {
            return JSON.parse(text);
        }).catch(function (err) {
            if (window.console && console.warn) console.warn('JBGE docs: legacy index unavailable.', err);
            return null;
        });
        var tagsTask = loadRepoTags();
        return Promise.all([mainTask, legacyTask, tagsTask]).then(function (results) {
            var mainIndex = results[0];
            var legacyIndex = results[1];
            var tagsByVersion = buildTagMap(results[2]);
            var base = mergeIndexes(mainIndex, legacyIndex, [], tagsByVersion);
            var have = {};
            base.versions.forEach(function (version) { have[version.id] = true; });
            var candidates = Object.keys(tagsByVersion).filter(function (id) {
                return !have[id] && !LEGACY_SOURCES[id];
            }).map(function (id) { return tagsByVersion[id]; });
            if (!candidates.length) {
                if (!base.versions.length) throw new Error('no documentation index available');
                return base;
            }
            var checks = candidates.slice(0, 30).map(function (tag) {
                return fetchFirstText(tagIndexUrls(tag)).then(function (text) {
                    var index = JSON.parse(text);
                    if (!index || !Array.isArray(index.versions)) return null;
                    return { tag: tag, index: index };
                }).catch(function () { return null; });
            });
            return Promise.all(checks).then(function (tagIndexes) {
                var found = tagIndexes.filter(function (item) { return !!item; });
                var index = mergeIndexes(mainIndex, legacyIndex, found, tagsByVersion);
                if (!index.versions.length) throw new Error('no documentation index available');
                return index;
            });
        });
    }

    function loadDoc(version, langId, path) {
        var primary = docUrl(version, langId, path);
        var secondary = fallbackUrl(version, langId, path);
        return fetchText(primary).catch(function (firstError) {
            if (!secondary) throw firstError;
            return fetchText(secondary).catch(function () {
                throw new Error(firstError.message + ' / fallback failed');
            });
        });
    }

    function docCacheKey(version, langId, path) {
        return version.id + '|' + langId + '|' + path;
    }

    function loadDocCached(version, langId, path) {
        var key = docCacheKey(version, langId, path);
        if (Object.prototype.hasOwnProperty.call(docCache, key)) {
            return Promise.resolve(docCache[key]);
        }
        return loadDoc(version, langId, path).then(function (text) {
            docCache[key] = text;
            return text;
        });
    }

    /* ------------------------------------------------------------------ */
    /* Full-text search                                                    */
    /* ------------------------------------------------------------------ */

    function plainTextFromMarkdown(src) {
        var lines = String(src || '').replace(/\r\n?/g, '\n').split('\n');
        var out = [];
        var inFence = false;
        lines.forEach(function (line) {
            if (/^ {0,3}(`{3,}|~{3,})/.test(line)) {
                inFence = !inFence;
                return;
            }
            if (!inFence) {
                if (/^ {0,3}#{1,6}\s+/.test(line)) line = line.replace(/^ {0,3}#{1,6}\s+/, '');
                if (/^ {0,3}>\s?/.test(line)) line = line.replace(/^ {0,3}>\s?/, '');
                if (line.indexOf('|') >= 0 && /^\s*\|?[\s:|-]+\|[\s:|-]*$/.test(line) && line.indexOf('-') >= 0) return;
            }
            out.push(line);
        });
        var text = out.join(' ');
        text = text.replace(/!\[([^\]]*)\]\([^)]+\)/g, '$1');
        text = text.replace(/\[([^\]]*)\]\([^)]+\)/g, '$1');
        text = text.replace(/`([^`]+)`/g, '$1');
        text = text.replace(/\*\*([^*]+)\*\*/g, '$1');
        text = text.replace(/__([^_]+)__/g, '$1');
        text = text.replace(/<[^>]+>/g, ' ');
        text = text.replace(/\|/g, ' ');
        return text.replace(/\s+/g, ' ').trim();
    }

    function buildSearchEntry(doc, text) {
        var content = plainTextFromMarkdown(text);
        return {
            path: doc.item.path,
            title: doc.item.title,
            group: doc.group.title,
            content: content,
            lowerTitle: doc.item.title.toLowerCase(),
            lowerGroup: doc.group.title.toLowerCase(),
            lowerPath: doc.item.path.toLowerCase(),
            lowerContent: content.toLowerCase()
        };
    }

    function loadSearchIndex(version, langId) {
        var key = version.id + '|' + langId;
        if (searchIndexCache[key]) return Promise.resolve(searchIndexCache[key]);
        if (searchIndexLoading[key]) return searchIndexLoading[key];
        var docs = flatDocs(version, langId);
        var entries = new Array(docs.length);
        var cursor = 0;
        function worker() {
            if (cursor >= docs.length) return Promise.resolve();
            var idx = cursor;
            cursor += 1;
            return loadDocCached(version, langId, docs[idx].item.path)
                .then(function (text) {
                    entries[idx] = buildSearchEntry(docs[idx], text);
                })
                .catch(function () {
                    entries[idx] = buildSearchEntry(docs[idx], '');
                })
                .then(worker);
        }
        var workers = [];
        var count = Math.min(6, docs.length);
        for (var i = 0; i < count; i += 1) workers.push(worker());
        searchIndexLoading[key] = Promise.all(workers).then(function () {
            var index = entries.filter(function (entry) { return !!entry; });
            searchIndexCache[key] = index;
            delete searchIndexLoading[key];
            return index;
        }, function (err) {
            delete searchIndexLoading[key];
            throw err;
        });
        return searchIndexLoading[key];
    }

    function searchDocs(index, rawQuery) {
        var tokens = rawQuery.toLowerCase().split(/\s+/).filter(function (t) { return t.length > 0; });
        if (!tokens.length) return [];
        var out = [];
        index.forEach(function (item) {
            var hay = item.lowerTitle + ' ' + item.lowerGroup + ' ' + item.lowerPath + ' ' + item.lowerContent;
            var ok = true;
            for (var i = 0; i < tokens.length; i += 1) {
                if (hay.indexOf(tokens[i]) < 0) { ok = false; break; }
            }
            if (!ok) return;
            var score = 0;
            tokens.forEach(function (t) {
                if (item.lowerTitle === t) score += 100;
                else if (item.lowerTitle.indexOf(t) === 0) score += 60;
                else if (item.lowerTitle.indexOf(t) >= 0) score += 40;
                if (item.lowerGroup.indexOf(t) >= 0) score += 8;
                if (item.lowerPath.indexOf(t) >= 0) score += 15;
                if (item.lowerContent.indexOf(t) >= 0) score += 5;
            });
            out.push({ item: item, score: score });
        });
        out.sort(function (a, b) {
            return b.score - a.score || a.item.title.localeCompare(b.item.title);
        });
        return out.map(function (x) { return x.item; });
    }

    function firstMatchPos(lower, tokens) {
        var pos = -1;
        tokens.forEach(function (t) {
            var p = lower.indexOf(t);
            if (p >= 0 && (pos < 0 || p < pos)) pos = p;
        });
        return pos;
    }

    function snippetAround(item, tokens) {
        var text = item.content;
        if (!text) return item.path;
        var pos = firstMatchPos(item.lowerContent, tokens);
        var start = 0;
        var end = Math.min(text.length, 120);
        if (pos >= 0) {
            start = Math.max(0, pos - 36);
            end = Math.min(text.length, pos + 96);
            if (start > 0 && /[\uDC00-\uDFFF]/.test(text.charAt(start))) start -= 1;
            if (end < text.length && /[\uD800-\uDBFF]/.test(text.charAt(end - 1))) end += 1;
        }
        return (start > 0 ? '…' : '') + text.slice(start, end) + (end < text.length ? '…' : '');
    }

    function highlightTokens(text, tokens) {
        var lower = String(text).toLowerCase();
        var ranges = [];
        tokens.forEach(function (t) {
            if (!t) return;
            var from = 0;
            var p = lower.indexOf(t, from);
            while (p >= 0) {
                ranges.push([p, p + t.length]);
                from = p + t.length;
                p = lower.indexOf(t, from);
            }
        });
        ranges.sort(function (a, b) { return a[0] - b[0] || b[1] - a[1]; });
        var merged = [];
        ranges.forEach(function (r) {
            var last = merged[merged.length - 1];
            if (last && r[0] <= last[1]) last[1] = Math.max(last[1], r[1]);
            else merged.push([r[0], r[1]]);
        });
        var html = '';
        var pos = 0;
        merged.forEach(function (r) {
            html += esc(text.slice(pos, r[0])) + '<mark>' + esc(text.slice(r[0], r[1])) + '</mark>';
            pos = r[1];
        });
        return html + esc(text.slice(pos));
    }

    function updateSearchTools() {
        if (searchBox) searchBox.classList.toggle('has-value', !!(searchInput && searchInput.value.length));
    }

    function sanitizeSearchQuery(value) {
        var s = String(value == null ? '' : value)
            .replace(/[\u0000-\u001F\u007F-\u009F]/g, ' ')
            .replace(/[\u00AD\u061C\u180E\u200B-\u200F\u202A-\u202E\u2060-\u206F\uFEFF]/g, '')
            .replace(/\s+/g, ' ')
            .trim();
        if (s.length > MAX_SEARCH_LENGTH) {
            s = s.slice(0, MAX_SEARCH_LENGTH);
            if (/[\uD800-\uDBFF]$/.test(s)) s = s.slice(0, -1);
            s = s.trim();
        }
        return s;
    }

    function renderSearchResults() {
        if (!searchInput || !searchResults) return;
        updateSearchTools();
        var query = sanitizeSearchQuery(searchInput.value);
        if (!query) {
            searchResults.hidden = true;
            searchResults.innerHTML = '';
            searchResults.removeAttribute('data-pending');
            if (sidebarNav) sidebarNav.hidden = false;
            return;
        }
        var version = currentVersion();
        if (!version) return;
        var langId = state.lang || defaultLangOf(version);
        if (!langId) return;
        if (sidebarNav) sidebarNav.hidden = true;
        searchResults.hidden = false;
        var tokens = query.toLowerCase().split(/\s+/).filter(function (t) { return t.length > 0; });
        if (!tokens.length) return;
        var key = version.id + '|' + langId;
        if (!searchIndexCache[key]) {
            var reqKey = key + '|' + query;
            searchResults.setAttribute('data-pending', reqKey);
            searchResults.innerHTML = '<div class="search-status">' + esc(T('docs.search.loading')) + '</div>';
            loadSearchIndex(version, langId).then(function () {
                var curKey = (state.version || '') + '|' + (state.lang || '');
                if (curKey === key) renderSearchResults();
            }, function () {
                if (searchResults.getAttribute('data-pending') === reqKey) {
                    searchResults.innerHTML = '<div class="search-empty">' + esc(T('docs.search.empty')) + '</div>';
                }
            });
            return;
        }
        searchResults.removeAttribute('data-pending');
        var found = searchDocs(searchIndexCache[key], query);
        if (!found.length) {
            searchResults.innerHTML = '<div class="search-empty">' + esc(T('docs.search.empty')) + '</div>';
            return;
        }
        var html = '<div class="search-status">' + esc(T('docs.search.count').replace('{n}', String(found.length))) + '</div>';
        found.forEach(function (item) {
            var active = item.path === state.path ? ' active' : '';
            html += '<a class="search-result' + active + '" href="#/' + escAttr(version.id) + '/' + escAttr(langId) + '/' + escAttr(item.path) + '">' +
                '<span class="search-result-title">' + highlightTokens(item.title, tokens) + '</span>' +
                '<span class="search-result-group">' + highlightTokens(item.group, tokens) + ' · ' + highlightTokens(item.path, tokens) + '</span>' +
                '<span class="search-result-snippet">' + highlightTokens(snippetAround(item, tokens), tokens) + '</span>' +
                '</a>';
        });
        searchResults.innerHTML = html;
    }

    /* ------------------------------------------------------------------ */
    /* Documentation package download (GitHub Releases)                    */
    /* ------------------------------------------------------------------ */

    function releaseMatchesVersion(value, version) {
        var s = String(value || '').trim().toLowerCase();
        s = s.replace(/^v(?=\d)/, '');
        s = s.replace(/[\s._-]*(?:docs?|documentation)$/, '');
        return s === String(version || '').trim().toLowerCase();
    }

    function pickDocsAsset(release, version) {
        var assets = (release && release.assets) || [];
        var zips = assets.filter(function (a) {
            return a && /\.zip$/i.test(String(a.name || '')) && a.browser_download_url;
        });
        if (!zips.length) return null;
        var docsZips = zips.filter(function (a) { return /docs?/i.test(String(a.name || '')); });
        var pool = docsZips.length ? docsZips : zips;
        var v = String(version || '').toLowerCase();
        var exactName = 'jbge-docs-' + v + '.zip';
        for (var i = 0; i < pool.length; i += 1) {
            if (String(pool[i].name || '').toLowerCase() === exactName) return pool[i];
        }
        for (var k = 0; k < pool.length; k += 1) {
            var nm = String(pool[k].name || '').toLowerCase();
            if (nm.indexOf(v) >= 0 && nm.indexOf('docs') >= 0) return pool[k];
        }
        return pool[0];
    }

    function findDocsPackage(releases, version) {
        var best = null;
        (releases || []).forEach(function (rel) {
            if (!rel || rel.draft) return;
            var tag = String(rel.tag_name || '');
            var name = String(rel.name || '');
            var tagHit = releaseMatchesVersion(tag, version);
            var nameHit = releaseMatchesVersion(name, version);
            if (!tagHit && !nameHit) return;
            var asset = pickDocsAsset(rel, version);
            if (!asset) return;
            if (!/docs?/i.test(tag) && !/docs?/i.test(name) && !/docs?/i.test(String(asset.name || ''))) return;
            var score = 0;
            if (tagHit) score += 2;
            if (nameHit) score += 2;
            if (/docs?/i.test(tag)) score += 2;
            if (/docs?/i.test(name)) score += 2;
            if (/docs?/i.test(String(asset.name || ''))) score += 4;
            if (String(asset.name || '').toLowerCase().indexOf(String(version).toLowerCase()) >= 0) score += 2;
            if (!best || score > best.score) best = { release: rel, asset: asset, score: score };
        });
        return best;
    }

    function setDownloadStatus(kind, text) {
        if (!downloadStatus) return;
        downloadStatus.className = 'doc-download-status' + (kind ? ' ' + kind : '');
        downloadStatus.textContent = text || '';
    }

    function startDocsDownload() {
        if (downloadBusy || !downloadBtn) return;
        var version = currentVersion();
        if (!version) return;
        downloadBusy = true;
        downloadBtn.disabled = true;
        downloadBtn.setAttribute('aria-busy', 'true');
        setDownloadStatus('', T('docs.download.loading'));
        var request = releasesCache ? Promise.resolve(releasesCache) : fetch('https://api.github.com/repos/juicefries/jbge/releases?per_page=100', {
            headers: { 'Accept': 'application/vnd.github+json' },
            cache: 'no-cache'
        }).then(function (res) {
            if (!res.ok) throw new Error('HTTP ' + res.status);
            return res.json();
        }).then(function (list) {
            if (!Array.isArray(list)) throw new Error('bad response');
            releasesCache = list;
            return list;
        });
        request.then(function (list) {
            var hit = findDocsPackage(list, version.id);
            if (!hit) {
                setDownloadStatus('error', T('docs.download.notFound').replace('{version}', version.id));
                return;
            }
            var asset = hit.asset;
            var a = document.createElement('a');
            a.href = asset.browser_download_url;
            a.download = asset.name || '';
            a.rel = 'noopener';
            a.style.display = 'none';
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            setDownloadStatus('ok', T('docs.download.started').replace('{name}', asset.name || ''));
        }).catch(function (err) {
            if (!downloadStatus) return;
            downloadStatus.className = 'doc-download-status error';
            downloadStatus.textContent = T('docs.download.error') + ((err && err.message) ? err.message : '');
            var link = document.createElement('a');
            link.href = 'https://github.com/juicefries/jbge/releases';
            link.target = '_blank';
            link.rel = 'noopener';
            link.textContent = T('docs.download.manual');
            downloadStatus.appendChild(link);
        }).then(function () {
            downloadBusy = false;
            downloadBtn.disabled = false;
            downloadBtn.removeAttribute('aria-busy');
        });
    }

    function parseHash() {
        var raw = location.hash.replace(/^#\/?/, '');
        if (!raw) return null;
        raw = decodeURIComponent(raw);
        var parts = raw.split('/');
        if (parts.length < 3) return null;
        return { version: parts[0], lang: parts[1], path: parts.slice(2).join('/') };
    }

    function setHash(versionId, langId, path) {
        var next = '#/' + versionId + '/' + langId + '/' + path;
        if (location.hash !== next) location.hash = next;
    }

    function renderVersions() {
        if (!versionBox) return;
        var list = versions();
        if (!list.length) { versionBox.innerHTML = ''; return; }
        var current = currentVersion();
        var versionLabel = T('docs.version');
        if (versionLabel === 'docs.version') {
            versionLabel = (window.JBGE_I18N && window.JBGE_I18N.lang === 'en') ? 'Version' : '版本';
        }
        var html = '<label for="version-select">' + esc(versionLabel) + '</label>';
        html += '<select id="version-select">';
        list.forEach(function (v) {
            var disabled = v.available ? '' : ' disabled';
            var note = v.available ? '' : ' · ' + (T('docs.versionNone') || v.note || '');
            html += '<option value="' + escAttr(v.id) + '"' +
                (current && v.id === current.id ? ' selected' : '') + disabled + '>' +
                esc(v.label + note) + '</option>';
        });
        html += '</select>';
        versionBox.innerHTML = html;
        var select = versionBox.querySelector('select');
        if (select) {
            select.addEventListener('change', function () {
                switchVersion(select.value);
            });
        }
    }

    function renderLangs(version) {
        if (!langBox || !version) return;
        var active = state.lang || docLangOf(siteLang());
        langBox.innerHTML = (version.langs || []).map(function (l) {
            return '<button type="button" data-lang="' + escAttr(l.id) + '"' +
                (l.id === active ? ' class="active"' : '') + '>' + esc(l.label) + '</button>';
        }).join('');
        langBox.querySelectorAll('button').forEach(function (b) {
            b.addEventListener('click', function () {
                var target = b.getAttribute('data-lang');
                if (window.JBGE_I18N) window.JBGE_I18N.set(siteLangOf(target));
                if (target !== state.lang) switchDocLang(target);
            });
        });
    }

    function renderTree(version, langId) {
        if (!sidebarNav) return;
        var lang = findLang(version, langId);
        if (!lang) { sidebarNav.innerHTML = ''; return; }
        var activeGroup = -1;
        lang.groups.forEach(function (g, gi) {
            g.items.forEach(function (it) {
                if (it.path === state.path) activeGroup = gi;
            });
        });
        var key = version.id + '|' + langId;
        var bucket = treeState[key];
        if (!bucket) {
            bucket = { open: {}, activeGroup: activeGroup };
            if (activeGroup >= 0) bucket.open[activeGroup] = true;
            treeState[key] = bucket;
        }
        if (activeGroup >= 0 && activeGroup !== bucket.activeGroup) {
            bucket.open[activeGroup] = true;
            bucket.activeGroup = activeGroup;
        }
        var html = '';
        lang.groups.forEach(function (g, gi) {
            var open = !!bucket.open[gi];
            html += '<div class="tree-group' + (open ? ' open' : '') + '" data-group="' + gi + '">';
            html += '<button type="button" class="tree-group-title" data-group="' + gi + '" aria-expanded="' + (open ? 'true' : 'false') + '" aria-controls="tree-items-' + gi + '">' +
                '<span class="tree-caret" aria-hidden="true"></span>' +
                '<span class="tree-group-name">' + esc(g.title) + '</span>' +
                '<span class="tree-count">' + g.items.length + '</span>' +
                '</button>';
            html += '<div class="tree-items" id="tree-items-' + gi + '" aria-hidden="' + (open ? 'false' : 'true') + '">' +
                '<div class="tree-items-inner">';
            g.items.forEach(function (it) {
                var active = (it.path === state.path) ? ' active' : '';
                html += '<a class="tree-item' + active + '" href="#/' + escAttr(version.id) + '/' +
                    escAttr(langId) + '/' + escAttr(it.path) + '">' + esc(it.title) + '</a>';
            });
            html += '</div></div></div>';
        });
        sidebarNav.innerHTML = html;
    }

    function switchVersion(versionId) {
        var version = findVersion(versionId);
        if (!version || !version.available) return;
        var lang = defaultLangOf(version);
        if (!lang) return;
        var fd = firstDoc(version, lang);
        if (!fd) return;
        setHash(version.id, lang, fd.item.path);
    }

    function switchDocLang(langId) {
        var version = currentVersion();
        if (!version || !findLang(version, langId)) return;
        var same = findDoc(version, langId, state.path);
        if (same) {
            setHash(version.id, langId, state.path);
        } else {
            var fd = firstDoc(version, langId);
            if (fd) setHash(version.id, langId, fd.item.path);
        }
    }

    function resolveLink(href) {
        href = href.split('#')[0];
        if (!href) return null;
        if (/^https?:\/\//i.test(href) || href.indexOf('//') === 0) return null;
        if (href.indexOf('/docs/') === 0) {
            href = href.slice('/docs/'.length);
        } else if (href.indexOf('docs/') === 0) {
            href = href.slice('docs/'.length);
        } else if (!/\.md$/.test(href) || href.indexOf('://') >= 0) {
            return null;
        }
        var parts = href.split('/');
        if (parts.length > 1 && (parts[0] === 'zh_CN' || parts[0] === 'en_US')) {
            return { lang: parts[0], path: parts.slice(1).join('/') };
        }
        var base = state.path.split('/').slice(0, -1).join('/');
        var joined = (base ? base + '/' : '') + href.replace(/^\.\//, '');
        var stack = [];
        joined.split('/').forEach(function (seg) {
            if (seg === '..') stack.pop();
            else if (seg !== '.') stack.push(seg);
        });
        return { lang: state.lang, path: stack.join('/') };
    }

    function renderToc() {
        if (!tocBox || !article) return;
        var hs = article.querySelectorAll('h2, h3');
        if (!hs.length) { tocBox.innerHTML = ''; return; }
        var html = '<div class="toc-title">' + esc(T('docs.toc')) + '</div>';
        hs.forEach(function (h, idx) {
            h.id = 'sec-' + idx;
            html += '<a href="javascript:void(0)" data-sec="sec-' + idx + '"' +
                (h.tagName === 'H3' ? ' class="lv3"' : '') + '>' + esc(h.textContent) + '</a>';
        });
        tocBox.innerHTML = html;
        tocBox.querySelectorAll('a[data-sec]').forEach(function (a) {
            a.addEventListener('click', function (ev) {
                ev.preventDefault();
                var target = document.getElementById(a.getAttribute('data-sec'));
                if (target) target.scrollIntoView({ behavior: 'smooth', block: 'start' });
            });
        });
    }

    function renderPager(version, langId, path) {
        if (!pagerBox) return;
        var all = flatDocs(version, langId);
        var idx = -1;
        for (var k = 0; k < all.length; k += 1) {
            if (all[k].item.path === path) { idx = k; break; }
        }
        if (idx < 0) { pagerBox.innerHTML = ''; return; }
        var prev = idx > 0 ? all[idx - 1].item : null;
        var next = idx < all.length - 1 ? all[idx + 1].item : null;
        var html = '';
        if (prev) {
            html += '<a href="#/' + escAttr(version.id) + '/' + escAttr(langId) + '/' +
                escAttr(prev.path) + '"><small>' + esc(T('docs.prev')) + '</small>' + esc(prev.title) + '</a>';
        }
        if (next) {
            html += '<a class="next" href="#/' + escAttr(version.id) + '/' + escAttr(langId) + '/' +
                escAttr(next.path) + '"><small>' + esc(T('docs.next')) + '</small>' + esc(next.title) + '</a>';
        }
        pagerBox.innerHTML = html;
    }

    function showError(msg) {
        if (article) article.innerHTML = '<div class="doc-error">' + esc(msg) + '</div>';
    }

    function showDoc(version, langId, path) {
        var requestId = ++docRequestId;
        state.version = version.id;
        state.lang = langId;
        state.path = path;

        renderVersions();
        renderLangs(version);
        renderTree(version, langId);
        renderSearchResults();

        if (metaBox) {
            metaBox.innerHTML =
                '<span class="doc-meta-version">v' + esc(version.id) + ' · ' + esc(langId) + '</span>' +
                '<span class="doc-meta-path">' + esc(path) + '</span>' +
                '<span class="doc-source" title="' + escAttr(T('docs.source')) + '">' +
                esc(sourceLabel(version)) + '</span>';
        }

        window.scrollTo({ top: 0, behavior: 'auto' });
        if (article) {
            article.innerHTML = '<div class="doc-loading">' + esc(T('docs.loading')) + '</div>';
        }

        loadDocCached(version, langId, path)
            .then(function (text) {
                if (requestId !== docRequestId) return;
                var found = findDoc(version, langId, path);
                if (article) {
                    article.innerHTML = '<div class="md">' + renderMarkdown(text) + '</div>';
                }
                if (found) {
                    document.title = found.item.title + T('docs.titleSuffix');
                }
                renderToc();
                renderPager(version, langId, path);
                if (sidebar && sidebar.classList.contains('open')) sidebar.classList.remove('open');
                var parsed = parseHash();
                if (!parsed || parsed.version !== version.id || parsed.lang !== langId || parsed.path !== path) {
                    history.replaceState(null, '', '#/' + version.id + '/' + langId + '/' + path);
                }
            })
            .catch(function (err) {
                if (requestId !== docRequestId) return;
                showError(T('docs.error') + docUrl(version, langId, path) + ' (' + err.message + ')');
                if (tocBox) tocBox.innerHTML = '';
                if (pagerBox) pagerBox.innerHTML = '';
            });
    }

    function route() {
        var list = versions();
        if (!list.length) return;
        var parsed = parseHash();
        var version = parsed ? findVersion(parsed.version) : null;
        if (!version || !version.available) {
            version = currentVersion();
        }
        if (!version || !version.available) return;
        var lang = parsed ? parsed.lang : null;
        if (!findLang(version, lang)) {
            lang = defaultLangOf(version);
        }
        if (!lang) return;
        var path = parsed ? parsed.path : null;
        /*
         * 0.0.1 is the only legacy version kept in this branch (docs/.../0.0.1).
         * Earlier links omitted the version directory, so redirect those paths
         * to the archived copy instead of falling back to the first page.
         */
        if (path && version.id === '0.0.1' && path.indexOf('api/mod/') === 0 && path.indexOf('api/mod/0.0.1/') !== 0) {
            var legacyPath = 'api/mod/0.0.1/' + path.slice('api/mod/'.length);
            if (findDoc(version, lang, legacyPath)) path = legacyPath;
        }
        var found = path ? findDoc(version, lang, path) : null;
        if (!found) {
            var fd = firstDoc(version, lang);
            if (!fd) return;
            path = fd.item.path;
        }
        showDoc(version, lang, path);
    }

    function bind() {
        window.addEventListener('hashchange', function () {
            var parsed = parseHash();
            if (!parsed) return;
            if (parsed.version === state.version && parsed.lang === state.lang && parsed.path === state.path) return;
            route();
        });

        document.addEventListener('jbge:lang', function () {
            if (!state.index) return;
            var version = currentVersion();
            if (!version) return;
            renderVersions();
            renderLangs(version);
            var target = docLangOf(siteLang());
            if (target !== state.lang && findLang(version, target)) {
                switchDocLang(target);
            }
        });

        if (article) {
            article.addEventListener('click', function (ev) {
                var a = ev.target.closest('a');
                if (!a) return;
                var href = a.getAttribute('href');
                if (!href) return;
                if (href.charAt(0) === '#') return;
                var target = resolveLink(href);
                if (target) {
                    ev.preventDefault();
                    setHash(currentVersion().id, target.lang, target.path);
                }
            });
        }

        if (searchInput) {
            searchInput.addEventListener('input', function () { renderSearchResults(); });
            searchInput.addEventListener('change', function () {
                var cleaned = sanitizeSearchQuery(searchInput.value);
                if (searchInput.value !== cleaned) {
                    searchInput.value = cleaned;
                    renderSearchResults();
                }
            });
            searchInput.addEventListener('keydown', function (ev) {
                if (ev.key === 'Escape') {
                    searchInput.value = '';
                    renderSearchResults();
                } else if (ev.key === 'Enter' && searchResults) {
                    var first = searchResults.querySelector('a.search-result');
                    if (first) { ev.preventDefault(); first.click(); }
                }
            });
        }
        if (searchClear && searchInput) {
            searchClear.addEventListener('click', function () {
                searchInput.value = '';
                renderSearchResults();
                searchInput.focus();
            });
        }
        if (sidebarNav) {
            sidebarNav.addEventListener('click', function (ev) {
                var btn = ev.target.closest ? ev.target.closest('.tree-group-title') : null;
                if (!btn) return;
                var idx = parseInt(btn.getAttribute('data-group'), 10);
                if (isNaN(idx)) return;
                var version = currentVersion();
                var langId = state.lang;
                if (!version || !langId) return;
                var bucket = treeState[version.id + '|' + langId];
                if (!bucket) return;
                bucket.open[idx] = !bucket.open[idx];
                var group = btn.closest ? btn.closest('.tree-group') : null;
                if (group) {
                    group.classList.toggle('open', bucket.open[idx]);
                    btn.setAttribute('aria-expanded', bucket.open[idx] ? 'true' : 'false');
                    var items = group.querySelector('.tree-items');
                    if (items) items.setAttribute('aria-hidden', bucket.open[idx] ? 'false' : 'true');
                } else {
                    renderTree(version, langId);
                }
            });
        }
        if (downloadBtn) {
            downloadBtn.addEventListener('click', function () { startDocsDownload(); });
        }

        var menuBtn = document.getElementById('menu-btn');
        if (menuBtn && sidebar) {
            menuBtn.addEventListener('click', function () {
                sidebar.classList.toggle('open');
            });
        }
    }

    function boot() {
        loadDocsIndex().then(function (index) {
            state.index = index;
            bind();
            route();
        }).catch(function (err) {
            showError(T('docs.error') + 'docs/index.json / ' + LEGACY_INDEX_URL + ' (' + err.message + ')');
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', boot);
    } else {
        boot();
    }
})();
