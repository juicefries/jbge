/* JBGE homepage — draggable surprise link, fake SMS and random prank popups. */
(function () {
    'use strict';

    var TARGET_URL = 'https://b23.tv/vT8IGEl';
    var STORAGE_KEY = 'jbge-floating-link-position-v1';
    var GAP = 8;
    var DRAG_THRESHOLD = 5;
    var SMS_DELAY_MS = 30000;
    var MAX_POPUPS = 3;

    var POPUPS = [
        {
            icon: '🎁',
            title: '恭喜！您已被随机选中',
            text: '点击领取本站神秘惊喜礼包（真的只有惊喜，没有礼包）'
        },
        {
            icon: '⚡',
            title: '系统提示',
            text: '检测到您已停留一会儿了。为了您的健康，请点击这里活动一下手指。'
        },
        {
            icon: '📦',
            title: '更新可用',
            text: 'JBGE 新版本正在后台下载…… 其实没有，点这里看看别的吧。'
        }
    ];

    function init() {
        if (!document.body) return;
        // Everything in this file is intentionally homepage-only.
        if (document.documentElement.getAttribute('data-page') !== 'home') return;

        initFloatingLink();
        initPranks();
    }

    function initFloatingLink() {
        if (document.querySelector('.floating-surprise')) return;

        var link = document.createElement('a');
        link.className = 'floating-surprise';
        link.href = TARGET_URL;
        link.target = '_blank';
        link.rel = 'noopener noreferrer';
        link.draggable = false;
        link.setAttribute('aria-label', '点击有惊喜');

        var icon = document.createElement('span');
        icon.className = 'floating-surprise-spark';
        icon.setAttribute('aria-hidden', 'true');
        icon.textContent = '✦';
        var label = document.createElement('span');
        label.textContent = '点击有惊喜';
        link.appendChild(icon);
        link.appendChild(label);
        document.body.appendChild(link);

        var dragging = false;
        var moved = false;
        var pointerId = null;
        var startX = 0;
        var startY = 0;
        var startLeft = 0;
        var startTop = 0;
        var suppressClickUntil = 0;

        function viewport() {
            return {
                w: window.innerWidth || document.documentElement.clientWidth || 0,
                h: window.innerHeight || document.documentElement.clientHeight || 0
            };
        }

        function clamp(value, min, max) {
            return Math.min(Math.max(value, min), Math.max(min, max));
        }

        function place(left, top, persist) {
            var rect = link.getBoundingClientRect();
            var vp = viewport();
            var width = rect.width || link.offsetWidth || 120;
            var height = rect.height || link.offsetHeight || 40;
            left = clamp(left, GAP, vp.w - width - GAP);
            top = clamp(top, GAP, vp.h - height - GAP);
            link.style.left = Math.round(left) + 'px';
            link.style.top = Math.round(top) + 'px';
            link.style.right = 'auto';
            link.style.transform = 'none';
            if (persist) {
                try {
                    localStorage.setItem(STORAGE_KEY, JSON.stringify({
                        left: Math.round(left),
                        top: Math.round(top)
                    }));
                } catch (e) { /* ignore storage errors */ }
            }
        }

        function restore() {
            try {
                var saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null');
                if (saved && typeof saved.left === 'number' && typeof saved.top === 'number') {
                    place(saved.left, saved.top, false);
                }
            } catch (e) { /* ignore storage errors */ }
        }

        link.addEventListener('pointerdown', function (ev) {
            if (ev.pointerType === 'mouse' && ev.button !== 0) return;
            dragging = true;
            moved = false;
            pointerId = ev.pointerId;
            startX = ev.clientX;
            startY = ev.clientY;
            var rect = link.getBoundingClientRect();
            startLeft = rect.left;
            startTop = rect.top;
            if (link.setPointerCapture) {
                try { link.setPointerCapture(ev.pointerId); } catch (e) { /* ignore */ }
            }
        });

        window.addEventListener('pointermove', function (ev) {
            if (!dragging || (pointerId !== null && ev.pointerId !== pointerId)) return;
            var dx = ev.clientX - startX;
            var dy = ev.clientY - startY;
            if (!moved) {
                if (Math.abs(dx) + Math.abs(dy) < DRAG_THRESHOLD) return;
                moved = true;
                link.classList.add('is-dragging');
            }
            if (ev.cancelable) ev.preventDefault();
            place(startLeft + dx, startTop + dy, false);
        }, { passive: false });

        function endDrag(ev) {
            if (!dragging) return;
            if (ev && pointerId !== null && ev.pointerId !== undefined && ev.pointerId !== pointerId) return;
            dragging = false;
            link.classList.remove('is-dragging');
            if (link.releasePointerCapture && pointerId !== null) {
                try { link.releasePointerCapture(pointerId); } catch (e) { /* ignore */ }
            }
            pointerId = null;
            if (moved) {
                var rect = link.getBoundingClientRect();
                place(rect.left, rect.top, true);
                suppressClickUntil = Date.now() + 350;
            }
            moved = false;
        }

        window.addEventListener('pointerup', endDrag);
        window.addEventListener('pointercancel', endDrag);

        link.addEventListener('click', function (ev) {
            if (Date.now() < suppressClickUntil) {
                ev.preventDefault();
                ev.stopPropagation();
                suppressClickUntil = 0;
            }
        }, true);

        function reclamp() {
            if (link.style.left) {
                var rect = link.getBoundingClientRect();
                place(rect.left, rect.top, false);
            }
        }

        window.addEventListener('resize', reclamp);
        window.addEventListener('orientationchange', function () {
            window.setTimeout(reclamp, 120);
        });
        if (window.visualViewport) window.visualViewport.addEventListener('resize', reclamp);
        if (window.ResizeObserver) {
            var resizeObserver = new ResizeObserver(reclamp);
            resizeObserver.observe(document.documentElement);
        }

        window.addEventListener('storage', function (ev) {
            if (ev.key === STORAGE_KEY) restore();
        });

        restore();
    }

    function initPranks() {
        if (window.__jbgePranksStarted) return;
        window.__jbgePranksStarted = true;

        var smsShown = false;
        var popupCount = 0;
        var popupTimer = null;
        var smsTimer = null;
        var visibleMs = 0;
        var activeSince = document.visibilityState === 'visible' ? Date.now() : null;
        var popupOrder = POPUPS.map(function (item, index) { return index; }).sort(function () {
            return Math.random() - 0.5;
        });

        function removeWithAnimation(el) {
            if (!el || !el.parentNode) return;
            el.classList.remove('is-visible');
            el.classList.add('is-leaving');
            window.setTimeout(function () {
                if (el.parentNode) el.parentNode.removeChild(el);
            }, 420);
        }

        function createSms() {
            var el = document.createElement('div');
            el.className = 'fake-sms';
            el.setAttribute('role', 'dialog');
            el.setAttribute('aria-label', '短信通知');
            el.innerHTML =
                '<div class="fake-sms-phone">' +
                    '<div class="fake-sms-head">' +
                        '<span class="fake-sms-app"><span class="fake-sms-app-icon" aria-hidden="true">✉</span>短信</span>' +
                        '<span class="fake-sms-time">刚刚</span>' +
                    '</div>' +
                    '<a class="fake-sms-body" href="' + TARGET_URL + '" target="_blank" rel="noopener noreferrer">' +
                        '<span class="fake-sms-sender">【JBGE 移动】</span>' +
                        '<span class="fake-sms-text">尊敬的客户，您本月国内通用流量共 6.12G，截至 20 日 17 时 05 分，已使用 5.76G，剩余不足 500M。如需查看更多剩余可用流量等更多详情，可点此查看：<u>https://b23.tv/vT8IGEl</u>。以上信息可能存在延时，具体以详单为准。回复 TD 退订（大概没用）。</span>' +
                    '</a>' +
                '</div>' +
                '<button type="button" class="fake-sms-close" aria-label="关闭通知">×</button>';
            el.querySelector('.fake-sms-close').addEventListener('click', function (ev) {
                ev.preventDefault();
                ev.stopPropagation();
                removeWithAnimation(el);
            });
            return el;
        }

        function showSms() {
            if (smsShown) return;
            smsShown = true;
            var el = createSms();
            document.body.appendChild(el);
            window.requestAnimationFrame(function () {
                window.requestAnimationFrame(function () { el.classList.add('is-visible'); });
            });
            scheduleRandomPopup();
        }

        function remainingDwell() {
            var total = visibleMs + (activeSince === null ? 0 : Date.now() - activeSince);
            return Math.max(0, SMS_DELAY_MS - total);
        }

        function clearSmsTimer() {
            if (smsTimer !== null) {
                window.clearTimeout(smsTimer);
                smsTimer = null;
            }
        }

        function armSmsTimer() {
            clearSmsTimer();
            if (smsShown || document.visibilityState !== 'visible') return;
            if (activeSince === null) activeSince = Date.now();
            smsTimer = window.setTimeout(function () {
                smsTimer = null;
                showSms();
            }, remainingDwell());
        }

        document.addEventListener('visibilitychange', function () {
            if (document.visibilityState === 'visible') {
                if (activeSince === null) activeSince = Date.now();
                armSmsTimer();
            } else {
                if (activeSince !== null) {
                    visibleMs += Date.now() - activeSince;
                    activeSince = null;
                }
                clearSmsTimer();
            }
        });
        armSmsTimer();

        function createPopup(item, index) {
            var el = document.createElement('div');
            el.className = 'fake-pop fake-pop-' + (index % 3);
            el.setAttribute('role', 'dialog');
            el.setAttribute('aria-label', '整活通知');
            el.innerHTML =
                '<a class="fake-pop-body" href="' + TARGET_URL + '" target="_blank" rel="noopener noreferrer">' +
                    '<span class="fake-pop-icon" aria-hidden="true">' + item.icon + '</span>' +
                    '<span class="fake-pop-copy"><strong>' + item.title + '</strong><small>' + item.text + '</small></span>' +
                '</a>' +
                '<button type="button" class="fake-pop-close" aria-label="关闭通知">×</button>';
            el.querySelector('.fake-pop-close').addEventListener('click', function (ev) {
                ev.preventDefault();
                ev.stopPropagation();
                removeWithAnimation(el);
            });
            return el;
        }

        function scheduleRandomPopup() {
            if (popupCount >= MAX_POPUPS) return;
            var delay = 20000 + Math.random() * 20000;
            popupTimer = window.setTimeout(function () {
                popupTimer = null;
                showRandomPopup();
            }, delay);
        }

        function showRandomPopup() {
            if (popupCount >= MAX_POPUPS) return;
            if (document.visibilityState !== 'visible') {
                popupTimer = window.setTimeout(function () {
                    popupTimer = null;
                    showRandomPopup();
                }, 5000);
                return;
            }
            var item = POPUPS[popupOrder[popupCount % popupOrder.length]];
            var el = createPopup(item, popupCount);
            popupCount += 1;
            document.body.appendChild(el);
            window.requestAnimationFrame(function () {
                window.requestAnimationFrame(function () { el.classList.add('is-visible'); });
            });
            window.setTimeout(function () {
                if (el.parentNode && !el.classList.contains('is-leaving')) removeWithAnimation(el);
            }, 11000);
            if (popupCount < MAX_POPUPS) scheduleRandomPopup();
        }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
