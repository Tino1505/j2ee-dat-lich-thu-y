/**
 * Script dùng chung cho toàn bộ giao diện Cún Cưng.
 */
document.addEventListener("DOMContentLoaded", () => {
    // Tự động đóng thông báo flash sau 5 giây
    const autoAlerts = document.querySelectorAll(".alert-dismissible[data-auto-dismiss='true']");
    autoAlerts.forEach((alertEl) => {
        setTimeout(() => {
            const closeBtn = alertEl.querySelector(".btn-close");
            if (closeBtn) {
                closeBtn.click();
            }
        }, 5000);
    });

    // Tự động đánh dấu active cho mục menu Sidebar đang mở (Admin / Doctor / Customer)
    const currentPath = window.location.pathname;
    const sidebarLinks = document.querySelectorAll(".sidebar-nav .nav-link");
    sidebarLinks.forEach((link) => {
        const href = link.getAttribute("href");
        if (!href) return;
        if (currentPath === href || (href !== "/" && currentPath.startsWith(href + "/"))) {
            link.classList.add("active");
            link.setAttribute("aria-current", "page");
        }
    });
});

