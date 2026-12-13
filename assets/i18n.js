/* JBGE website — tiny i18n layer.
 * Picks a language from localStorage, else the browser locale (zh* -> zh,
 * everything else -> en), swaps data-i18n / data-i18n-html nodes, and emits
 * the "jbge:lang" event so page scripts can follow the switch. */
(function () {
    'use strict';

    var LANG_KEY = 'jbge-lang';

    var DICT = {
        zh: {
            'title.home': 'JBGE · Java Block Game Engine',
            'title.docs': '文档 · JBGE',
            'title.licenses': '依赖和许可证 · JBGE',
            'nav.home': '首页',
            'nav.docs': '文档',
            'nav.licenses': '许可证',
            'nav.github': 'GitHub',
            'nav.mini': '小游戏',
            'hero.kicker': '<b>0.0.2</b> · 早期版本',
            'hero.tagline': '半个游戏，半个引擎。',
            'hero.lead': 'JBGE 是个 Java 方块游戏引擎，现在还在很早期阶段。模组是它的核心，core / server / client / dci 四层拆开写，LWJGL 打底。目标很简单——先做出一个能玩的 demo。',
            'hero.docs': '读文档',
            'hero.github': '看源码',
            'hero.mini': '小游戏',
            'feat.title': '现在有什么',
            'feat.desc': '游戏是游戏，引擎是引擎。内容用模组描述，引擎只管加载、排序、跑起来。',
            'feat.mods.title': '模组优先',
            'feat.mods.body': '引擎自己也是模组。跑起来先扫一遍、排个序、缺依赖就报错，就这么一条链路。',
            'feat.layers.title': '四层拆开',
            'feat.layers.body': '<code>core</code> / <code>server</code> / <code>client</code> / <code>dci</code> 各自独立，想用哪层拿哪层。',
            'feat.gl.title': 'LWJGL 打底',
            'feat.gl.body': 'OpenGL 3.3，Windows、Linux、macOS 都能跑。',
            'feat.mit.title': 'MIT',
            'feat.mit.body': '代码、文档、许可证都摆在明面上，随便用。',
            'modules.title': '四个模块',
            'modules.desc': '边界清楚，挑着用。',
            'mod.core': '核心 API 和模组 API：ModLoader、ModInitializer、资源管理。',
            'mod.server': '服务端逻辑，世界和游戏规则跑在这儿。',
            'mod.client': '客户端标准逻辑，和具体窗口实现解耦。',
            'mod.dci': '桌面客户端实现：LWJGL 窗口、运行时引导、模组加载入口。',
            'cta.title': '想写个模组试试？',
            'cta.body': '入口类、<code>mod.json</code>、依赖声明，文档里都有例子。',
            'cta.btn': '翻文档',
            'home.tail': '想写个模组？<a href="docs.html">翻文档</a> 就行。',
            'footer.mit': 'MIT License',
            'footer.notice': '第三方声明',
            'footer.docs': '文档',
            'footer.licenses': '许可证',
            'footer.ai': '本站界面文字由 AI 生成',
            'docs.loading': '加载中…',
            'docs.error': '加载失败：',
            'docs.toc': '这页的目录',
            'docs.prev': '上一个',
            'docs.next': '下一个',
            'docs.titleSuffix': ' · JBGE 文档',
            'docs.meta': 'JBGE 文档',
            'docs.menu': '打开文档目录',
            'docs.version': '版本',
            'docs.versionNone': '未发布',
            'docs.source': '文档读取自 GitHub main 分支',
            'lic.title': '依赖和许可证',
            'lic.intro': 'JBGE 用到了很多开源项目。这里列出随产品分发的组件，点开可查看许可证全文；字体单独列出。项目本身使用 MIT 许可证。',
            'lic.deps.title': '用到的库',
            'lic.deps.desc': '构建、运行、测试时用到的库。',
            'lic.fonts.title': '字体',
            'lic.fonts.desc': '界面和渲染里用的字体，都是 SIL OFL 1.1。',
            'lic.read': '看全文',
            'lic.hide': '收起',
            'lic.loading': '加载中…',
            'lic.retry': '重试',
            'lic.fail': '加载失败：',
            'lic.note.title': '项目自己的许可证',
            'lic.note.body': 'JBGE 以 MIT License 发布，全文看 <a href="LICENSE">LICENSE</a>；第三方声明看 <a href="NOTICE">NOTICE</a>。'
        },
        en: {
            'title.home': 'JBGE · Java Block Game Engine',
            'title.docs': 'Docs · JBGE',
            'title.licenses': 'Dependencies & licenses · JBGE',
            'nav.home': 'Home',
            'nav.docs': 'Docs',
            'nav.licenses': 'Licenses',
            'nav.github': 'GitHub',
            'nav.mini': 'Mini game',
            'hero.kicker': '<b>0.0.2</b> · still cooking',
            'hero.tagline': 'Half game, half engine.',
            'hero.lead': 'JBGE is a Java voxel game engine, still very early. Mods are the heart of it: core / server / client / dci split into four layers on top of LWJGL. The goal is simple — get a playable demo first.',
            'hero.docs': 'Read the docs',
            'hero.github': 'Source',
            'hero.mini': 'Mini game',
            'feat.title': 'What is there now',
            'feat.desc': 'Game is game, engine is engine. Content lives in mods; the engine loads, sorts and runs it.',
            'feat.mods.title': 'Mods first',
            'feat.mods.body': 'The engine itself is a mod too. Scan, sort, complain about missing deps — one pipeline.',
            'feat.layers.title': 'Four layers',
            'feat.layers.body': '<code>core</code> / <code>server</code> / <code>client</code> / <code>dci</code> stand on their own. Take what you need.',
            'feat.gl.title': 'On LWJGL',
            'feat.gl.body': 'OpenGL 3.3, runs on Windows, Linux and macOS.',
            'feat.mit.title': 'MIT',
            'feat.mit.body': 'Code, docs and licenses are all out in the open. Help yourself.',
            'modules.title': 'Four modules',
            'modules.desc': 'Clean boundaries. Pick what you need.',
            'mod.core': 'Core API and mod API: ModLoader, ModInitializer, asset management.',
            'mod.server': 'Server-side logic — worlds and game rules live here.',
            'mod.client': 'Client-side logic, decoupled from any concrete window.',
            'mod.dci': 'Desktop implementation: LWJGL window, runtime bootstrap, mod loading entry.',
            'cta.title': 'Wanna try a mod?',
            'cta.body': 'Entry class, <code>mod.json</code>, dependency declarations — examples are in the docs.',
            'cta.btn': 'Read the docs',
            'footer.mit': 'MIT License',
            'footer.notice': 'Third-party notices',
            'footer.docs': 'Docs',
            'footer.licenses': 'Licenses',
            'footer.ai': 'UI text on this site is AI-generated',
            'docs.loading': 'Loading…',
            'docs.error': "Couldn't load: ",
            'docs.toc': 'On this page',
            'docs.prev': 'Prev',
            'docs.next': 'Next',
            'docs.titleSuffix': ' · JBGE Docs',
            'docs.meta': 'JBGE Docs',
            'docs.menu': 'Open docs menu',
            'docs.version': 'Version',
            'docs.versionNone': 'not released',
            'docs.source': 'Docs are read from the GitHub main branch',
            'lic.title': 'Dependencies & licenses',
            'lic.intro': "JBGE stands on a pile of open source. Here's what ships with it — click to read the full text; fonts are listed separately. The project itself is MIT.",
            'lic.deps.title': 'Libraries',
            'lic.deps.desc': 'Libraries used for building, running and testing.',
            'lic.fonts.title': 'Fonts',
            'lic.fonts.desc': 'Fonts used by the UI and renderer, all under SIL OFL 1.1.',
            'lic.read': 'Read it',
            'lic.hide': 'Hide',
            'lic.loading': 'Loading…',
            'lic.retry': 'Retry',
            'lic.fail': "Couldn't load: ",
            'lic.note.title': 'Project license',
            'lic.note.body': 'JBGE is released under the MIT License — read <a href="LICENSE">LICENSE</a> here, third-party notices in <a href="NOTICE">NOTICE</a>.'
        }
    };

    var lang = 'zh';

    function detect() {
        var saved = null;
        try { saved = localStorage.getItem(LANG_KEY); } catch (e) { /* ignore */ }
        if (saved === 'zh' || saved === 'en') return saved;
        var nav = String(navigator.language || navigator.userLanguage || 'zh').toLowerCase();
        return nav.indexOf('zh') === 0 ? 'zh' : 'en';
    }

    function t(key) {
        return (DICT[lang] && DICT[lang][key]) || DICT.zh[key] || key;
    }

    function apply() {
        document.documentElement.lang = lang === 'zh' ? 'zh-CN' : 'en';
        if (document.title !== undefined) {
            document.title = t('title.' + (document.documentElement.getAttribute('data-page') || 'home'));
        }
        document.querySelectorAll('[data-i18n]').forEach(function (el) {
            el.textContent = t(el.getAttribute('data-i18n'));
        });
        document.querySelectorAll('[data-i18n-html]').forEach(function (el) {
            el.innerHTML = t(el.getAttribute('data-i18n-html'));
        });
        document.querySelectorAll('[data-set-lang]').forEach(function (btn) {
            btn.classList.toggle('active', btn.getAttribute('data-set-lang') === lang);
        });
    }

    function set(next) {
        if (next !== 'zh' && next !== 'en') return;
        if (next === lang) return;
        lang = next;
        try { localStorage.setItem(LANG_KEY, lang); } catch (e) { /* ignore */ }
        apply();
        document.dispatchEvent(new CustomEvent('jbge:lang', { detail: lang }));
    }

    lang = detect();

    function init() {
        apply();
        document.addEventListener('click', function (ev) {
            var btn = ev.target.closest('[data-set-lang]');
            if (!btn) return;
            set(btn.getAttribute('data-set-lang'));
        });
    }

    window.JBGE_I18N = {
        get lang() { return lang; },
        t: t,
        set: set,
        apply: apply
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
