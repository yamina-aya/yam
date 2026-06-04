(function () {
    function initDashboardSidebar() {
        var sidebar = document.getElementById('sidebar');
        var toggleBtn = document.getElementById('sidebarToggle');
        if (!sidebar || !toggleBtn) {
            return;
        }

        var STORAGE_KEY = 'cf_sidebar_collapsed';
        var initiallyCollapsed = false;
        try {
            initiallyCollapsed = localStorage.getItem(STORAGE_KEY) === '1';
        } catch (e) {
            initiallyCollapsed = false;
        }

        function applySidebarState(collapsed) {
            sidebar.classList.toggle('collapsed', collapsed);
            sidebar.classList.toggle('expanded', !collapsed);
            toggleBtn.setAttribute('aria-expanded', collapsed ? 'false' : 'true');
        }

        applySidebarState(initiallyCollapsed);

        toggleBtn.addEventListener('click', function () {
            var collapsed = !sidebar.classList.contains('collapsed');
            applySidebarState(collapsed);
            try {
                localStorage.setItem(STORAGE_KEY, collapsed ? '1' : '0');
            } catch (e) {
                /* Ignore storage restrictions */
            }
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initDashboardSidebar);
    } else {
        initDashboardSidebar();
    }
})();
