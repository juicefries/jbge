/* JBGE homepage — scroll reveal, hero parallax and reading progress. */
(function () {
    'use strict';

    function init() {
        if (document.documentElement.getAttribute('data-page') !== 'home') return;
        if (!document.body) return;

        var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        var progressBar = document.createElement('div');
        progressBar.className = 'home-scroll-progress';
        progressBar.setAttribute('aria-hidden', 'true');
        document.body.appendChild(progressBar);

        var ticking = false;
        function updateOnScroll() {
            if (ticking) return;
            ticking = true;
            window.requestAnimationFrame(function () {
                ticking = false;
                var doc = document.documentElement;
                var max = doc.scrollHeight - (window.innerHeight || doc.clientHeight || 0);
                var y = window.scrollY || window.pageYOffset || doc.scrollTop || 0;
                var progress = max > 0 ? Math.min(1, Math.max(0, y / max)) : 0;
                progressBar.style.transform = 'scaleX(' + progress + ')';
                if (!reduceMotion) {
                    doc.style.setProperty('--jbge-scroll', String(Math.round(y)));
                }
            });
        }

        window.addEventListener('scroll', updateOnScroll, { passive: true });
        window.addEventListener('resize', updateOnScroll);
        updateOnScroll();

        if (reduceMotion || !('IntersectionObserver' in window)) return;

        var revealTargets = document.querySelectorAll(
            '.home-trust-inner, .home-section-head, .home-bento, .home-products, .home-stack, ' +
            '.home-quotes, .home-memes, .home-meme-note, .home-road, .home-cta'
        );
        if (!revealTargets.length) return;

        var observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.classList.add('is-inview');
                    observer.unobserve(entry.target);
                }
            });
        }, { threshold: 0.12, rootMargin: '0px 0px -8% 0px' });

        revealTargets.forEach(function (el) {
            el.classList.add('home-reveal');
            observer.observe(el);
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
