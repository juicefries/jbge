/* JBGE website — documentation reader.
 * A small, dependency-free Markdown renderer plus the docs page controller.
 * Works with plain GitHub Pages: no build step, no CDN. */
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
    var metaBox = document.getElementById('doc-meta');

    var state = { langs: null, lang: null, path: null };

    function findLang(id) {
        return state.langs ? state.langs.filter(function (l) { return l.id === id; })[0] || null : null;
    }

    function findDoc(langId, path) {
        var lang = findLang(langId);
        if (!lang) return null;
        for (var g = 0; g < lang.groups.length; g += 1) {
            var items = lang.groups[g].items;
            for (var k = 0; k < items.length; k += 1) {
                if (items[k].path === path) return { group: lang.groups[g], item: items[k], index: k };
            }
        }
        return null;
    }

    function firstDoc(langId) {
        var lang = findLang(langId);
        if (!lang || !lang.groups.length || !lang.groups[0].items.length) return null;
        return { group: lang.groups[0], item: lang.groups[0].items[0] };
    }

    function flatDocs(langId) {
        var lang = findLang(langId);
        var out = [];
        if (!lang) return out;
        lang.groups.forEach(function (g) {
            g.items.forEach(function (it) {
                out.push({ group: g, item: it });
            });
        });
        return out;
    }

    function docPathOf(langId, path) {
        return 'docs/' + langId + '/' + path;
    }

    function parseHash() {
        var raw = location.hash.replace(/^#\/?/, '');
        if (!raw) return null;
        raw = decodeURIComponent(raw);
        var m = raw.match(/^([A-Za-z0-9_-]+)\/(.+\.md)$/);
        return m ? { lang: m[1], path: m[2] } : null;
    }

    function setHash(langId, path) {
        var next = '#/' + langId + '/' + path;
        if (location.hash !== next) location.hash = next;
    }

    function renderLangs() {
        if (!langBox) return;
        var active = docLangOf(siteLang());
        langBox.innerHTML = state.langs.map(function (l) {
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

    function renderTree(langId) {
        if (!sidebarNav) return;
        var lang = findLang(langId);
        if (!lang) { sidebarNav.innerHTML = ''; return; }
        var html = '';
        lang.groups.forEach(function (g) {
            html += '<div class="tree-group"><div class="tree-group-title">' + esc(g.title) + '</div>';
            g.items.forEach(function (it) {
                var active = (it.path === state.path) ? ' active' : '';
                html += '<a class="tree-item' + active + '" href="#/' + escAttr(langId) + '/' + escAttr(it.path) + '">' +
                    esc(it.title) + '</a>';
            });
            html += '</div>';
        });
        sidebarNav.innerHTML = html;
    }

    function switchDocLang(langId) {
        if (!state.langs) return;
        var same = findDoc(langId, state.path);
        if (same) {
            setHash(langId, state.path);
        } else {
            var fd = firstDoc(langId);
            if (fd) setHash(langId, fd.item.path);
        }
    }

    function docTarget(rest) {
        var segs = rest.split('/');
        if (segs.length > 1 && findLang(segs[0])) {
            return { lang: segs[0], path: segs.slice(1).join('/') };
        }
        return { lang: state.lang, path: rest };
    }

    function resolveLink(href) {
        href = href.split('#')[0];
        if (!href) return null;
        if (/^https?:\/\//i.test(href) || href.indexOf('//') === 0) return null;
        if (href.indexOf('/docs/') === 0) {
            return docTarget(href.slice('/docs/'.length));
        }
        if (href.indexOf('docs/') === 0) {
            return docTarget(href.slice('docs/'.length));
        }
        if (/\.md$/.test(href) && href.indexOf('://') < 0) {
            var base = state.path.split('/').slice(0, -1).join('/');
            var joined = (base ? base + '/' : '') + href.replace(/^\.\//, '');
            var parts = [];
            joined.split('/').forEach(function (seg) {
                if (seg === '..') parts.pop();
                else if (seg !== '.') parts.push(seg);
            });
            return { lang: state.lang, path: parts.join('/') };
        }
        return null;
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

    function renderPager(langId, path) {
        if (!pagerBox) return;
        var all = flatDocs(langId);
        var idx = -1;
        for (var k = 0; k < all.length; k += 1) {
            if (all[k].item.path === path) { idx = k; break; }
        }
        if (idx < 0) { pagerBox.innerHTML = ''; return; }
        var prev = idx > 0 ? all[idx - 1].item : null;
        var next = idx < all.length - 1 ? all[idx + 1].item : null;
        var html = '';
        if (prev) {
            html += '<a href="#/' + escAttr(langId) + '/' + escAttr(prev.path) + '"><small>' + esc(T('docs.prev')) + '</small>' + esc(prev.title) + '</a>';
        }
        if (next) {
            html += '<a class="next" href="#/' + escAttr(langId) + '/' + escAttr(next.path) + '"><small>' + esc(T('docs.next')) + '</small>' + esc(next.title) + '</a>';
        }
        pagerBox.innerHTML = html;
    }

    function showError(msg) {
        if (article) article.innerHTML = '<div class="doc-error">' + esc(msg) + '</div>';
    }

    function showDoc(langId, path, options) {
        options = options || {};
        state.lang = langId;
        state.path = path;

        renderLangs();
        renderTree(langId);

        var url = docPathOf(langId, path);
        var metaUrl = url;

        if (metaBox) {
            metaBox.innerHTML = '<span>' + esc(T('docs.meta')) + '</span><span>docs/' + esc(langId) + '/' + esc(path) + '</span>';
        }

        if (!options.keepScroll) window.scrollTo({ top: 0, behavior: 'auto' });

        if (article) {
            article.innerHTML = '<div class="doc-loading">' + esc(T('docs.loading')) + '</div>';
        }

        fetch(url, { cache: 'no-cache' })
            .then(function (res) {
                if (!res.ok) throw new Error('HTTP ' + res.status);
                return res.text();
            })
            .then(function (text) {
                var found = findDoc(langId, path);
                if (article) {
                    article.innerHTML = '<div class="md">' + renderMarkdown(text) + '</div>';
                }
                if (found) {
                    document.title = found.item.title + T('docs.titleSuffix');
                }
                renderToc();
                renderPager(langId, path);
                if (sidebar && sidebar.classList.contains('open')) sidebar.classList.remove('open');
                var parsed = parseHash();
                if (!parsed || parsed.lang !== langId || parsed.path !== path) {
                    history.replaceState(null, '', '#/' + langId + '/' + path);
                }
            })
            .catch(function (err) {
                showError(T('docs.error') + metaUrl + ' (' + err.message + ')');
                if (tocBox) tocBox.innerHTML = '';
                if (pagerBox) pagerBox.innerHTML = '';
            });
    }

    function route() {
        if (!state.langs || !state.langs.length) return;
        var parsed = parseHash();
        var lang = parsed ? findLang(parsed.lang) : null;
        var path = parsed ? parsed.path : null;

        if (!lang) {
            lang = findLang(docLangOf(siteLang())) || state.langs[0];
            var fd = firstDoc(lang.id);
            if (!fd) return;
            path = fd.item.path;
        }

        var found = findDoc(lang.id, path);
        if (!found) {
            var fd2 = firstDoc(lang.id);
            if (!fd2) return;
            path = fd2.item.path;
        }

        showDoc(lang.id, path, { fromRoute: true });
    }

    function bind() {
        window.addEventListener('hashchange', function () {
            var parsed = parseHash();
            if (!parsed) return;
            if (parsed.lang === state.lang && parsed.path === state.path) return;
            route();
        });

        document.addEventListener('jbge:lang', function () {
            if (!state.langs) return;
            renderLangs();
            var target = docLangOf(siteLang());
            if (target !== state.lang) switchDocLang(target);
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
                    setHash(target.lang, target.path);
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
                state.langs = index.langs || [];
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
