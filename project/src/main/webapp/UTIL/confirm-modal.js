/**
 * Reusable confirm modal.
 *
 * Usage:
 *   window.appConfirm({
 *     title: "Hủy đơn hàng?",
 *     message: "Bạn có chắc muốn hủy đơn hàng này không?",
 *     confirmText: "Hủy đơn",
 *     cancelText: "Quay lại",
 *     variant: "danger" | "warning" | "info",
 *     icon: "fa-solid fa-triangle-exclamation" // optional, override default
 *   }).then(function (ok) { if (ok) ...; });
 */
(function () {
    if (window.appConfirm) return;

    var overlay = null;
    var box = null;
    var iconEl = null;
    var titleEl = null;
    var messageEl = null;
    var confirmBtn = null;
    var cancelBtn = null;
    var currentResolve = null;
    var keydownHandler = null;

    var DEFAULT_ICONS = {
        danger: "fa-solid fa-triangle-exclamation",
        warning: "fa-solid fa-circle-exclamation",
        info: "fa-solid fa-circle-info"
    };

    function ensureMounted() {
        if (overlay) return;
        overlay = document.createElement("div");
        overlay.className = "app-confirm__overlay";
        overlay.setAttribute("role", "dialog");
        overlay.setAttribute("aria-modal", "true");
        overlay.innerHTML =
            '<div class="app-confirm__box">' +
              '<div class="app-confirm__body">' +
                '<div class="app-confirm__icon"><i></i></div>' +
                '<h3 class="app-confirm__title"></h3>' +
                '<p class="app-confirm__message"></p>' +
              '</div>' +
              '<div class="app-confirm__actions">' +
                '<button type="button" class="app-confirm__btn app-confirm__btn--cancel"></button>' +
                '<button type="button" class="app-confirm__btn app-confirm__btn--confirm"></button>' +
              '</div>' +
            '</div>';
        document.body.appendChild(overlay);

        box = overlay.querySelector(".app-confirm__box");
        iconEl = overlay.querySelector(".app-confirm__icon i");
        titleEl = overlay.querySelector(".app-confirm__title");
        messageEl = overlay.querySelector(".app-confirm__message");
        confirmBtn = overlay.querySelector(".app-confirm__btn--confirm");
        cancelBtn = overlay.querySelector(".app-confirm__btn--cancel");

        confirmBtn.addEventListener("click", function () { close(true); });
        cancelBtn.addEventListener("click", function () { close(false); });
        overlay.addEventListener("click", function (e) {
            if (e.target === overlay) close(false);
        });
    }

    function close(result) {
        if (!overlay) return;
        overlay.classList.remove("is-open");
        if (keydownHandler) {
            document.removeEventListener("keydown", keydownHandler);
            keydownHandler = null;
        }
        var resolve = currentResolve;
        currentResolve = null;
        if (resolve) resolve(!!result);
    }

    window.appConfirm = function (opts) {
        opts = opts || {};
        ensureMounted();

        // Nếu đang mở confirm khác thì đóng cái cũ trước
        if (currentResolve) close(false);

        var variant = opts.variant || "danger";
        overlay.classList.remove("app-confirm--danger", "app-confirm--warning", "app-confirm--info");
        overlay.classList.add("app-confirm--" + variant);

        iconEl.className = opts.icon || DEFAULT_ICONS[variant] || DEFAULT_ICONS.danger;
        titleEl.textContent = opts.title || "Bạn có chắc?";
        messageEl.textContent = opts.message || "";
        confirmBtn.textContent = opts.confirmText || "Xác nhận";
        cancelBtn.textContent = opts.cancelText || "Hủy";

        return new Promise(function (resolve) {
            currentResolve = resolve;
            overlay.classList.add("is-open");

            keydownHandler = function (e) {
                if (e.key === "Escape") close(false);
                else if (e.key === "Enter") close(true);
            };
            document.addEventListener("keydown", keydownHandler);

            setTimeout(function () {
                if (confirmBtn) confirmBtn.focus();
            }, 50);
        });
    };
})();
