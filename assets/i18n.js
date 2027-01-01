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
            'hero.docs': '免费开始 · 读文档',
            'hero.github': '预约演示 · 看源码',
            'home.ribbon': 'JBGE 2026 年度发布会 · 全程以文本形式召开',
            'home.heroTitle': '让每一个方块，都有企业级体验。',
            'home.tagline': '一个兴趣项目，更新随缘，不建议使用。',
            'home.lead': 'JBGE 是面向下一个十年的全栈方块游戏引擎，自带模组系统、注册表、方块模型、现代渲染与完整文档。不过现阶段它主要会做三件事：放方块、挖方块，以及真诚地建议你去看别的成熟项目。',
            'home.note': '无需信用卡 · 无需注册 · 因为根本没有账号系统',
            'home.window.mods': '已加载模组',
            'home.window.blocks': '方块种类',
            'home.window.status': '当前状态',
            'home.window.statusValue': '能跑',
            'home.float.mods': '个模组已加载',
            'home.float.stars': 'GitHub Stars 正在统计中',
            'home.trust.label': '站在巨人的肩膀上（合法的那种）',
            'home.trust.note': '* 以上均为开源依赖或自家模块，不是客户，也不代表他们为本站背书。',
            'home.feat.eyebrow': '01 — 为什么选择 JBGE',
            'home.feat.title': '看起来像未来，用起来像个人项目。',
            'home.feat.desc': '我们把一个个人兴趣项目，认真包装成了企业级平台。好消息是：东西真的能跑；更好的消息是：我们从不假装它很成熟。',
            'home.f1.title': '全栈式方块管理',
            'home.f1.body': '从放置、破坏到渲染，一个方块的一生都被妥善管理。目前已支持草方块与泥土，并且为未来可能出现的第三种方块预留了充足的想象空间。',
            'home.f1.tag': '草方块 · 泥土 · 以及理论上可以存在的其他方块',
            'home.f2.title': '半个引擎',
            'home.f2.body': '自带模组加载、注册表、BlockState、BlockModel 与语言系统。距离完整引擎，只差一个完整游戏。',
            'home.f3.title': '桌面优先',
            'home.f3.body': 'LWJGL 3 + OpenGL 打底，目前只考虑桌面端。不是不做移动端，是排期还没排到地球毁灭之后。',
            'home.f4.title': '可观测性拉满',
            'home.f4.body': '模组加载、语言载入、模型重建都有日志。出问题时你不一定知道怎么修，但至少知道日志在哪。',
            'home.f5.title': '文档驱动开发',
            'home.f5.body': '公开 API 配齐 Javadoc 与中英文网页文档。开发速度，已经明显跟不上写文档的速度。',
            'home.f6.title': 'MIT 开放治理',
            'home.f6.body': '源码公开、文档公开、许可证也公开。没有董事会，也没有融资计划；唯一股东是作者本人，且对项目发展方向基本没有意见。',
            'home.f6.tag': '0 轮融资 · 0 位员工 · 1 位作者',
            'home.products.eyebrow': '02 — 产品矩阵',
            'home.products.title': '一个项目，三个听起来很厉害的名字',
            'home.products.desc': '覆盖从核心 API 到桌面客户端的完整链路。服务端也在，只是还没有完全到场。',
            'home.p1.status': '已落地',
            'home.p1.title': '核心引擎',
            'home.p1.body': '模组加载、注册表、方块与模型、语言、资源管理……你写模组时需要的东西，基本都在这里。',
            'home.p2.status': '可用',
            'home.p2.title': '桌面客户端',
            'home.p2.body': '窗口、配置、事件循环与测试渲染。能打开一个窗口，已经比大多数只活在 README 里的项目强了。',
            'home.p3.status': '早期预览',
            'home.p3.title': '服务端',
            'home.p3.body': '入口已有雏形，世界与场景尚未正式实现。暂时可以理解为一个很有野心的预留文件夹。',
            'home.stack.label': '技术栈',
            'home.voice.eyebrow': '03 — 客户之声',
            'home.voice.title': '他们都在说什么',
            'home.voice.desc': '以下评价全部真实，只是评价者都不太独立。',
            'home.q1.text': '“用了 JBGE 之后，我终于意识到：原来引擎真的可以只有半个。”',
            'home.q1.name': '果汁薯条',
            'home.q1.role': '独立开发者 · 项目作者',
            'home.q2.text': '“我们成功地把一个 Java 方块游戏引擎，做成了一个 Java 方块游戏。”',
            'home.q2.name': '内部知情人士',
            'home.q2.role': '也是项目作者',
            'home.q3.text': '“不建议使用。”',
            'home.q3.name': 'JBGE 官网',
            'home.q3.role': '难得说了句实话',
            'home.ticker.1': '作者之后大概要靠 vibe coding 了',
            'home.ticker.2': '作者真的会去写文档吗？',
            'home.ticker.3': '这个页面估计只会有作者自己看',
            'home.ticker.4': '0 人关心，1 人自娱自乐',
            'home.ticker.5': '更新随缘，Bug 也是',
            'home.ticker.6': 'Star 不 Star 的无所谓，反正也没人看',
            'home.memes.eyebrow': '04 — 官方梗图',
            'home.memes.title': '官网梗图区（自制 + 捡来的，版权干净）',
            'home.memes.desc': '前三张是我们自己画的；后三张来自 Wikimedia Commons，都是 CC0 或公共领域作品，来源和许可都写在卡片上。没有搬运未授权图片，也没有版权方受伤。',
            'home.meme1.title': '惊喜已送达',
            'home.meme1.desc': '点击前请做好心理准备：它确实是个视频。',
            'home.meme2.title': '半个引擎，完整自信',
            'home.meme2.desc': '左半边是引擎，右半边在路线图里。',
            'home.meme3.title': '0 位销售在线',
            'home.meme3.desc': '所以别问客服电话了，问就是作者本人在写文档。',
            'home.meme4.title': '一切正常',
            'home.meme4.desc': '网站现状：一切正常。作者正在写文档，也正在 vibe coding。',
            'home.meme4.source': '来源：Wikimedia Commons · 公共领域（AI 生成）',
            'home.meme5.title': '开放获取，大概吧',
            'home.meme5.desc': '作者对“免费授权”的理解：只要能打开，应该就没问题。',
            'home.meme5.source': '来源：Wikimedia Commons · CC0 · Georg Reimer / Thomas Shafee',
            'home.meme6.title': '作者现在就要写文档',
            'home.meme6.desc': '左边：作者的计划。右边：作者实际在干的事。四格之后一般就变成 vibe coding 了。',
            'home.meme6.source': '来源：Wikimedia Commons · CC0 · Asanagi',
            'home.memes.note': '提示：页面侧边的“点击有惊喜”按钮可以拖到任何你觉得顺眼的位置。',
            'home.road.eyebrow': '05 — 未来路线图',
            'home.road.title': '清晰、宏大，且基本靠自觉的规划',
            'home.road.desc': '我们只承诺两件事：可能会做，也可能不会。',
            'home.road1.when': '现在 · 已发布',
            'home.road1.title': '先把东西做出来',
            'home.road1.body': '模组系统、方块模型、语言与文档已经就位；客户端演示场景仍在测试，离完整游戏还有一段距离。',
            'home.road2.when': '下一步 · 看心情',
            'home.road2.title': '更多方块、更多 API、更多文档',
            'home.road2.body': '继续把引擎做完整，顺手修掉一些东西，再加入更多东西。',
            'home.road3.when': '终极目标 · 有生之年',
            'home.road3.title': '一个真正能玩的方块游戏',
            'home.road3.body': '名字里有“游戏引擎”，但最终还是要先成为一个好玩的游戏。',
            'home.cta.eyebrow': '随时可以开始',
            'home.cta.title': '准备好开启数字化转型了吗？',
            'home.cta.body': '先从读文档开始。如果你是真的要做正经项目，我们依然建议你去看成熟项目；如果你只是好奇，欢迎随便逛逛。',
            'home.cta.docs': '进入文档中心',
            'home.cta.github': '查看源代码',
            'home.cta.note': '无需预约 · 无需销售联系 · 因为根本没有销售',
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
            'hero.docs': 'Start free — read docs',
            'hero.github': 'Book a demo — source',
            'home.ribbon': "JBGE 2026 Annual Launch · Held entirely in text form",
            'home.heroTitle': "Enterprise-grade. For every block.",
            'home.tagline': "A hobby project. Updates come and go. Probably don't use it.",
            'home.lead': "JBGE is a full-stack block game engine built for the next decade, complete with mod loading, registries, block models, modern rendering and thorough documentation. At this stage, however, it mainly does three things: placing blocks, breaking blocks, and sincerely recommending that you check out a more established project.",
            'home.note': "No credit card · No sign-up · Because there is no account system",
            'home.window.mods': "Mods loaded",
            'home.window.blocks': "Block types",
            'home.window.status': "Status",
            'home.window.statusValue': "It runs",
            'home.float.mods': "mods loaded",
            'home.float.stars': "GitHub stars: still counting",
            'home.trust.label': "Standing on the shoulders of giants (the legal kind)",
            'home.trust.note': "* The names above are open-source dependencies or our own modules — not customers, and not endorsements.",
            'home.feat.eyebrow': "01 — Why JBGE",
            'home.feat.title': "Looks like the future. Feels like a side project.",
            'home.feat.desc': "We have carefully packaged a personal hobby project as an enterprise-grade platform. The good news: it actually runs. The better news: we never pretend it is finished.",
            'home.f1.title': "Full-stack block management",
            'home.f1.body': "From placement and breaking to rendering, a block's whole life is carefully managed. Grass and dirt are supported today, with plenty of room for a hypothetical third block in the future.",
            'home.f1.tag': "Grass · Dirt · other blocks that may theoretically exist",
            'home.f2.title': "Half an engine",
            'home.f2.body': "Comes with mod loading, registries, BlockState, BlockModel and a language system. All that separates it from a complete engine is a complete game.",
            'home.f3.title': "Desktop first",
            'home.f3.body': "Built on LWJGL 3 and OpenGL, desktop only for now. We aren't skipping mobile — we just haven't scheduled it until after the heat death of the universe.",
            'home.f4.title': "Maximum observability",
            'home.f4.body': "Mod loading, language loading and mesh rebuilding all log something. When things break you may not know how to fix them, but at least you'll know where the log is.",
            'home.f5.title': "Documentation-driven",
            'home.f5.body': "Every public API gets Javadoc plus Chinese and English web docs. Development speed now clearly trails documentation speed.",
            'home.f6.title': "MIT open governance",
            'home.f6.body': "Open source, open docs, open licenses. No board, no funding plans; the sole shareholder is the author, who has basically no opinion on the project's direction.",
            'home.f6.tag': "0 funding rounds · 0 employees · 1 author",
            'home.products.eyebrow': "02 — Product matrix",
            'home.products.title': "One project. Three impressive-sounding names.",
            'home.products.desc': "A complete chain from core APIs to the desktop client. The server exists too; it just hasn't fully arrived yet.",
            'home.p1.status': "Shipped",
            'home.p1.title': "Core engine",
            'home.p1.body': "Mod loading, registries, blocks and models, languages, asset management… basically everything you need to write a mod.",
            'home.p2.status': "Usable",
            'home.p2.title': "Desktop client",
            'home.p2.body': "Window, configuration, event loop and test rendering. Opening a real window already puts it ahead of most projects that only exist in a README.",
            'home.p3.status': "Early preview",
            'home.p3.title': "Server",
            'home.p3.body': "Entry points are taking shape; worlds and scenes aren't officially implemented yet. For now, think of it as a very ambitious reserved folder.",
            'home.stack.label': "Stack",
            'home.voice.eyebrow': "03 — What people say",
            'home.voice.title': "What they're saying",
            'home.voice.desc': "Every quote below is genuine. The reviewers just aren't very independent.",
            'home.q1.text': "“After using JBGE, I finally realized an engine really can be only half of one.”",
            'home.q1.name': "juicefries",
            'home.q1.role': "Indie developer · project author",
            'home.q2.text': "“We successfully turned a Java block game engine into a Java block game.”",
            'home.q2.name': "Someone on the inside",
            'home.q2.role': "Also the project author",
            'home.q3.text': "“Probably don't use it.”",
            'home.q3.name': "The JBGE homepage",
            'home.q3.role': "Finally, an honest word",
            'home.ticker.1': "The author will probably just vibe-code from now on",
            'home.ticker.2': "Will the author actually write the docs?",
            'home.ticker.3': "This page is probably only ever going to be read by the author",
            'home.ticker.4': "0 people care. 1 person is having fun.",
            'home.ticker.5': "Updates whenever. Bugs too.",
            'home.ticker.6': "Stars are optional. Nobody's watching anyway.",
            'home.memes.eyebrow': "04 — Official memes",
            'home.memes.title': "The meme corner (homemade + borrowed, all copyright-clean)",
            'home.memes.desc': "The first three were drawn by us. The next three come from Wikimedia Commons and are CC0 or public domain, with source and license written on each card. No unauthorized reposts, no rights holders harmed.",
            'home.meme1.title': "Surprise delivered",
            'home.meme1.desc': "Prepare yourself before clicking: it really is a video.",
            'home.meme2.title': "Half an engine, fully confident",
            'home.meme2.desc': "The left half is the engine. The right half is on the roadmap.",
            'home.meme3.title': "0 sales reps online",
            'home.meme3.desc': "So stop asking for a sales hotline. The answer is the author, busy writing docs.",
            'home.meme4.title': "Everything is fine",
            'home.meme4.desc': "Site status: everything is fine. The author is writing docs and vibe-coding at the same time.",
            'home.meme4.source': "Source: Wikimedia Commons · Public domain (AI-generated)",
            'home.meme5.title': "Open access, apparently",
            'home.meme5.desc': "The author's definition of an open license: if it loads, it's probably fine.",
            'home.meme5.source': "Source: Wikimedia Commons · CC0 · Georg Reimer / Thomas Shafee",
            'home.meme6.title': "The author is writing the docs right now",
            'home.meme6.desc': "Left: the author's plan. Right: what the author is actually doing. After four panels, it's usually vibe coding.",
            'home.meme6.source': "Source: Wikimedia Commons · CC0 · Asanagi",
            'home.memes.note': "Tip: the “点击有惊喜” button at the side can be dragged wherever you like.",
            'home.road.eyebrow': "05 — Roadmap",
            'home.road.title': "A clear, ambitious plan, mostly dependent on willpower",
            'home.road.desc': "We only promise two things: it might happen, and it might not.",
            'home.road1.when': "Now · released",
            'home.road1.title': "Make the thing first",
            'home.road1.body': "Mod system, block models, languages and docs are in place; the client demo scene is still in testing and a full game is still some distance away.",
            'home.road2.when': "Next · whenever",
            'home.road2.title': "More blocks, more APIs, more docs",
            'home.road2.body': "Keep rounding out the engine, fix a few things along the way, and then add some more things.",
            'home.road3.when': "Endgame · someday",
            'home.road3.title': "A genuinely playable block game",
            'home.road3.body': "The name says game engine, but in the end it still needs to become a fun game first.",
            'home.cta.eyebrow': "Ready when you are",
            'home.cta.title': "Ready for your digital transformation?",
            'home.cta.body': "Start with the docs. If you're actually looking to build something serious, we still recommend an established project; if you're just curious, feel free to look around.",
            'home.cta.docs': "Enter the docs",
            'home.cta.github': "View source",
            'home.cta.note': "No appointment · No sales calls · Because there is no sales team",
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
