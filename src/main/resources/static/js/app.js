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
});

