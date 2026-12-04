<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Thanh toán thành công</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/payment/payment.css"/>
</head>
<body class="pay-page">
<jsp:include page="../header-footer/header.jsp"/>

<main class="pay-wrap">
    <div class="pay-result pay-result--success">
        <div class="pay-result__icon">
            <i class="fa-solid fa-check"></i>
        </div>
        <h1 class="pay-result__title">Thanh toán thành công</h1>
        <p class="pay-result__sub">Cảm ơn bạn! Đơn hàng đã được xác nhận, chúng tôi sẽ xử lý và giao hàng sớm nhất.</p>

        <c:if test="${not empty order}">
            <div class="pay-result__box">
                <div class="pay-result__row"><span>Mã đơn</span><strong>${order.orderCode}</strong></div>
                <c:if test="${not empty payment}">
                    <div class="pay-result__row"><span>Mã giao dịch</span><strong>${payment.transactionId}</strong></div>
                </c:if>
                <div class="pay-result__row"><span>Số tiền</span>
                    <strong><f:formatNumber value="${order.finalAmount}" type="number" pattern="#,##0"/>₫</strong>
                </div>
            </div>
        </c:if>

        <div class="pay-actions">
            <c:if test="${not empty order}">
                <a class="pay-btn pay-btn--primary"
                   href="${pageContext.request.contextPath}/chi-tiet-don-hang?orderId=${order.id}">
                    <i class="fa-solid fa-file-lines"></i> Xem chi tiết đơn
                </a>
            </c:if>
            <a class="pay-btn pay-btn--ghost" href="${pageContext.request.contextPath}/ca-nhan/lich-su-don-hang">
                <i class="fa-solid fa-clock-rotate-left"></i> Lịch sử đơn hàng
            </a>
            <a class="pay-btn pay-btn--ghost" href="${pageContext.request.contextPath}/trang-chu">
                <i class="fa-solid fa-bag-shopping"></i> Tiếp tục mua sắm
            </a>
        </div>
    </div>
</main>

<jsp:include page="../header-footer/footer.jsp"/>
</body>
</html>
