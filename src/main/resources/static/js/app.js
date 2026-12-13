(() => {
  "use strict";
  const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
  if (!reducedMotion.matches && "IntersectionObserver" in window) {
    document.documentElement.classList.add("motion-ready");
    const observer = new IntersectionObserver(
      (entries) =>
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("revealed");
            observer.unobserve(entry.target);
          }
        }),
      { threshold: 0.08 },
    );
    document.querySelectorAll("[data-reveal]").forEach((element, index) => {
      element.style.transitionDelay = `${Math.min((index % 4) * 70, 210)}ms`;
      observer.observe(element);
    });
  }
  const topButton = document.querySelector(".back-top");
  const onScroll = () => {
    document
      .querySelector(".site-nav")
      ?.classList.toggle("scrolled", window.scrollY > 16);
    topButton?.classList.toggle("visible", window.scrollY > 500);
  };
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();
  topButton?.addEventListener("click", () =>
    window.scrollTo({
      top: 0,
      behavior: reducedMotion.matches ? "instant" : "smooth",
    }),
  );
  document
    .querySelectorAll(".sidebar-nav .nav-link, .site-nav .nav-link")
    .forEach((link) => {
      const path = new URL(link.href).pathname;
      if (
        path === location.pathname ||
        (path !== "/" && location.pathname.startsWith(path + "/"))
      ) {
        link.classList.add("active");
        link.setAttribute("aria-current", "page");
      }
    });
  document.querySelectorAll("[data-toggle-password]").forEach((button) =>
    button.addEventListener("click", () => {
      const field = document.getElementById(button.dataset.togglePassword);
      const show = field.type === "password";
      field.type = show ? "text" : "password";
      button.setAttribute("aria-label", show ? "Ẩn mật khẩu" : "Hiện mật khẩu");
      button.setAttribute("aria-pressed", String(show));
    }),
  );
  document.querySelectorAll("form[data-confirm-action]").forEach((form) =>
    form.addEventListener("submit", (event) => {
      if (form.dataset.confirmed) return;
      event.preventDefault();
      event.stopImmediatePropagation();
      const dialog = document.createElement("dialog");
      dialog.className = "action-dialog";
      const title = document.createElement("h2");
      title.textContent = form.dataset.confirmAction;
      const description = document.createElement("p");
      description.textContent = "Thao tác sẽ được ghi nhận vào lịch sử.";
      const actions = document.createElement("div");
      actions.className = "d-flex gap-2 mt-4";
      const cancel = document.createElement("button");
      cancel.className = "btn btn-outline-secondary";
      cancel.textContent = "Quay lại";
      const confirm = document.createElement("button");
      confirm.className = "btn btn-cuncung";
      confirm.textContent = form.dataset.confirmAction;
      actions.append(cancel, confirm);
      dialog.append(title, description, actions);
      document.body.append(dialog);
      cancel.addEventListener("click", () => dialog.close());
      confirm.addEventListener("click", () => {
        form.dataset.confirmed = "true";
        dialog.close();
        form.requestSubmit();
      });
      dialog.addEventListener("close", () => dialog.remove());
      dialog.showModal();
      cancel.focus();
    }),
  );
  document.querySelectorAll('form[method="post" i]').forEach((form) => {
    form.addEventListener("submit", () => {
      if (!form.checkValidity()) return;
      setTimeout(() => {
        if (document.querySelector("#clientValidationAlert:not(.d-none)"))
          return;
        form
          .querySelectorAll('button[type="submit"], button:not([type])')
          .forEach((button) => {
            button.disabled = true;
            button.dataset.busy = "true";
            button.setAttribute("aria-busy", "true");
          });
      }, 0);
    });
  });
  window.addEventListener("pageshow", () =>
    document.querySelectorAll("[data-busy]").forEach((button) => {
      button.disabled = false;
      button.removeAttribute("aria-busy");
      delete button.dataset.busy;
    }),
  );
  document.querySelectorAll("input, select, textarea").forEach((input) => {
    if (!input.id) input.id = `field-${crypto.randomUUID()}`;
    if (
      !input.getAttribute("aria-label") &&
      !document.querySelector(`label[for="${CSS.escape(input.id)}"]`)
    ) {
      const label = input
        .closest(".mb-3, .mb-2, .col-md-6, .col-lg-6")
        ?.querySelector("label");
      if (label && !label.htmlFor) label.htmlFor = input.id;
    }
  });
  document.querySelectorAll("img").forEach((image) =>
    image.addEventListener("error", () => {
      if (image.dataset.fallback) return;
      image.dataset.fallback = "true";
      image.src = "/images/pets/default-pet.svg";
    }),
  );
  document
    .querySelectorAll(".alert-danger, .invalid-feedback")
    .forEach((element) => element.setAttribute("role", "alert"));
})();
