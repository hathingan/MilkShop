<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Chuyển khoản ngân hàng - ${order.orderCode}</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/payment/payment.css"/>
</head>
<body class="pay-page">
<jsp:include page="../header-footer/header.jsp"/>

<main class="pay-wrap">
    <div class="pay-card pay-card--bank">
        <div class="pay-card__head">
            <div class="pay-card__brand">
                <i class="fa-solid fa-building-columns"></i>
                <span>Chuyển khoản ngân hàng</span>
            </div>
            <div class="pay-card__badge pay-card__badge--demo">Demo / Mô phỏng</div>
        </div>

        <div class="pay-card__body">
            <p class="pay-lead">
                Vui lòng quét mã QR hoặc chuyển khoản thủ công theo thông tin bên dưới.
                <strong>Nội dung chuyển khoản bắt buộc</strong> phải chứa mã đơn để chúng tôi đối soát.
            </p>

            <div class="pay-split">
                <div class="pay-qr">
                    <div class="pay-qr__frame">
                        <img src="${qrContent}" alt="QR chuyển khoản"
                             onerror="this.onerror=null;this.src='https://api.qrserver.com/v1/create-qr-code/?size=240x240&data=${order.orderCode}';"/>
                    </div>
                    <p class="pay-qr__hint">Mở app ngân hàng và quét mã để tự điền sẵn số tiền + nội dung.</p>
                </div>

                <div class="pay-info">
                    <div class="pay-info__row">
                        <span class="pay-info__label">Ngân hàng</span>
                        <span class="pay-info__value">${bankName}</span>
                    </div>
                    <div class="pay-info__row">
                        <span class="pay-info__label">Số tài khoản</span>
                        <span class="pay-info__value">
                            <strong id="accNo">${accountNo}</strong>
                            <button type="button" class="pay-copy" data-copy="${accountNo}" title="Sao chép">
                                <i class="fa-regular fa-copy"></i>
                            </button>
                        </span>
                    </div>
                    <div class="pay-info__row">
                        <span class="pay-info__label">Chủ tài khoản</span>
                        <span class="pay-info__value">${accountName}</span>
                    </div>
                    <div class="pay-info__row pay-info__row--hi">
                        <span class="pay-info__label">Số tiền</span>
                        <span class="pay-info__value pay-amount">
                            <strong><f:formatNumber value="${amount}" type="number" pattern="#,##0"/>₫</strong>
                            <button type="button" class="pay-copy" data-copy="${amount}" title="Sao chép">
                                <i class="fa-regular fa-copy"></i>
                            </button>
                        </span>
                    </div>
                    <div class="pay-info__row pay-info__row--hi">
                        <span class="pay-info__label">Nội dung CK</span>
                        <span class="pay-info__value">
                            <strong>${order.orderCode}</strong>
                            <button type="button" class="pay-copy" data-copy="${order.orderCode}" title="Sao chép">
                                <i class="fa-regular fa-copy"></i>
                            </button>
                        </span>
                    </div>
                </div>
            </div>

            <div class="pay-note">
                <i class="fa-solid fa-circle-info"></i>
                <div>
                    Đây là môi trường <strong>mô phỏng</strong>, không có giao dịch ngân hàng thật.
                    Bấm <em>"Tôi đã chuyển khoản"</em> để hệ thống đánh dấu đơn đã thanh toán (demo).
                </div>
            </div>

            <div class="pay-actions">
                <a class="pay-btn pay-btn--primary"
                   href="${pageContext.request.contextPath}/payment/mock-callback?${paidCallbackQuery}">
                    <i class="fa-solid fa-check"></i> Tôi đã chuyển khoản
                </a>
                <a class="pay-btn pay-btn--ghost"
                   href="${pageContext.request.contextPath}/payment/mock-callback?${cancelCallbackQuery}">
                    <i class="fa-solid fa-xmark"></i> Huỷ thanh toán
                </a>
            </div>

            <div class="pay-meta">
                Mã đơn: <strong>${order.orderCode}</strong>
                <span>·</span>
                <a href="${pageContext.request.contextPath}/chi-tiet-don-hang?orderId=${order.id}">Xem chi tiết đơn</a>
            </div>
        </div>
    </div>
</main>

<jsp:include page="../header-footer/footer.jsp"/>

<script>
    (function () {
        document.querySelectorAll('.pay-copy').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var text = btn.getAttribute('data-copy') || '';
                if (navigator.clipboard && navigator.clipboard.writeText) {
                    navigator.clipboard.writeText(text);
                } else {
                    var ta = document.createElement('textarea');
                    ta.value = text;
                    document.body.appendChild(ta); ta.select();
                    try { document.execCommand('copy'); } catch (e) {}
                    document.body.removeChild(ta);
                }
                var old = btn.innerHTML;
                btn.innerHTML = '<i class="fa-solid fa-check"></i>';
                btn.classList.add('is-copied');
                setTimeout(function () {
                    btn.innerHTML = old;
                    btn.classList.remove('is-copied');
                }, 1200);
            });
        });
    })();
</script>
</body>
</html>
