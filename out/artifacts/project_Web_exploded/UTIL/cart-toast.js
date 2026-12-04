/* Cart toast + header badge helpers (global)
 * Exposes:
 *   window.showAddToCartToast({ name, img, price, quantity, totalQty, cartUrl, viewUrl, error })
 *   window.showCartToastError(message)
 *   window.updateCartBadge(totalQty)
 *
 * Được nạp toàn cục từ head-assets.jsp.
 */
(function () {
  if (window.__cartToastLoaded) return;
  window.__cartToastLoaded = true;

  var TOAST_TTL_MS = 4200;
  var LEAVE_MS = 320;

  function ctx() {
    return (typeof window !== "undefined" && window.APP_CTX != null)
      ? window.APP_CTX
      : "";
  }

  function fmtVnd(n) {
    var num = Number(n || 0);
    try { return new Intl.NumberFormat("vi-VN").format(num) + "₫"; }
    catch (e) { return String(num) + "₫"; }
  }

  function escapeHtml(value) {
    return String(value == null ? "" : value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function ensureContainer() {
    var el = document.getElementById("cartToastContainer");
    if (el) return el;
    el = document.createElement("div");
    el.id = "cartToastContainer";
    el.className = "cart-toast-container";
    el.setAttribute("role", "region");
    el.setAttribute("aria-label", "Thông báo giỏ hàng");
    (document.body || document.documentElement).appendChild(el);
    return el;
  }

  function dismiss(toast) {
    if (!toast || toast.__leaving) return;
    toast.__leaving = true;
    toast.classList.add("is-leaving");
    toast.classList.remove("is-visible");
    setTimeout(function () {
      if (toast.parentNode) toast.parentNode.removeChild(toast);
    }, LEAVE_MS);
  }

  function buildToast(payload) {
    payload = payload || {};
    var name = payload.name ? String(payload.name) : "Sản phẩm";
    var img = payload.img ? String(payload.img) : "";
    var price = payload.price;
    var quantity = Number(payload.quantity || 0);
    var cartUrl = payload.cartUrl || (ctx() + "/gio-hang");
    var variant = payload.variant || (payload.error ? "error" : "success");
    var note = payload.note ? String(payload.note) : "";
    var hideFooter = payload.hideFooter === true || variant === "error";

    var isError = variant === "error";
    var isWarn = variant === "warning";

    var toast = document.createElement("div");
    toast.className = "cart-toast"
      + (isError ? " cart-toast--error" : "")
      + (isWarn ? " cart-toast--warning" : "");
    toast.setAttribute("role", isError ? "alert" : "status");
    toast.setAttribute("aria-live", isError ? "assertive" : "polite");

    var priceHtml = (price == null || price === "")
      ? ""
      : '<span class="cart-toast__price">' + escapeHtml(fmtVnd(price)) + '</span>';
    var qtyHtml = quantity > 0
      ? '<span class="cart-toast__qty">SL: ' + escapeHtml(String(quantity)) + '</span>'
      : "";
    var metaSep = priceHtml && qtyHtml ? ' • ' : '';

    var thumbHtml = img
      ? '<img src="' + escapeHtml(img) + '" alt="' + escapeHtml(name) + '"/>'
      : '<i class="fa-solid fa-box" aria-hidden="true" style="font-size:22px;color:#bbb;"></i>';

    var headerIcon, headerTitle;
    if (isError) {
      headerIcon = "fa-triangle-exclamation";
      headerTitle = payload.title || "Thêm vào giỏ hàng thất bại";
    } else if (isWarn) {
      headerIcon = "fa-circle-exclamation";
      headerTitle = payload.title || "Đã đạt giới hạn sản phẩm";
    } else {
      headerIcon = "fa-circle-check";
      headerTitle = payload.title || "Đã thêm vào giỏ hàng";
    }

    var noteHtml = note ? '<div class="cart-toast__subnote">' + escapeHtml(note) + '</div>' : '';

    toast.innerHTML = ''
      + '<div class="cart-toast__header">'
      +   '<i class="fa-solid ' + headerIcon + '" aria-hidden="true"></i>'
      +   '<span class="cart-toast__title">' + escapeHtml(headerTitle) + '</span>'
      +   '<button type="button" class="cart-toast__close" aria-label="Đóng">&times;</button>'
      + '</div>'
      + '<div class="cart-toast__body">'
      +   '<div class="cart-toast__thumb">' + thumbHtml + '</div>'
      +   '<div class="cart-toast__info">'
      +     '<div class="cart-toast__name">' + escapeHtml(name) + '</div>'
      +     (priceHtml || qtyHtml
              ? ('<div class="cart-toast__meta">' + priceHtml + metaSep + qtyHtml + '</div>')
              : '')
      +     noteHtml
      +   '</div>'
      + '</div>'
      + (hideFooter
          ? ''
          : ('<div class="cart-toast__footer">'
              + '<a class="cart-toast__btn cart-toast__btn--ghost" href="javascript:void(0)" data-dismiss="1">Tiếp tục mua</a>'
              + '<a class="cart-toast__btn cart-toast__btn--primary" href="' + escapeHtml(cartUrl) + '">Xem giỏ hàng</a>'
              + '</div>'));

    toast.addEventListener("click", function (e) {
      var closeBtn = e.target.closest ? e.target.closest(".cart-toast__close, [data-dismiss]") : null;
      if (closeBtn) {
        e.preventDefault();
        dismiss(toast);
      }
    });

    return toast;
  }

  function show(payload) {
    var container = ensureContainer();
    var toast = buildToast(payload);
    container.appendChild(toast);
    // force reflow để transition vào chạy mượt
    // eslint-disable-next-line no-unused-expressions
    toast.offsetHeight;
    toast.classList.add("is-visible");

    var ttl = (payload && payload.ttlMs) || TOAST_TTL_MS;
    toast.__timer = setTimeout(function () { dismiss(toast); }, ttl);

    toast.addEventListener("mouseenter", function () {
      if (toast.__timer) clearTimeout(toast.__timer);
    });
    toast.addEventListener("mouseleave", function () {
      toast.__timer = setTimeout(function () { dismiss(toast); }, 1600);
    });

    return toast;
  }

  function updateCartBadge(totalQty) {
    var n = Number(totalQty);
    if (!Number.isFinite(n) || n < 0) n = 0;
    var nodes = document.querySelectorAll("#cart-count, [data-cart-count]");
    nodes.forEach(function (el) {
      el.textContent = n > 99 ? "99+" : String(n);
      if (n > 0) {
        el.classList.add("is-visible");
        el.classList.remove("is-bumping");
        // trigger reflow to restart animation
        // eslint-disable-next-line no-unused-expressions
        el.offsetWidth;
        el.classList.add("is-bumping");
      } else {
        el.classList.remove("is-visible", "is-bumping");
      }
    });
  }

  window.showAddToCartToast = show;
  window.showCartToastError = function (message) {
    return show({
      name: message || "Có lỗi xảy ra khi thêm vào giỏ hàng.",
      variant: "error",
      hideFooter: true
    });
  };
  window.showCartToastWarning = function (opts) {
    opts = opts || {};
    return show({
      variant: "warning",
      title: opts.title,
      name: opts.name || opts.message || "Đã đạt giới hạn số lượng cho sản phẩm này.",
      img: opts.img,
      price: opts.price,
      quantity: opts.quantity,
      note: opts.note,
      cartUrl: opts.cartUrl,
      hideFooter: opts.hideFooter
    });
  };
  window.updateCartBadge = updateCartBadge;
})();
