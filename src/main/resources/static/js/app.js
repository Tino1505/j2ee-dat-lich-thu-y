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
      if (!field) return;
      const show = field.type === "password";
      field.type = show ? "text" : "password";
      button.setAttribute("aria-label", show ? "Ẩn mật khẩu" : "Hiện mật khẩu");
      button.setAttribute("aria-pressed", String(show));
      const icon = button.querySelector("i");
      if (icon) {
        icon.classList.toggle("bi-eye", !show);
        icon.classList.toggle("bi-eye-slash", show);
      }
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
  document.querySelectorAll("[data-auto-dismiss]").forEach((element) => {
    const delay = Number.parseInt(element.dataset.autoDismiss, 10) || 3000;
    const cleanParam = element.dataset.cleanQuery;
    if (cleanParam && window.history?.replaceState) {
      const url = new URL(window.location.href);
      if (url.searchParams.has(cleanParam)) {
        url.searchParams.delete(cleanParam);
        window.history.replaceState(
          {},
          document.title,
          url.pathname + url.search + url.hash,
        );
      }
    }
    let dismissed = false;
    const dismiss = () => {
      if (dismissed) return;
      dismissed = true;
      if (reducedMotion.matches) {
        element.remove();
        return;
      }
      if (element.classList.contains("toast-popup")) {
        element.classList.add("is-hiding");
        window.setTimeout(() => element.remove(), 320);
        return;
      }
      element.style.transition =
        "opacity 0.35s ease, max-height 0.35s ease, margin 0.35s ease, padding 0.35s ease";
      element.style.overflow = "hidden";
      element.style.maxHeight = `${element.offsetHeight}px`;
      requestAnimationFrame(() => {
        element.style.opacity = "0";
        element.style.maxHeight = "0";
        element.style.marginTop = "0";
        element.style.marginBottom = "0";
        element.style.paddingTop = "0";
        element.style.paddingBottom = "0";
        element.style.borderWidth = "0";
      });
      window.setTimeout(() => element.remove(), 380);
    };
    const timer = window.setTimeout(dismiss, delay);
    element
      .querySelector("[data-dismiss-toast]")
      ?.addEventListener("click", () => {
        window.clearTimeout(timer);
        dismiss();
      });
  });
})();
