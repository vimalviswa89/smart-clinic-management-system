async function initShell(expectedRole) {
    const token = getToken();
    if (!token) {
        window.location.href = "/login";
        return null;
    }
    try {
        const me = await api("/api/auth/me");
        if (expectedRole && me.role !== expectedRole) {
            window.location.href = dashboardPath(me.role);
            return null;
        }
        const nameEl = document.getElementById("user-name");
        const roleEl = document.getElementById("user-role");
        const avatarEl = document.getElementById("user-avatar");
        if (nameEl) nameEl.textContent = me.name;
        if (roleEl) roleEl.textContent = me.role;
        if (avatarEl) avatarEl.textContent = (me.name || "U").charAt(0).toUpperCase();
        document.querySelectorAll(".sidebar a").forEach((link) => {
            if (link.getAttribute("href") === window.location.pathname) {
                link.classList.add("active");
            }
        });
        const menuBtn = document.getElementById("menu-btn");
        const sidebar = document.querySelector(".sidebar");
        if (menuBtn && sidebar) {
            menuBtn.addEventListener("click", () => sidebar.classList.toggle("open"));
        }
        const logoutBtn = document.getElementById("logout-btn");
        if (logoutBtn) logoutBtn.addEventListener("click", logout);
        return me;
    } catch (error) {
        showToast(error.message, "error");
        return null;
    }
}
