/* JBGE website — documentation reader.
 * A small, dependency-free Markdown renderer plus the docs page controller.
 * Documentation lives in the main repository (juicefries/jbge) and is read
 * straight from a CDN, so the gh-pages branch never carries a docs copy.
 * The version picker is driven by assets/docs-index.json. */
(function () {
    'use strict';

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
            .replace(/>/g, '&gt;');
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
        var active = docLangOf(siteLang());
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
        var html = '';
        lang.groups.forEach(function (g) {
            html += '<div class="tree-group"><div class="tree-group-title">' + esc(g.title) + '</div>';
            g.items.forEach(function (it) {
                var active = (it.path === state.path) ? ' active' : '';
                html += '<a class="tree-item' + active + '" href="#/' + escAttr(version.id) + '/' +
                    escAttr(langId) + '/' + escAttr(it.path) + '">' + esc(it.title) + '</a>';
            });
            html += '</div>';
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
        state.version = version.id;
        state.lang = langId;
        state.path = path;

        renderVersions();
        renderLangs(version);
        renderTree(version, langId);

        if (metaBox) {
            metaBox.innerHTML =
                '<span>v' + esc(version.id) + ' · ' + esc(langId) + '</span>' +
                '<span>' + esc(path) + '</span>' +
                '<span class="doc-source" title="' + escAttr(T('docs.source')) + '">' +
                (version.source && !/^https?:/i.test(version.source) ? 'local' : 'GitHub main') + '</span>';
        }

        window.scrollTo({ top: 0, behavior: 'auto' });
        if (article) {
            article.innerHTML = '<div class="doc-loading">' + esc(T('docs.loading')) + '</div>';
        }

        loadDoc(version, langId, path)
            .then(function (text) {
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

        var menuBtn = document.getElementById('menu-btn');
        if (menuBtn && sidebar) {
            menuBtn.addEventListener('click', function () {
                sidebar.classList.toggle('open');
            });
        }
    }

    function boot() {
        fetch('assets/docs-index.json', { cache: 'no-cache' })
            .then(function (res) {
                if (!res.ok) throw new Error('HTTP ' + res.status);
                return res.json();
            })
            .then(function (index) {
                state.index = index;
                bind();
                route();
            })
            .catch(function (err) {
                showError(T('docs.error') + 'assets/docs-index.json (' + err.message + ')');
            });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', boot);
    } else {
        boot();
    }
})();
