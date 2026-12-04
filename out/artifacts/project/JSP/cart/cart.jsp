<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Giỏ hàng</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/cart/cart.css?v=20260420b"/>
</head>
<body class="cart-page">
<jsp:include page="../header-footer/header.jsp"/>

<main class="cart-main">
    <div class="cart-wrap">

        <h1 class="cart-page-title">Giỏ hàng</h1>

        <div class="cart-grid">
            <div class="cart-col-main">
                <div class="cart-list-wrap">
                    <div class="cart-card cart-card--list">
                        <h2 class="cart-list-heading">Danh sách sản phẩm</h2>
                        <c:choose>
                            <c:when test="${empty cartItems}">
                                <div class="cart-empty-msg">Giỏ hàng đang trống. <a href="${pageContext.request.contextPath}/trang-chu">Tiếp tục mua sắm</a></div>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="it" items="${cartItems}">
                                    <c:set var="__stock" value="${it.product.quantity}"/>
                                    <c:set var="__maxPer" value="99"/>
                                    <c:set var="__allowedMax" value="${__stock lt __maxPer ? __stock : __maxPer}"/>
                                    <div class="cart-item"
                                         data-pid="${it.product.id}"
                                         data-unit="${it.price}"
                                         data-original-unit="${it.product.originalPrice}"
                                         data-stock="${__stock}"
                                         data-max="${__allowedMax}">
                                        <div class="cart-item__thumb">
                                            <a class="cart-item__img-wrap" href="${pageContext.request.contextPath}/san-pham-chi-tiet/${it.product.slug}">
                                                <img class="pimg" src="${it.product.img}" alt="${it.product.name}"/>
                                            </a>
                                            <button type="button" class="cart-item__remove-txt" data-remove="${it.product.id}" aria-label="Xóa">Xóa</button>
                                        </div>

                                        <div class="cart-item__info">
                                            <a class="pname" href="${pageContext.request.contextPath}/san-pham-chi-tiet/${it.product.slug}">${it.product.name}</a>
                                            <c:set var="varLabel" value="${not empty it.product.weight ? it.product.weight : it.product.category}"/>
                                            <c:if test="${not empty varLabel}">
                                                <button type="button" class="cart-var-pill" disabled aria-hidden="true">
                                                    <span><c:out value="${varLabel}"/></span>
                                                    <i class="fa-solid fa-chevron-right"></i>
                                                </button>
                                            </c:if>
                                        </div>

                                        <div class="cart-item__right">
                                            <div class="cart-line-prices">
                                                <div class="line-total price-row" data-total="${it.totalPrice}">
                                                    <div class="cart-line-price-row">
                                                        <span class="line-total-amount"><f:formatNumber value="${it.totalPrice}" type="number" pattern="#,##0"/>₫</span>
                                                        <c:if test="${it.product.originalPrice > it.price && it.product.originalPrice > 0}">
                                                            <span class="cart-line-old-wrap">
                                                                <span class="cart-line-old"><f:formatNumber value="${it.product.originalPrice * it.quantity}" type="number" pattern="#,##0"/>₫</span>
                                                                <i class="fa-solid fa-caret-down cart-line-price-arrow" aria-hidden="true"></i>
                                                            </span>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </div>
                                            <div class="qty-ctrl"
                                                 data-pid="${it.product.id}"
                                                 data-unit="${it.price}"
                                                 data-max="${__allowedMax}"
                                                 data-stock="${__stock}"
                                                 aria-label="Chọn số lượng">
                                                <button class="qty-trash" type="button" data-act="trim" aria-label="Giảm hoặc xóa" title="Giảm hoặc xóa">
                                                    <i class="fa-solid fa-trash"></i>
                                                </button>
                                                <input class="qty-input" type="number" min="1" max="${__allowedMax}" value="${it.quantity}" inputmode="numeric" aria-label="Số lượng"/>
                                                <button class="qty-plus" type="button" data-act="inc" aria-label="Tăng số lượng" title="Tăng"><span class="qty-plus__icon">+</span></button>
                                            </div>
                                            <c:if test="${__stock gt 0 and __stock lt 10}">
                                                <div class="cart-stock-hint">Chỉ còn ${__stock} sản phẩm</div>
                                            </c:if>
                                            <c:if test="${__stock le 0}">
                                                <div class="cart-stock-hint cart-stock-hint--out">Tạm hết hàng</div>
                                            </c:if>
                                        </div>
                                    </div>
                                </c:forEach>
                                <div class="cart-list-footer">
                                    <form id="cartClearAllForm" action="${pageContext.request.contextPath}/cart" method="post">
                                        <input type="hidden" name="action" value="clear"/>
                                        <button class="cart-clear-all" type="submit">Xóa tất cả sản phẩm</button>
                                    </form>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <aside class="cart-aside">
                <section class="cart-card cart-card--aside">
                    <div class="cart-recipient-hd">
                        <h2 class="cart-recipient-title">Thông tin nhận hàng</h2>
                        <button type="button" class="cart-recipient-change" id="btnOpenAddrModal">Thay đổi</button>
                    </div>
                    <div class="cart-recipient-body">
                        <c:choose>
                            <c:when test="${not empty sessionScope.auth}">
                                <div class="cart-recipient-name-row" id="recipientNameRow">
                                    <strong id="recipientName"><c:out value="${sessionScope.auth.full_name}"/></strong>
                                    <span class="cart-recipient-phone" id="recipientPhone"><c:out value="${sessionScope.auth.phone}"/></span>
                                </div>
                                <p class="cart-recipient-addr" id="recipientAddr"><c:out value="${sessionScope.auth.address}"/></p>
                                <p class="cart-recipient-addr-note">Địa chỉ có thể thay đổi khi thanh toán.</p>
                            </c:when>
                            <c:otherwise>
                                <p class="cart-recipient-muted">Đăng nhập để xem và chỉnh sửa địa chỉ giao hàng.</p>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <p class="cart-recipient-note" style="display:none;"></p>
                </section>

                <section class="cart-card cart-card--aside cart-card--summary" aria-label="Tóm tắt đơn hàng">
                    <div class="sum">
                        <div class="sum-row">
                            <span>Tổng tiền hàng</span>
                            <span id="cartMerchandiseTotal" data-amount="${cartTotalAmount}"><f:formatNumber value="${cartTotalAmount}" type="number" pattern="#,##0"/>₫</span>
                        </div>
                        <div class="sum-row sum-row--discount">
                            <span>Giảm giá sản phẩm</span>
                            <span>0₫</span>
                        </div>
                        <div class="sum-row sum-row--subtotal">
                            <span>Tạm tính tổng thanh toán</span>
                            <span class="cart-sum-total" id="cartTotalAmount" data-amount="${cartTotalAmount}"><f:formatNumber value="${cartTotalAmount}" type="number" pattern="#,##0"/>₫</span>
                        </div>

                        <c:choose>
                            <c:when test="${not empty cartItems}">
                                <a class="btn btn-checkout js-go-checkout" href="${pageContext.request.contextPath}/thanh-toan">
                                    Thanh toán (<span id="cartTotalQty">${cartTotalQuantity}</span>)
                                </a>
                            </c:when>
                            <c:otherwise>
                                <span class="btn btn-checkout btn-checkout--disabled" aria-disabled="true">Thanh toán (0)</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </section>
            </aside>
        </div>
    </div>
</main>

<%-- ===== BẠN CÓ THỂ THÍCH ===== --%>
<c:if test="${not empty suggestedProducts}">
<div class="cart-suggest-wrap">
    <div class="cart-suggest-inner">
        <h2 class="cart-suggest-title">Bạn có thể thích</h2>
        <div class="cart-suggest-grid">
            <c:forEach var="sp" items="${suggestedProducts}">
                <div class="cart-suggest-card">
                    <a class="cart-suggest-img-link" href="${pageContext.request.contextPath}/san-pham-chi-tiet/${sp.slug}">
                        <img src="${sp.img}" alt="${sp.name}" loading="lazy"/>
                    </a>
                    <div class="cart-suggest-body">
                        <div class="cart-suggest-price">
                            <c:choose>
                                <c:when test="${sp.originalPrice > sp.price && sp.originalPrice > 0}">
                                    <del class="cart-suggest-old"><f:formatNumber value="${sp.originalPrice}" pattern="#,##0"/>₫</del>
                                    <div class="cart-suggest-price-row">
                                        <span class="cart-suggest-new"><f:formatNumber value="${sp.price}" pattern="#,##0"/>₫</span>
                                        <span class="cart-suggest-badge">-<f:formatNumber value="${(1 - sp.price/sp.originalPrice)*100}" maxFractionDigits="0"/>%</span>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <span class="cart-suggest-new"><f:formatNumber value="${sp.price}" pattern="#,##0"/>₫</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <a class="cart-suggest-name" href="${pageContext.request.contextPath}/san-pham-chi-tiet/${sp.slug}">${sp.name}</a>
                        <button class="cart-suggest-btn addToCartBtn" data-id="${sp.id}">Chọn mua</button>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
</div>
</c:if>

<jsp:include page="../header-footer/footer.jsp"/>

<%-- ===== MODAL CHỌN ĐỊA CHỈ NHẬN HÀNG ===== --%>
<div class="addr-modal-backdrop" id="addrModalBackdrop" aria-hidden="true">
  <div class="addr-modal" role="dialog" aria-modal="true" aria-labelledby="addrModalTitle">

    <%-- Header --%>
    <div class="addr-modal__header">
      <h2 id="addrModalTitle">Địa chỉ nhận hàng mới</h2>
      <button type="button" class="addr-modal__close" id="addrModalClose" aria-label="Đóng">
        <i class="fa-solid fa-xmark"></i>
      </button>
    </div>

    <%-- Danh sách địa chỉ đã có --%>
    <div class="addr-modal__list" id="addrList">
      <%-- Render bằng JS --%>
    </div>

    <%-- Nút thêm mới --%>
    <button type="button" class="addr-modal__add-btn" id="addrAddBtn">
      <i class="fa-solid fa-plus"></i> Thêm địa chỉ mới
    </button>

    <%-- Form thêm địa chỉ mới (ẩn mặc định) --%>
    <div class="addr-modal__form-wrap" id="addrFormWrap" style="display:none;">
      <div class="addr-modal__form-header">
        <h3>Địa chỉ nhận hàng mới</h3>
      </div>

      <form class="addr-modal__form" id="addrNewForm">
        <h4 class="addr-form-section-title">Thông tin nhận hàng</h4>

        <div class="addr-gender-row">
          <label class="addr-radio">
            <input type="radio" name="addrGender" value="anh" checked/>
            <span class="addr-radio__dot"></span>
            <span>Anh</span>
          </label>
          <label class="addr-radio">
            <input type="radio" name="addrGender" value="chi"/>
            <span class="addr-radio__dot"></span>
            <span>Chị</span>
          </label>
        </div>

        <div class="addr-field">
          <input type="text" id="addrFullName" name="fullName" placeholder=" " required/>
          <label>Họ và tên <span class="req">*</span></label>
        </div>

        <div class="addr-field">
          <input type="text" id="addrPhone" name="phone" placeholder=" " required/>
          <label>Số điện thoại <span class="req">*</span></label>
        </div>

        <div class="addr-field addr-field--select">
          <select id="addrProvinceSelect">
            <option value="">Chọn tỉnh/thành</option>
          </select>
          <input type="hidden" name="province" id="addrProvinceInput"/>
          <label>Phường/Xã, Tỉnh/Thành <span class="req">*</span></label>
          <i class="fa-solid fa-chevron-right addr-select-arrow"></i>
        </div>

        <div class="addr-field addr-field--select">
          <select id="addrDistrictSelect" disabled>
            <option value="">Chọn quận/huyện</option>
          </select>
          <input type="hidden" name="district" id="addrDistrictInput"/>
          <label>Quận/Huyện <span class="req">*</span></label>
          <i class="fa-solid fa-chevron-right addr-select-arrow"></i>
        </div>

        <div class="addr-field addr-field--select">
          <select id="addrWardSelect" disabled>
            <option value="">Chọn phường/xã</option>
          </select>
          <input type="hidden" name="ward" id="addrWardInput"/>
          <label>Phường/Xã <span class="req">*</span></label>
          <i class="fa-solid fa-chevron-right addr-select-arrow"></i>
        </div>

        <div class="addr-field">
          <input type="text" id="addrStreet" name="streetAddress" placeholder=" " required/>
          <label>Số nhà, tên đường <span class="req">*</span></label>
        </div>

        <div class="addr-default-row">
          <span>Đặt làm địa chỉ mặc định</span>
          <button type="button" class="addr-toggle" id="addrDefaultToggle" aria-pressed="false"></button>
          <input type="hidden" name="isDefault" id="addrIsDefault" value="false"/>
        </div>

        <div class="addr-form-error" id="addrFormError" style="display:none;"></div>

        <button type="submit" class="addr-submit-btn">
          Xác nhận địa chỉ nhận hàng mới
        </button>
      </form>
    </div>

  </div>
</div>

<div class="cart-confirm-backdrop" id="cartConfirmBackdrop" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="cartConfirmTitle">
    <div class="cart-confirm" role="document">
        <div class="cart-confirm__header">
            <span class="cart-confirm__icon" aria-hidden="true">
                <i class="fa-solid fa-triangle-exclamation"></i>
            </span>
            <h2 class="cart-confirm__title" id="cartConfirmTitle">Xác nhận xóa sản phẩm</h2>
            <button type="button" class="cart-confirm__close" data-cart-confirm-cancel aria-label="Đóng">&times;</button>
        </div>
        <div class="cart-confirm__body">
            <p class="cart-confirm__message" id="cartConfirmMessage">Bạn có chắc muốn xóa sản phẩm này khỏi giỏ hàng?</p>
            <div class="cart-confirm__product" id="cartConfirmProduct" hidden>
                <div class="cart-confirm__thumb">
                    <img id="cartConfirmThumb" src="" alt=""/>
                </div>
                <div class="cart-confirm__product-name" id="cartConfirmProductName"></div>
            </div>
        </div>
        <div class="cart-confirm__footer">
            <button type="button" class="cart-confirm__btn cart-confirm__btn--ghost" data-cart-confirm-cancel>
                <i class="fa-solid fa-xmark" aria-hidden="true"></i>
                <span>Hủy</span>
            </button>
            <button type="button" class="cart-confirm__btn cart-confirm__btn--danger" id="cartConfirmOk">
                <i class="fa-solid fa-trash" aria-hidden="true"></i>
                <span id="cartConfirmOkLabel">Xóa</span>
            </button>
        </div>
    </div>
</div>

<script>
    (function () {
        var ctx = "${pageContext.request.contextPath}";
        var checkoutLinks = function () {
            return Array.prototype.slice.call(document.querySelectorAll(".js-go-checkout"));
        };

        function getReceiveType() {
            var el = document.querySelector('input[name="cartDeliveryPreview"]:checked');
            var v = el ? el.value : "home";
            return v === "pickup" ? "pickup" : "delivery";
        }

        function buildCheckoutUrl() {
            return ctx + "/thanh-toan?receive_type=" + encodeURIComponent(getReceiveType());
        }

        function syncCheckoutHrefs() {
            var url = buildCheckoutUrl();
            checkoutLinks().forEach(function (a) {
                a.setAttribute("href", url);
            });
        }

        function fmtVnd(n) {
            try { return new Intl.NumberFormat("vi-VN").format(n) + "₫"; }
            catch (e) { return String(n) + "₫"; }
        }

        function postCart(action, id, quantity) {
            var body = "action=" + encodeURIComponent(action) + "&format=json";
            if (id != null) body += "&id=" + encodeURIComponent(id);
            if (quantity != null) body += "&quantity=" + encodeURIComponent(quantity);
            return fetch(ctx + "/cart", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "Accept": "application/json",
                    "X-Requested-With": "XMLHttpRequest"
                },
                body: body
            }).then(function (res) {
                return res.json().then(function (data) { return data; })
                    .catch(function () { return null; });
            });
        }

        function getRowMax(row) {
            if (!row) return 99;
            var m = parseInt(row.getAttribute("data-max"), 10);
            if (Number.isFinite(m) && m > 0) return m;
            return 99;
        }

        function clampQty(n, max) {
            var top = Number.isFinite(max) && max > 0 ? max : 99;
            if (!Number.isFinite(n)) return 1;
            if (n < 1) return 1;
            if (n > top) return top;
            return n;
        }

        function getRowStock(row) {
            if (!row) return Infinity;
            var s = parseInt(row.getAttribute("data-stock"), 10);
            return Number.isFinite(s) && s >= 0 ? s : Infinity;
        }

        function buildLimitNote(row) {
            var max = getRowMax(row);
            var stock = getRowStock(row);
            // MAX_PER_ITEM phía server = 99 → dùng cùng ngưỡng
            if (Number.isFinite(stock) && stock < 99) {
                return "Kho chỉ còn " + stock + " sản phẩm.";
            }
            return "Mỗi đơn chỉ mua tối đa " + max + " sản phẩm cùng loại.";
        }

        function maybeWarnCapped(row, targetQty, actualQty) {
            if (targetQty <= actualQty) return;
            var nameEl = row ? row.querySelector(".pname") : null;
            var imgEl = row ? row.querySelector(".pimg") : null;
            var name = nameEl ? (nameEl.textContent || "").trim() : "Sản phẩm";
            var img = imgEl ? imgEl.getAttribute("src") : "";
            if (typeof window.showCartToastWarning === "function") {
                window.showCartToastWarning({
                    title: "Đã đạt số lượng tối đa",
                    name: name,
                    img: img,
                    note: buildLimitNote(row),
                    hideFooter: true
                });
            }
        }

        function applyServerResult(row, ctrl, data) {
            if (!data) return;
            // Cập nhật badge tổng
            if (data.totalQuantity != null && typeof window.updateCartBadge === "function") {
                window.updateCartBadge(data.totalQuantity);
            }
            // Server có thể clamp/out_of_stock — đồng bộ UI với server
            if (data.status === "capped" && data.quantity != null) {
                var input = ctrl ? ctrl.querySelector(".qty-input") : null;
                if (input) input.value = String(data.quantity);
                if (ctrl) { updateRowUI(ctrl); }
                recalcSummary();
                if (typeof window.showCartToastWarning === "function") {
                    window.showCartToastWarning({
                        title: "Đã đạt số lượng tối đa",
                        name: (row && row.querySelector(".pname")) ? row.querySelector(".pname").textContent.trim() : "Sản phẩm",
                        img: (row && row.querySelector(".pimg")) ? row.querySelector(".pimg").getAttribute("src") : "",
                        note: data.message || ("Chỉ có thể mua tối đa " + (data.maxPerItem || "") + " sản phẩm này."),
                        hideFooter: true
                    });
                }
            } else if (data.status === "out_of_stock") {
                if (row) row.remove();
                recalcSummary();
                if (typeof window.showCartToastWarning === "function") {
                    window.showCartToastWarning({
                        title: "Sản phẩm tạm hết hàng",
                        name: "Sản phẩm đã được xóa khỏi giỏ.",
                        hideFooter: true
                    });
                }
                reloadIfCartEmpty();
            }
        }

        function parseUnit(row) {
            var v = row ? row.getAttribute("data-unit") : null;
            var x = v != null ? parseFloat(v) : NaN;
            return Number.isFinite(x) ? x : 0;
        }

        function parseOriginalUnit(row) {
            var v = row ? row.getAttribute("data-original-unit") : null;
            var x = v != null ? parseFloat(v) : NaN;
            return Number.isFinite(x) ? x : 0;
        }

        function updateRowUI(ctrl) {
            var row = ctrl.closest(".cart-item");
            var unit = parseUnit(row);
            var origU = parseOriginalUnit(row);
            var input = ctrl.querySelector(".qty-input");
            var rowMax = getRowMax(row);
            var qty = clampQty(parseInt(input.value, 10), rowMax);
            input.value = String(qty);
            // Hiển thị nút + mờ khi đạt max
            var plusBtn = ctrl.querySelector(".qty-plus");
            if (plusBtn) {
                if (qty >= rowMax) plusBtn.setAttribute("disabled", "disabled");
                else plusBtn.removeAttribute("disabled");
            }

            var lineTotal = unit * qty;
            var lineTotalWrap = row ? row.querySelector(".line-total") : null;
            if (lineTotalWrap) {
                lineTotalWrap.setAttribute("data-total", String(lineTotal));
                var amountEl = lineTotalWrap.querySelector(".line-total-amount");
                if (amountEl) amountEl.textContent = fmtVnd(Math.round(lineTotal));
                var oldEl = lineTotalWrap.querySelector(".cart-line-old");
                if (oldEl && origU > 0 && origU > unit) {
                    oldEl.textContent = fmtVnd(Math.round(origU * qty));
                }
            }
        }

        function reloadIfCartEmpty() {
            if (document.querySelectorAll(".cart-item").length === 0) {
                window.location.reload();
            }
        }

        function recalcSummary() {
            var totalQty = 0;
            var totalAmount = 0;
            document.querySelectorAll(".cart-item").forEach(function (row) {
                var qtyInput = row.querySelector(".qty-input");
                var lineTotalEl = row.querySelector(".line-total");
                var qty = qtyInput ? parseInt(qtyInput.value, 10) : 0;
                var lineTotal = lineTotalEl ? parseFloat(lineTotalEl.getAttribute("data-total") || "0") : 0;
                if (Number.isFinite(qty)) totalQty += qty;
                if (Number.isFinite(lineTotal)) totalAmount += lineTotal;
            });
            var qtyEl = document.getElementById("cartTotalQty");
            var amountEl = document.getElementById("cartTotalAmount");
            var merchEl = document.getElementById("cartMerchandiseTotal");
            if (qtyEl) qtyEl.textContent = String(totalQty);
            if (amountEl) {
                amountEl.textContent = fmtVnd(Math.round(totalAmount));
                amountEl.setAttribute("data-amount", String(totalAmount));
            }
            if (merchEl) {
                merchEl.textContent = fmtVnd(Math.round(totalAmount));
                merchEl.setAttribute("data-amount", String(totalAmount));
            }
        }

        // ====== Hộp thoại xác nhận xóa ======
        var confirmBackdrop = document.getElementById("cartConfirmBackdrop");
        var confirmTitle = document.getElementById("cartConfirmTitle");
        var confirmMessage = document.getElementById("cartConfirmMessage");
        var confirmProduct = document.getElementById("cartConfirmProduct");
        var confirmThumb = document.getElementById("cartConfirmThumb");
        var confirmProductName = document.getElementById("cartConfirmProductName");
        var confirmOkBtn = document.getElementById("cartConfirmOk");
        var confirmOkLabel = document.getElementById("cartConfirmOkLabel");
        var confirmState = { onConfirm: null, lastFocus: null };

        function openConfirm(opts) {
            opts = opts || {};
            confirmTitle.textContent = opts.title || "Xác nhận xóa sản phẩm";
            confirmMessage.textContent = opts.message || "Bạn có chắc muốn xóa sản phẩm này khỏi giỏ hàng?";
            if (opts.productName) {
                confirmProductName.textContent = opts.productName;
                if (opts.productImg) {
                    confirmThumb.setAttribute("src", opts.productImg);
                    confirmThumb.setAttribute("alt", opts.productName);
                } else {
                    confirmThumb.removeAttribute("src");
                    confirmThumb.setAttribute("alt", "");
                }
                confirmProduct.hidden = false;
            } else {
                confirmProduct.hidden = true;
            }
            if (confirmOkLabel) confirmOkLabel.textContent = opts.okText || "Xóa";
            confirmState.onConfirm = typeof opts.onConfirm === "function" ? opts.onConfirm : null;
            confirmState.lastFocus = document.activeElement;
            confirmBackdrop.classList.add("is-open");
            confirmBackdrop.setAttribute("aria-hidden", "false");
            setTimeout(function () { confirmOkBtn.focus(); }, 30);
        }

        function closeConfirm() {
            confirmBackdrop.classList.remove("is-open");
            confirmBackdrop.setAttribute("aria-hidden", "true");
            confirmState.onConfirm = null;
            if (confirmState.lastFocus && typeof confirmState.lastFocus.focus === "function") {
                try { confirmState.lastFocus.focus(); } catch (_) {}
            }
            confirmState.lastFocus = null;
        }

        confirmBackdrop.addEventListener("click", function (e) {
            if (e.target === confirmBackdrop) closeConfirm();
            var cancel = e.target.closest ? e.target.closest("[data-cart-confirm-cancel]") : null;
            if (cancel) closeConfirm();
        });

        confirmOkBtn.addEventListener("click", function () {
            var cb = confirmState.onConfirm;
            closeConfirm();
            if (typeof cb === "function") cb();
        });

        document.addEventListener("keydown", function (e) {
            if (!confirmBackdrop.classList.contains("is-open")) return;
            if (e.key === "Escape") {
                e.preventDefault();
                closeConfirm();
            } else if (e.key === "Enter") {
                e.preventDefault();
                confirmOkBtn.click();
            }
        });

        function removeItemByPid(pid, row) {
            if (row) row.remove();
            recalcSummary();
            postCart("remove", pid, null)
                .then(function (data) {
                    if (data && data.totalQuantity != null && typeof window.updateCartBadge === "function") {
                        window.updateCartBadge(data.totalQuantity);
                    }
                })
                .catch(function () {});
            reloadIfCartEmpty();
        }

        function getRowProductInfo(row) {
            var nameEl = row ? row.querySelector(".pname") : null;
            var imgEl = row ? row.querySelector(".pimg") : null;
            return {
                name: nameEl ? (nameEl.textContent || "").trim() : "",
                img: imgEl ? imgEl.getAttribute("src") : ""
            };
        }

        document.querySelectorAll(".qty-ctrl").forEach(function (ctrl) { updateRowUI(ctrl); });
        recalcSummary();
        syncCheckoutHrefs();

        document.addEventListener("click", function (e) {
            var inc = e.target && e.target.closest ? e.target.closest(".qty-plus") : null;
            var trim = e.target && e.target.closest ? e.target.closest(".qty-trash") : null;
            var ctrl = (inc || trim) ? (inc || trim).closest(".qty-ctrl") : null;
            if (!ctrl) return;
            var row = ctrl.closest(".cart-item");
            var rowMax = getRowMax(row);
            var input = ctrl.querySelector(".qty-input");
            var current = clampQty(parseInt(input.value, 10), rowMax);
            var pid = ctrl.getAttribute("data-pid");

            if (inc) {
                if (current >= rowMax) {
                    maybeWarnCapped(row, current + 1, current);
                    return;
                }
                var nextQty = clampQty(current + 1, rowMax);
                input.value = String(nextQty);
                updateRowUI(ctrl);
                recalcSummary();
                postCart("update", pid, nextQty)
                    .then(function (data) { applyServerResult(row, ctrl, data); })
                    .catch(function () {});
                return;
            }

            if (trim) {
                if (current <= 1) {
                    var info = getRowProductInfo(row);
                    openConfirm({
                        title: "Xác nhận xóa sản phẩm",
                        message: "Bạn có chắc muốn xóa sản phẩm này khỏi giỏ hàng?",
                        productName: info.name,
                        productImg: info.img,
                        okText: "Xóa",
                        onConfirm: function () {
                            removeItemByPid(pid, row);
                        }
                    });
                } else {
                    var decQty = clampQty(current - 1, rowMax);
                    input.value = String(decQty);
                    updateRowUI(ctrl);
                    recalcSummary();
                    postCart("update", pid, decQty)
                        .then(function (data) { applyServerResult(row, ctrl, data); })
                        .catch(function () {});
                }
            }
        });

        document.addEventListener("change", function (e) {
            var input = e.target && e.target.classList && e.target.classList.contains("qty-input") ? e.target : null;
            if (!input) return;
            var ctrl = input.closest(".qty-ctrl");
            if (!ctrl) return;
            var row = ctrl.closest(".cart-item");
            var rowMax = getRowMax(row);
            var requested = parseInt(input.value, 10);
            var clamped = clampQty(requested, rowMax);
            if (Number.isFinite(requested) && requested > clamped) {
                maybeWarnCapped(row, requested, clamped);
            }
            input.value = String(clamped);
            updateRowUI(ctrl);
            recalcSummary();
            postCart("update", ctrl.getAttribute("data-pid"), clamped)
                .then(function (data) { applyServerResult(row, ctrl, data); })
                .catch(function () {});
        });

        document.addEventListener("change", function (e) {
            var radio = e.target && e.target.name === "cartDeliveryPreview" ? e.target : null;
            if (!radio) return;
            syncCheckoutHrefs();
        });

        document.addEventListener("click", function (e) {
            var rm = e.target && e.target.closest ? e.target.closest(".cart-item__remove-txt") : null;
            if (!rm) return;
            e.preventDefault();
            var pid = rm.getAttribute("data-remove");
            var row = rm.closest(".cart-item");
            var info = getRowProductInfo(row);
            openConfirm({
                title: "Xác nhận xóa sản phẩm",
                message: "Bạn có chắc muốn xóa sản phẩm này khỏi giỏ hàng?",
                productName: info.name,
                productImg: info.img,
                okText: "Xóa",
                onConfirm: function () {
                    removeItemByPid(pid, row);
                }
            });
        });

        // Xác nhận khi bấm "Xóa tất cả sản phẩm"
        var clearAllForm = document.getElementById("cartClearAllForm");
        if (clearAllForm) {
            clearAllForm.addEventListener("submit", function (e) {
                if (clearAllForm.__confirmed) return;
                e.preventDefault();
                openConfirm({
                    title: "Xóa tất cả sản phẩm",
                    message: "Bạn có chắc muốn xóa toàn bộ sản phẩm trong giỏ hàng? Hành động này không thể hoàn tác.",
                    okText: "Xóa tất cả",
                    onConfirm: function () {
                        clearAllForm.__confirmed = true;
                        clearAllForm.submit();
                    }
                });
            });
        }
    })();
</script>

<script>
/* ===== MODAL ĐỊA CHỈ NHẬN HÀNG ===== */
(function () {
    var ctx = "${pageContext.request.contextPath}";
    var backdrop  = document.getElementById("addrModalBackdrop");
    var btnOpen   = document.getElementById("btnOpenAddrModal");
    var btnClose  = document.getElementById("addrModalClose");
    var addrList  = document.getElementById("addrList");
    var addBtn    = document.getElementById("addrAddBtn");
    var formWrap  = document.getElementById("addrFormWrap");
    var form      = document.getElementById("addrNewForm");
    var errBox    = document.getElementById("addrFormError");
    var toggle    = document.getElementById("addrDefaultToggle");
    var isDefaultInput = document.getElementById("addrIsDefault");

    var provinceSelect  = document.getElementById("addrProvinceSelect");
    var districtSelect  = document.getElementById("addrDistrictSelect");
    var wardSelect      = document.getElementById("addrWardSelect");
    var provinceInput   = document.getElementById("addrProvinceInput");
    var districtInput   = document.getElementById("addrDistrictInput");
    var wardInput       = document.getElementById("addrWardInput");

    var API = "https://provinces.open-api.vn/api/";
    var districtCache = {}, wardCache = {};
    var provincesLoaded = false;

    // ── Open / Close ──────────────────────────────────────────────────────────
    if (btnOpen) btnOpen.addEventListener("click", openModal);
    if (btnClose) btnClose.addEventListener("click", closeModal);
    backdrop.addEventListener("click", function (e) { if (e.target === backdrop) closeModal(); });
    document.addEventListener("keydown", function (e) {
        if (e.key === "Escape" && backdrop.classList.contains("is-open")) closeModal();
    });

    function openModal() {
        backdrop.classList.add("is-open");
        backdrop.setAttribute("aria-hidden", "false");
        formWrap.style.display = "none";
        loadAddresses();
    }

    function closeModal() {
        backdrop.classList.remove("is-open");
        backdrop.setAttribute("aria-hidden", "true");
    }

    // ── Load danh sách địa chỉ ───────────────────────────────────────────────
    function loadAddresses() {
        addrList.innerHTML = '<p style="padding:16px;color:#888;text-align:center;">Đang tải...</p>';
        fetch(ctx + "/cart/address")
            .then(function (r) { return r.json(); })
            .then(function (data) { renderAddressList(data); })
            .catch(function () {
                addrList.innerHTML = '<p style="padding:16px;color:#e91e63;">Không thể tải địa chỉ.</p>';
            });
    }

    function renderAddressList(addresses) {
        if (!addresses || addresses.length === 0) {
            addrList.innerHTML = '<p class="addr-list-empty">Bạn chưa có địa chỉ nào. Thêm địa chỉ mới bên dưới.</p>';
            return;
        }
        var html = "";
        addresses.forEach(function (a) {
            var fullAddr = a.streetAddress + ", " + a.ward + ", " + a.district + ", " + a.province;
            html += '<div class="addr-list-item' + (a.isDefault ? " is-default" : "") + '" data-id="' + a.id + '">';
            html += '<div class="addr-list-radio"><span class="addr-list-dot' + (a.isDefault ? " checked" : "") + '"></span></div>';
            html += '<div class="addr-list-info">';
            html += '<div class="addr-list-name-row"><strong>' + esc(a.receiverName) + '</strong><span class="addr-list-phone">' + esc(a.phoneNumber) + '</span></div>';
            html += '<p class="addr-list-addr">' + esc(fullAddr) + '</p>';
            if (a.isDefault) html += '<span class="addr-list-default-chip">Địa chỉ mặc định</span>';
            html += '</div></div>';
        });
        addrList.innerHTML = html;

        // Click chọn địa chỉ
        addrList.querySelectorAll(".addr-list-item").forEach(function (item) {
            item.addEventListener("click", function () {
                var id = item.getAttribute("data-id");
                selectAddress(id, addresses);
            });
        });
    }

    function selectAddress(id, addresses) {
        // Gọi API đặt mặc định
        var body = "action=make-default&addressId=" + encodeURIComponent(id);
        fetch(ctx + "/cart/address", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: body
        })
        .then(function (r) { return r.json(); })
        .then(function (data) {
            if (data.success) {
                // Cập nhật UI thông tin nhận hàng
                var selected = addresses.find(function (a) { return String(a.id) === String(id); });
                if (selected) updateRecipientUI(selected);
                closeModal();
            }
        })
        .catch(function () {});
    }

    function updateRecipientUI(addr) {
        var nameEl  = document.getElementById("recipientName");
        var phoneEl = document.getElementById("recipientPhone");
        var addrEl  = document.getElementById("recipientAddr");
        if (nameEl)  nameEl.textContent  = addr.receiverName;
        if (phoneEl) phoneEl.textContent = addr.phoneNumber;
        if (addrEl)  addrEl.textContent  = addr.streetAddress + ", " + addr.ward + ", " + addr.district + ", " + addr.province;
    }

    // ── Nút thêm địa chỉ mới ─────────────────────────────────────────────────
    if (addBtn) addBtn.addEventListener("click", function () {
        formWrap.style.display = "block";
        addBtn.style.display = "none";
        if (!provincesLoaded) loadProvinces();
        formWrap.scrollIntoView({ behavior: "smooth", block: "start" });
    });

    // ── Toggle mặc định ───────────────────────────────────────────────────────
    if (toggle) toggle.addEventListener("click", function () {
        var isOn = toggle.classList.toggle("is-on");
        toggle.setAttribute("aria-pressed", String(isOn));
        isDefaultInput.value = isOn ? "true" : "false";
    });

    // ── Submit form thêm địa chỉ ─────────────────────────────────────────────
    if (form) form.addEventListener("submit", function (e) {
        e.preventDefault();
        errBox.style.display = "none";

        var fullName = form.fullName.value.trim();
        var phone    = form.phone.value.trim();
        var province = provinceInput.value.trim();
        var district = districtInput.value.trim();
        var ward     = wardInput.value.trim();
        var street   = form.streetAddress.value.trim();
        var isDef    = isDefaultInput.value;

        if (!fullName || !phone || !province || !district || !ward || !street) {
            showError("Vui lòng nhập đầy đủ thông tin bắt buộc.");
            return;
        }

        var body = "fullName=" + enc(fullName)
            + "&phone=" + enc(phone)
            + "&province=" + enc(province)
            + "&district=" + enc(district)
            + "&ward=" + enc(ward)
            + "&streetAddress=" + enc(street)
            + "&isDefault=" + enc(isDef);

        fetch(ctx + "/cart/address", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: body
        })
        .then(function (r) { return r.json(); })
        .then(function (data) {
            if (data.success) {
                form.reset();
                resetSelects();
                toggle.classList.remove("is-on");
                isDefaultInput.value = "false";
                formWrap.style.display = "none";
                addBtn.style.display = "";
                renderAddressList(data.addresses);
                // Nếu đặt mặc định → cập nhật UI
                if (isDef === "true" && data.addresses) {
                    var def = data.addresses.find(function (a) { return a.isDefault; });
                    if (def) updateRecipientUI(def);
                }
            } else {
                showError(data.message || "Không thể lưu địa chỉ.");
            }
        })
        .catch(function () { showError("Lỗi kết nối. Vui lòng thử lại."); });
    });

    function showError(msg) {
        errBox.textContent = msg;
        errBox.style.display = "block";
    }

    // ── Provinces API ─────────────────────────────────────────────────────────
    function loadProvinces() {
        fetch(API + "?depth=1")
            .then(function (r) { return r.json(); })
            .then(function (data) {
                provincesLoaded = true;
                fillSelect(provinceSelect, data, "Chọn tỉnh/thành");
            })
            .catch(function () {});
    }

    provinceSelect.addEventListener("change", function () {
        provinceInput.value = getSelectedText(provinceSelect);
        districtInput.value = "";
        wardInput.value = "";
        fillSelect(districtSelect, [], "Chọn quận/huyện");
        fillSelect(wardSelect, [], "Chọn phường/xã");
        districtSelect.disabled = true;
        wardSelect.disabled = true;
        if (!provinceSelect.value) return;
        var code = provinceSelect.value;
        if (districtCache[code]) {
            fillSelect(districtSelect, districtCache[code], "Chọn quận/huyện");
            districtSelect.disabled = false;
        } else {
            fetch(API + "p/" + code + "?depth=2")
                .then(function (r) { return r.json(); })
                .then(function (d) {
                    districtCache[code] = d.districts || [];
                    fillSelect(districtSelect, districtCache[code], "Chọn quận/huyện");
                    districtSelect.disabled = false;
                });
        }
    });

    districtSelect.addEventListener("change", function () {
        districtInput.value = getSelectedText(districtSelect);
        wardInput.value = "";
        fillSelect(wardSelect, [], "Chọn phường/xã");
        wardSelect.disabled = true;
        if (!districtSelect.value) return;
        var code = districtSelect.value;
        if (wardCache[code]) {
            fillSelect(wardSelect, wardCache[code], "Chọn phường/xã");
            wardSelect.disabled = false;
        } else {
            fetch(API + "d/" + code + "?depth=2")
                .then(function (r) { return r.json(); })
                .then(function (d) {
                    wardCache[code] = d.wards || [];
                    fillSelect(wardSelect, wardCache[code], "Chọn phường/xã");
                    wardSelect.disabled = false;
                });
        }
    });

    wardSelect.addEventListener("change", function () {
        wardInput.value = getSelectedText(wardSelect);
    });

    function fillSelect(sel, items, placeholder) {
        sel.innerHTML = '<option value="">' + placeholder + '</option>';
        (items || []).forEach(function (item) {
            var opt = document.createElement("option");
            opt.value = item.code;
            opt.textContent = item.name;
            sel.appendChild(opt);
        });
    }

    function getSelectedText(sel) {
        if (!sel.value) return "";
        return sel.options[sel.selectedIndex] ? sel.options[sel.selectedIndex].textContent : "";
    }

    function resetSelects() {
        fillSelect(provinceSelect, [], "Chọn tỉnh/thành");
        fillSelect(districtSelect, [], "Chọn quận/huyện");
        fillSelect(wardSelect, [], "Chọn phường/xã");
        districtSelect.disabled = true;
        wardSelect.disabled = true;
        provinceInput.value = "";
        districtInput.value = "";
        wardInput.value = "";
        provincesLoaded = false;
    }

    function esc(s) { return String(s || "").replace(/&/g,"&amp;").replace(/</g,"&lt;").replace(/>/g,"&gt;").replace(/"/g,"&quot;"); }
    function enc(s) { return encodeURIComponent(s); }
})();
</script>
</body>
</html>
