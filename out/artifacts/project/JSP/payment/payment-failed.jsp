<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Thanh toán thất bại</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/payment/payment.css"/>
</head>
<body class="pay-page">
<jsp:include page="../header-footer/header.jsp"/>

<main class="pay-wrap">
    <div class="pay-result pay-result--failed">
        <div class="pay-result__icon">
            <i class="fa-solid fa-xmark"></i>
        </div>
        <h1 class="pay-result__title">Thanh toán chưa thành công</h1>
        <p class="pay-result__sub">
            <c:choose>
                <c:when test="${not empty reason}">${reason}</c:when>
                <c:otherwise>Giao dịch đã bị huỷ hoặc gặp lỗi. Đơn hàng vẫn được giữ, bạn có thể thử thanh toán lại.</c:otherwise>
            </c:choose>
        </p>

        <c:if test="${not empty order}">
            <div class="pay-result__box">
                <div class="pay-result__row"><span>Mã đơn</span><strong>${order.orderCode}</strong></div>
                <div class="pay-result__row"><span>Số tiền</span>
                    <strong><f:formatNumber value="${order.finalAmount}" type="number" pattern="#,##0"/>₫</strong>
                </div>
                <div class="pay-result__row"><span>Phương thức</span><strong>${order.paymentMethod}</strong></div>
            </div>
        </c:if>

        <div class="pay-actions">
            <c:if test="${not empty order}">
                <c:choose>
                    <c:when test="${order.paymentMethod == 'bank'}">
                        <a class="pay-btn pay-btn--primary"
                           href="${pageContext.request.contextPath}/thanh-toan/chuyen-khoan?orderId=${order.id}">
                            <i class="fa-solid fa-rotate"></i> Thử thanh toán lại
                        </a>
                    </c:when>
                    <c:when test="${order.paymentMethod == 'vnpay'}">
                        <a class="pay-btn pay-btn--primary"
                           href="${pageContext.request.contextPath}/thanh-toan/vnpay?orderId=${order.id}">
                            <i class="fa-solid fa-rotate"></i> Thử thanh toán lại
                        </a>
                    </c:when>
                </c:choose>
                <a class="pay-btn pay-btn--ghost"
                   href="${pageContext.request.contextPath}/chi-tiet-don-hang?orderId=${order.id}">
                    <i class="fa-solid fa-file-lines"></i> Xem chi tiết đơn
                </a>
            </c:if>
            <a class="pay-btn pay-btn--ghost" href="${pageContext.request.contextPath}/ca-nhan/lich-su-don-hang">
                <i class="fa-solid fa-clock-rotate-left"></i> Lịch sử đơn hàng
            </a>
        </div>
    </div>
</main>

<jsp:include page="../header-footer/footer.jsp"/>
</body>
</html>
