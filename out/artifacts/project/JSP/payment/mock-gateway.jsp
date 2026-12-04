<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Cổng thanh toán - ${order.orderCode}</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/payment/payment.css"/>
</head>
<body class="pay-page">
<jsp:include page="../header-footer/header.jsp"/>

<main class="pay-wrap">
    <div class="pay-card pay-card--gateway">
        <div class="pay-card__head pay-card__head--gateway">
            <div class="pay-card__brand">
                <i class="fa-solid fa-wallet"></i>
                <span>Demo Pay</span>
            </div>
            <div class="pay-card__badge pay-card__badge--demo">Demo / Mô phỏng</div>
        </div>

        <div class="pay-card__body">
            <div class="gw-amount">
                <span class="gw-amount__label">Số tiền thanh toán</span>
                <span class="gw-amount__value"><f:formatNumber value="${amount}" type="number" pattern="#,##0"/>₫</span>
            </div>

            <div class="gw-lines">
                <div class="gw-line"><span>Mã giao dịch</span><strong>${order.orderCode}</strong></div>
                <div class="gw-line"><span>Nội dung</span><strong>Thanh toán đơn ${order.orderCode}</strong></div>
                <div class="gw-line"><span>Nhà cung cấp</span><strong>Suabottot</strong></div>
            </div>

            <div class="gw-mock-form">
                <label class="gw-field">
                    <span class="gw-field__label">Số thẻ / ví (demo)</span>
                    <input class="gw-field__input" type="text" value="9704 1988 1234 5678" readonly/>
                </label>
                <div class="gw-field-row">
                    <label class="gw-field">
                        <span class="gw-field__label">Hết hạn</span>
                        <input class="gw-field__input" type="text" value="12/30" readonly/>
                    </label>
                    <label class="gw-field">
                        <span class="gw-field__label">OTP</span>
                        <input class="gw-field__input" type="text" value="123456" readonly/>
                    </label>
                </div>
                <p class="gw-hint">
                    <i class="fa-solid fa-circle-info"></i>
                    Trang này là cổng thanh toán <strong>mô phỏng</strong> — bấm "Thanh toán" để giả lập thành công.
                </p>
            </div>

            <div class="pay-actions">
                <a class="pay-btn pay-btn--primary"
                   href="${pageContext.request.contextPath}/payment/mock-callback?${paidCallbackQuery}">
                    <i class="fa-solid fa-lock"></i> Thanh toán ngay
                </a>
                <a class="pay-btn pay-btn--ghost"
                   href="${pageContext.request.contextPath}/payment/mock-callback?${cancelCallbackQuery}">
                    <i class="fa-solid fa-xmark"></i> Huỷ
                </a>
            </div>

            <div class="pay-meta">
                Đơn hàng: <strong>${order.orderCode}</strong>
                <span>·</span>
                <a href="${pageContext.request.contextPath}/chi-tiet-don-hang?orderId=${order.id}">Xem chi tiết</a>
            </div>
        </div>
    </div>
</main>

<jsp:include page="../header-footer/footer.jsp"/>
</body>
</html>
