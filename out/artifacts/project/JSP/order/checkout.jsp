<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Thanh toán</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/order/checkout.css"/>
</head>
<body class="checkout-page">
<jsp:include page="../header-footer/header.jsp"/>

<main class="checkout-main">
    <div class="checkout-shell">

        <c:if test="${not empty checkoutError}">
            <div class="ck-alert" role="alert">
                <i class="fa-solid fa-circle-exclamation"></i> ${checkoutError}
            </div>
        </c:if>

        <form class="checkout-form" action="${pageContext.request.contextPath}/thanh-toan" method="post">
            <div class="checkout-grid">

                <%-- ===== CỘT TRÁI ===== --%>
                <div class="checkout-col-main">

                    <%-- CARD 1: Địa chỉ giao hàng --%>
                    <div class="ck-card">
                        <h2 class="ck-card__title">
                            <span class="ck-step">1</span>
                            Địa chỉ giao hàng
                            <a href="${pageContext.request.contextPath}/gio-hang" class="ck-addr-change-link">Thay đổi</a>
                        </h2>

                        <%-- Hidden fields gửi lên server --%>
                        <input type="hidden" name="address"           id="checkoutAddressHidden" value="${checkoutAddress}"/>
                        <input type="hidden" name="receive_type"      value="delivery"/>
                        <input type="hidden" name="selectedAddressId" value="${checkoutAddressId}"/>
                        <input type="hidden" name="phone"             id="checkoutPhoneHidden"   value="${checkoutPhone}"/>
                        <input type="hidden" name="shippingDistrictId" id="shippingDistrictId" value=""/>
                        <input type="hidden" name="shippingWardCode"   id="shippingWardCode"   value=""/>

                        <c:choose>
                            <c:when test="${not empty checkoutAddress}">
                                <%-- Hiển thị thông tin đã chọn dạng read-only --%>
                                <div class="ck-addr-display">
                                    <div class="ck-addr-display__row">
                                        <span class="ck-addr-display__name">
                                            <c:out value="${not empty sessionScope.auth ? sessionScope.auth.full_name : ''}"/>
                                        </span>
                                        <span class="ck-addr-display__phone">
                                            <c:out value="${checkoutPhone}"/>
                                        </span>
                                    </div>
                                    <p class="ck-addr-display__addr">
                                        <i class="fa-solid fa-location-dot"></i>
                                        <c:out value="${checkoutAddress}"/>
                                    </p>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <%-- Chưa có địa chỉ --%>
                                <div class="ck-hint-box">
                                    <i class="fa-solid fa-circle-info"></i>
                                    Bạn chưa có địa chỉ giao hàng.
                                    <a href="${checkoutAddressManageUrl}">Thêm địa chỉ mới</a>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <%-- CARD 2: Phương thức vận chuyển --%>
                    <div class="ck-card">
                        <h2 class="ck-card__title">
                            <span class="ck-step">2</span>
                            Phương thức vận chuyển
                        </h2>

                        <div class="ck-ship-grid">
                            <label class="ck-ship-option ck-ship-option--active">
                                <input type="radio" name="deliveryMethod" value="standard" checked/>
                                <span class="ck-ship-option__radio"></span>
                                <div class="ck-ship-option__body">
                                    <span class="ck-ship-option__name">Giao hàng tiêu chuẩn</span>
                                    <span class="ck-ship-option__days">2–4 ngày</span>
                                    <span class="ck-ship-option__price">Miễn phí</span>
                                </div>
                            </label>
                            <label class="ck-ship-option">
                                <input type="radio" name="deliveryMethod" value="express"/>
                                <span class="ck-ship-option__radio"></span>
                                <div class="ck-ship-option__body">
                                    <span class="ck-ship-option__name">Giao hàng nhanh</span>
                                    <span class="ck-ship-option__days">Trong ngày</span>
                                    <span class="ck-ship-option__price">Tính theo khu vực</span>
                                </div>
                            </label>
                            <label class="ck-ship-option">
                                <input type="radio" name="deliveryMethod" value="pickup"/>
                                <span class="ck-ship-option__radio"></span>
                                <div class="ck-ship-option__body">
                                    <span class="ck-ship-option__name">Nhận tại siêu thị</span>
                                    <span class="ck-ship-option__days">Trong ngày</span>
                                    <span class="ck-ship-option__price">Miễn phí</span>
                                </div>
                            </label>
                        </div>

                        <div class="ck-delivery-track">
                            <span class="ck-track-label"><i class="fa-solid fa-chart-line"></i> Dự kiến giao hàng</span>
                            <div class="ck-track-steps">
                                <span class="ck-track-step ck-track-step--done">
                                    <span class="ck-track-dot"></span>
                                    Đặt tiếp nhận
                                </span>
                                <span class="ck-track-line"></span>
                                <span class="ck-track-step">
                                    <span class="ck-track-dot"></span>
                                    Đang vận chuyển
                                </span>
                                <span class="ck-track-line"></span>
                                <span class="ck-track-step">
                                    <span class="ck-track-dot"></span>
                                    Hoàn thành
                                </span>
                            </div>
                        </div>
                    </div>

                    <%-- CARD 3: Thanh toán --%>
                    <div class="ck-card">
                        <h2 class="ck-card__title">
                            <span class="ck-step">3</span>
                            Thanh toán
                        </h2>

                        <div class="ck-pay-tabs">
                            <label class="ck-pay-tab ck-pay-tab--active">
                                <input type="radio" name="paymentMethod" value="cod" checked/>
                                <i class="fa-solid fa-money-bill-wave"></i> COD (Thanh toán khi nhận)
                            </label>
                            <label class="ck-pay-tab">
                                <input type="radio" name="paymentMethod" value="vnpay"/>
                                <i class="fa-solid fa-qrcode"></i> VNPay QR
                            </label>
                            <label class="ck-pay-tab">
                                <input type="radio" name="paymentMethod" value="bank"/>
                                <i class="fa-solid fa-building-columns"></i> Chuyển khoản
                            </label>
                        </div>

                        <div class="ck-field" style="margin-top:14px;">
                            <label class="ck-field__label" for="notes">Ghi chú đơn hàng (tuỳ chọn)</label>
                            <textarea class="ck-field__input ck-field__textarea" id="notes" name="notes" rows="2"
                                      placeholder="Ví dụ: Giao giờ hành chính, gọi trước khi giao..."></textarea>
                        </div>
                    </div>

                </div>

                <%-- ===== CỘT PHẢI: TÓM TẮT ===== --%>
                <aside class="checkout-col-side">
                    <div class="ck-summary">
                        <h2 class="ck-summary__title">Tóm tắt đơn hàng</h2>

                        <%-- Danh sách sản phẩm --%>
                        <div class="ck-summary__items">
                            <c:forEach var="it" items="${cartItems}">
                                <div class="ck-sum-item">
                                    <div class="ck-sum-item__img-wrap">
                                        <img src="${it.product.img}" alt="${it.product.name}"/>
                                        <span class="ck-sum-item__qty">${it.quantity}</span>
                                    </div>
                                    <div class="ck-sum-item__info">
                                        <p class="ck-sum-item__name"><c:out value="${it.product.name}"/></p>
                                        <c:if test="${not empty it.product.weight}">
                                            <p class="ck-sum-item__variant"><c:out value="${it.product.weight}"/></p>
                                        </c:if>
                                    </div>
                                    <div class="ck-sum-item__price">
                                        <f:formatNumber value="${it.totalPrice}" type="number" pattern="#,##0"/>₫
                                    </div>
                                </div>
                            </c:forEach>
                        </div>

                        <%-- Mã giảm giá --%>
                        <div class="ck-coupon">
                            <input class="ck-coupon__input" type="text" placeholder="Mã giảm giá"
                                   name="couponCode" disabled title="Tính năng đang phát triển"/>
                            <button type="button" class="ck-coupon__btn" disabled>Áp dụng</button>
                        </div>

                        <%-- Tóm tắt tiền --%>
                        <div class="ck-sum-rows">
                            <div class="ck-sum-row">
                                <span>Tạm tính</span>
                                <span><f:formatNumber value="${cartTotalAmount}" type="number" pattern="#,##0"/>₫</span>
                            </div>
                            <div class="ck-sum-row">
                                <span>Phí ship</span>
                                <span id="ckShipFeeDisplay" class="ck-sum-free">Miễn phí</span>
                            </div>
                            <div class="ck-sum-row ck-sum-row--discount">
                                <span>Giảm giá</span>
                                <span>0₫</span>
                            </div>
                        </div>

                        <div class="ck-sum-total">
                            <span>Tổng cộng</span>
                            <span class="ck-sum-total__amount" id="ckTotalDisplay">
                                <f:formatNumber value="${cartTotalAmount}" type="number" pattern="#,##0"/>₫
                            </span>
                        </div>

                        <label class="ck-terms">
                            <input type="checkbox" name="acceptTerms" value="1" required/>
                            <span>Tôi đồng ý với <a href="#" onclick="return false;">điều khoản mua hàng</a></span>
                        </label>

                        <button type="submit" class="ck-order-btn">
                            Đặt hàng &bull;
                            <f:formatNumber value="${cartTotalAmount}" type="number" pattern="#,##0"/>₫
                        </button>

                        <p class="ck-secure-note">
                            <i class="fa-solid fa-lock"></i>
                            Bảo mật SSL 256-bit Encrypted
                        </p>
                    </div>
                </aside>

            </div>
        </form>
    </div>
</main>

<jsp:include page="../header-footer/footer.jsp"/>

<script>
(function () {
    var form = document.querySelector('.checkout-form');
    if (!form) return;
    var ctx = "${pageContext.request.contextPath}";
    var cartTotal = ${cartTotalAmount};
    var currentShipFee = 0;
    var resolvedDistrictId = '';
    var resolvedWardCode = '';
    var shipRequestId = 0; // Counter chống race condition

    // Tab phương thức thanh toán
    var payTabs = form.querySelectorAll('.ck-pay-tab');
    payTabs.forEach(function (tab) {
        tab.addEventListener('click', function () {
            payTabs.forEach(function (t) { t.classList.remove('ck-pay-tab--active'); });
            tab.classList.add('ck-pay-tab--active');
        });
    });

    // Ship option active state + tính phí ship
    var shipOptions = form.querySelectorAll('.ck-ship-option');
    shipOptions.forEach(function (opt) {
        opt.addEventListener('click', function () {
            shipOptions.forEach(function (o) { o.classList.remove('ck-ship-option--active'); });
            opt.classList.add('ck-ship-option--active');
            recalcShipping();
        });
    });

    // Chống double-click nút đặt hàng
    form.addEventListener('submit', function () {
        var btn = form.querySelector('.ck-order-btn');
        if (!btn) return;
        if (btn.disabled) return false;
        btn.disabled = true;
        btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Đang xử lý...';
    });

    // ─── Resolve địa chỉ → mã GHN khi load trang ───
    function resolveAddress() {
        var addrText = "${checkoutAddress}";
        if (!addrText) return;

        // Địa chỉ format: "Số nhà, Phường, Quận, Tỉnh"
        var parts = addrText.split(',').map(function(s) { return s.trim(); });
        // Lấy từ cuối: tỉnh, quận, phường
        var province = parts.length >= 1 ? parts[parts.length - 1] : '';
        var district = parts.length >= 2 ? parts[parts.length - 2] : '';
        var ward = parts.length >= 3 ? parts[parts.length - 3] : '';

        if (!district) return;

        var url = ctx + '/api/shipping/fee?action=resolve'
            + '&province=' + encodeURIComponent(province)
            + '&district=' + encodeURIComponent(district)
            + '&ward=' + encodeURIComponent(ward);

        fetch(url)
            .then(function(r) { return r.json(); })
            .then(function(data) {
                if (data.success) {
                    resolvedDistrictId = String(data.districtId || '');
                    resolvedWardCode = data.wardCode || '';
                    document.getElementById('shippingDistrictId').value = resolvedDistrictId;
                    document.getElementById('shippingWardCode').value = resolvedWardCode;
                    recalcShipping();
                }
            })
            .catch(function() { /* Fallback sẽ được dùng */ });
    }

    // Tính phí ship
    function recalcShipping() {
        var selected = form.querySelector('input[name="deliveryMethod"]:checked');
        var method = selected ? selected.value : 'standard';

        // Giao tiêu chuẩn + Nhận tại siêu thị → luôn miễn phí
        if (method === 'pickup' || method === 'standard') {
            shipRequestId++; // Hủy mọi request đang chờ
            updateShipUI(0, 'Miễn phí');
            return;
        }

        // Giao nhanh → gọi GHN API tính phí
        var districtId = document.getElementById('shippingDistrictId').value;
        var wardCode = document.getElementById('shippingWardCode').value;

        if (!districtId) {
            shipRequestId++;
            updateShipUI(25000, fmtVnd(25000));
            return;
        }

        var shipEl = document.getElementById('ckShipFeeDisplay');
        if (shipEl) shipEl.textContent = 'Đang tính...';

        var myRequestId = ++shipRequestId;
        var url = ctx + '/api/shipping/fee?districtId=' + encodeURIComponent(districtId)
            + '&wardCode=' + encodeURIComponent(wardCode)
            + '&serviceType=1'
            + '&value=' + Math.round(cartTotal);

        fetch(url)
            .then(function (r) { return r.json(); })
            .then(function (data) {
                if (myRequestId !== shipRequestId) return; // Bỏ qua response cũ
                if (data.success && data.fee > 0) {
                    updateShipUI(data.fee, fmtVnd(data.fee));
                } else {
                    updateShipUI(25000, fmtVnd(25000));
                }
            })
            .catch(function () {
                if (myRequestId !== shipRequestId) return;
                updateShipUI(25000, fmtVnd(25000));
            });
    }

    function updateShipUI(fee, label) {
        currentShipFee = fee;
        var shipEl = document.getElementById('ckShipFeeDisplay');
        var totalEl = document.getElementById('ckTotalDisplay');
        var orderBtn = form.querySelector('.ck-order-btn');
        if (shipEl) {
            shipEl.textContent = label;
            shipEl.className = fee > 0 ? '' : 'ck-sum-free';
        }
        var total = Math.round(cartTotal + fee);
        if (totalEl) {
            totalEl.textContent = fmtVnd(total);
        }
        if (orderBtn && !orderBtn.disabled) {
            orderBtn.innerHTML = 'Đặt hàng &bull; ' + fmtVnd(total);
        }
    }

    function fmtVnd(n) {
        try { return new Intl.NumberFormat('vi-VN').format(n) + '₫'; }
        catch (e) { return n + '₫'; }
    }

    // Khởi chạy
    resolveAddress();
})();
</script>
</body>
</html>
