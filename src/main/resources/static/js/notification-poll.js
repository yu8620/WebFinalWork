/**
 * 消息未读 + 板块主待审核角标轮询（约 30 秒）
 */
(function () {
    const POLL_INTERVAL_MS = 30000;

    function updateMessageBadge(count) {
        const badge = document.getElementById('nav-unread-badge');
        if (!badge) return;
        if (count > 0) {
            badge.textContent = count > 99 ? '99+' : count;
            badge.classList.remove('d-none');
        } else {
            badge.textContent = '0';
            badge.classList.add('d-none');
        }
    }

    function shouldSuppressAuditBanner() {
        if (new URLSearchParams(window.location.search).get('from') === 'audit') {
            return true;
        }
        return document.querySelector('.audit-action-bar') != null;
    }

    function updateBoardOwnerAuditBadge(count) {
        const badge = document.getElementById('nav-board-owner-audit-badge');
        if (badge) {
            if (count > 0) {
                badge.textContent = count > 99 ? '99+' : count;
                badge.classList.remove('d-none');
            } else {
                badge.classList.add('d-none');
            }
        }
        const banner = document.getElementById('board-owner-audit-banner');
        const bannerCount = document.getElementById('board-owner-audit-banner-count');
        if (banner && bannerCount) {
            if (shouldSuppressAuditBanner()) {
                banner.classList.add('d-none');
                return;
            }
            bannerCount.textContent = count;
            if (count > 0) {
                banner.classList.remove('d-none');
            } else {
                banner.classList.add('d-none');
            }
        }
    }

    async function pollUnreadCount() {
        try {
            const resp = await fetch('/notifications/api/unread-count');
            const res = await resp.json();
            if (res.success && res.data) {
                updateMessageBadge(res.data.count || 0);
            }
        } catch (e) { /* ignore */ }
    }

    async function pollBoardOwnerAuditCount() {
        if (!document.getElementById('nav-board-owner-audit-badge') && !document.getElementById('board-owner-audit-banner')) {
            return;
        }
        try {
            const resp = await fetch('/board-owner/api/pending-audit-count');
            const res = await resp.json();
            if (res.success && res.data) {
                updateBoardOwnerAuditBadge(res.data.count || 0);
            }
        } catch (e) { /* ignore */ }
    }

    async function pollAll() {
        await Promise.all([pollUnreadCount(), pollBoardOwnerAuditCount()]);
    }

    window.initNotificationPoll = function () {
        pollAll();
        setInterval(pollAll, POLL_INTERVAL_MS);
    };
})();
