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
            'hero.kicker': '<b>0.0.5</b> · 桌面端',
            'hero.tagline': '兴趣项目，更新随缘，不建议使用。',
            'hero.lead': '名字叫 Java 方块游戏引擎，但现在它基本上就是个游戏。当前主要做桌面端，模组功能也只是勉强算半个引擎。这是个人兴趣项目，更新不定；真想做东西，建议去看别的成熟项目，别把时间花在这儿。',
            'hero.docs': '读文档',
            'hero.github': '看源码',
            'feat.title': '现在是什么样',
            'feat.desc': '兴趣项目，没什么大计划，先把游戏做出来。',
            'feat.game.title': '先做游戏',
            'feat.game.body': '主要目标就是做出一个能玩的方块游戏。',
            'feat.half.title': '半个引擎',
            'feat.half.body': '模组加载和 API 顺手做了，可以写模组，但别拿它当正经引擎。',
            'feat.desktop.title': '只做桌面端',
            'feat.desktop.body': 'LWJGL 和 OpenGL 打底，目前只考虑桌面端，其他平台先不管。',
            'feat.mit.title': 'MIT',
            'feat.mit.body': '代码以 MIT License 发布，文档和许可证都直接维护在主仓库里。',
            'state.title': '现在的模块',
            'state.desc': '只列现在有的，没做的以后再说。',
            'state.core': '模组加载、注册表、方块与模型、语言和资源等基础 API。',
            'state.client': '桌面客户端：窗口、配置、事件，目前还在测试渲染。',
            'state.rest': '服务端入口已有雏形，世界场景尚未正式实现；模组系统仍在持续完善。',
            'cta.title': '想随便看看？',
            'cta.body': '文档里只有目前实际有的东西。真要正经做项目，还是去看别的成熟项目吧。',
            'cta.btn': '翻文档',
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
            'docs.source': '文档读取自主仓库 GitHub main 分支',
            'docs.sourceMain': 'GitHub main',
            'docs.sourceTag': 'GitHub {tag}',
            'docs.sourceLocal': '本地归档',
            'docs.search.label': '搜索文档',
            'docs.search.placeholder': '搜索文档…',
            'docs.search.clear': '清空搜索',
            'docs.search.loading': '正在加载搜索索引…',
            'docs.search.empty': '没有找到相关文档。',
            'docs.search.count': '找到 {n} 篇文档',
            'docs.download': '下载文档包',
            'docs.download.loading': '正在查找文档包…',
            'docs.download.notFound': '没有找到 {version} 的文档包。',
            'docs.download.started': '已开始下载 {name}',
            'docs.download.error': '下载失败：',
            'docs.download.manual': '去 GitHub Releases 手动下载',
            'lic.title': '依赖和许可证',
            'lic.intro': 'JBGE 用到了很多开源项目。下面这份列表和许可证全文都直接读取自主仓库的 NOTICE 与 licenses/，本站不再保存副本；字体单独列出。项目本身使用 MIT 许可证。',
            'lic.deps.title': '用到的库',
            'lic.deps.desc': '构建、运行、测试时用到的库。',
            'lic.fonts.title': '字体',
            'lic.fonts.desc': '界面和渲染里用的字体，都是 SIL OFL 1.1。',
            'lic.read': '看全文',
            'lic.hide': '收起',
            'lic.loading': '加载中…',
            'lic.retry': '重试',
            'lic.fail': '加载失败：',
            'lic.listLoading': '正在从主仓库读取依赖与许可证…',
            'lic.listError': '读取主仓库许可证信息失败：',
            'lic.listEmpty': '主仓库的 NOTICE 里没有可显示的条目。',
            'lic.unmapped': '在主仓库查看许可证目录',
            'lic.note.title': '项目自己的许可证',
            'lic.note.body': 'JBGE 以 MIT License 发布，全文看 <a href="https://github.com/juicefries/jbge/blob/main/LICENSE" target="_blank" rel="noopener">LICENSE</a>；第三方声明看 <a href="https://github.com/juicefries/jbge/blob/main/NOTICE" target="_blank" rel="noopener">NOTICE</a>。'
        },
        en: {
            'title.home': 'JBGE · Java Block Game Engine',
            'title.docs': 'Docs · JBGE',
            'title.licenses': 'Dependencies & licenses · JBGE',
            'nav.home': 'Home',
            'nav.docs': 'Docs',
            'nav.licenses': 'Licenses',
            'nav.github': 'GitHub',
            'hero.kicker': '<b>0.0.5</b> · desktop only',
            'hero.tagline': "A hobby project. Updates come and go. Probably don't use it.",
            'hero.lead': "The name is Java Block Game Engine, but at this point it's basically a game. It's desktop-only right now, and mod support just about makes it half an engine. This is a personal hobby project with irregular updates; if you actually want to build something, check out established projects instead of this one.",
            'hero.docs': 'Read the docs',
            'hero.github': 'Source',
            'feat.title': 'What it is right now',
            'feat.desc': 'A personal hobby project with no grand plan. Make the game first.',
            'feat.game.title': 'A game first',
            'feat.game.body': 'The main goal is a playable block game.',
            'feat.half.title': 'Half an engine',
            'feat.half.body': "Mod loading and an API come along for the ride. You can write mods, but don't mistake it for a serious engine.",
            'feat.desktop.title': 'Desktop only',
            'feat.desktop.body': 'Built on LWJGL and OpenGL. Only desktop is planned; other platforms can wait.',
            'feat.mit.title': 'MIT',
            'feat.mit.body': 'Code is released under the MIT License. Docs and licenses live in the main repository.',
            'state.title': 'Modules right now',
            'state.desc': 'Only what exists today. The rest can wait.',
            'state.core': 'Mod loading, registries, blocks and models, language and assets APIs.',
            'state.client': 'Desktop client: window, configuration, events, and test rendering for now.',
            'state.rest': 'Server entry points are taking shape, world scenes are not built yet; the mod system is still growing.',
            'cta.title': 'Just looking around?',
            'cta.body': "The docs only cover what actually exists so far. For serious work, go check out other established projects.",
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
            'docs.source': "Docs are read from the main repository's GitHub main branch",
            'docs.sourceMain': 'GitHub main',
            'docs.sourceTag': 'GitHub {tag}',
            'docs.sourceLocal': 'Local archive',
            'docs.search.label': 'Search docs',
            'docs.search.placeholder': 'Search docs…',
            'docs.search.clear': 'Clear search',
            'docs.search.loading': 'Loading search index…',
            'docs.search.empty': 'No matching documents.',
            'docs.search.count': '{n} document(s) found',
            'docs.download': 'Download docs package',
            'docs.download.loading': 'Looking for the docs package…',
            'docs.download.notFound': 'No docs package found for {version}.',
            'docs.download.started': 'Downloading {name}',
            'docs.download.error': 'Download failed: ',
            'docs.download.manual': 'Open GitHub Releases',
            'lic.title': 'Dependencies & licenses',
            'lic.intro': "JBGE stands on a pile of open source. This list and every license text are read directly from NOTICE and licenses/ in the main repository; the site keeps no local copies. Fonts are listed separately. The project itself is MIT.",
            'lic.deps.title': 'Libraries',
            'lic.deps.desc': 'Libraries used for building, running and testing.',
            'lic.fonts.title': 'Fonts',
            'lic.fonts.desc': 'Fonts used by the UI and renderer, all under SIL OFL 1.1.',
            'lic.read': 'Read it',
            'lic.hide': 'Hide',
            'lic.loading': 'Loading…',
            'lic.retry': 'Retry',
            'lic.fail': "Couldn't load: ",
            'lic.listLoading': 'Loading dependencies and licenses from the main repository…',
            'lic.listError': "Couldn't load license information from the main repository: ",
            'lic.listEmpty': "No entries were found in the main repository's NOTICE.",
            'lic.unmapped': 'View the licenses directory on GitHub',
            'lic.note.title': 'Project license',
            'lic.note.body': 'JBGE is released under the MIT License — read <a href="https://github.com/juicefries/jbge/blob/main/LICENSE" target="_blank" rel="noopener">LICENSE</a>, third-party notices in <a href="https://github.com/juicefries/jbge/blob/main/NOTICE" target="_blank" rel="noopener">NOTICE</a>.'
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
        document.querySelectorAll('[data-i18n-placeholder]').forEach(function (el) {
            el.setAttribute('placeholder', t(el.getAttribute('data-i18n-placeholder')));
        });
        document.querySelectorAll('[data-i18n-aria-label]').forEach(function (el) {
            el.setAttribute('aria-label', t(el.getAttribute('data-i18n-aria-label')));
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
