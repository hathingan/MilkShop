<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Chi tiết đơn hàng</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/order/order-detail.css?v=20260602-tracking-finetune"/>
</head>
<body>
<jsp:include page="../header-footer/header.jsp"/>

<main class="order-page">
    <div class="container">
        <div class="card">
            <div class="card-header">
                <span>Chi tiết đơn hàng</span>
                <div class="card-header-actions">
                    <c:if test="${order.status == 'pending'}">
                        <button id="cancelOrderBtn" type="button" class="btn-cancel-order">
                            <i class="fa-solid fa-xmark"></i> Hủy đơn hàng
                        </button>
                    </c:if>
                    <a class="back-link" href="${pageContext.request.contextPath}/ca-nhan/lich-su-don-hang">Quay lại lịch sử</a>
                </div>
            </div>

            <c:if test="${not empty errorMessage}">
                <div class="error"><c:out value="${errorMessage}"/></div>
            </c:if>

            <c:if test="${not empty order}">
            <div class="content">

                <%-- Banner thanh toán ngay (cho đơn VNPay/CK chưa thanh toán) --%>
                <c:if test="${order.status == 'confirmed' && (order.paymentMethod == 'bank' || order.paymentMethod == 'vnpay') && order.paymentStatus != 'completed'}">
                    <div class="pay-now-banner">
                        <div class="pay-now-banner__icon">
                            <i class="fa-solid fa-credit-card"></i>
                        </div>
                        <div class="pay-now-banner__text">
                            <div class="pay-now-banner__title">Bạn có thể thanh toán đơn hàng</div>
                            <div class="pay-now-banner__sub">Shop đã xác nhận đơn. Bấm để hoàn tất thanh toán.</div>
                        </div>
                        <c:choose>
                            <c:when test="${order.paymentMethod == 'vnpay'}">
                                <a class="pay-now-banner__btn" href="${pageContext.request.contextPath}/thanh-toan/vnpay?orderId=${order.id}">
                                    <span>Thanh toán ngay</span> <i class="fa-solid fa-arrow-right"></i>
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a class="pay-now-banner__btn" href="${pageContext.request.contextPath}/thanh-toan/chuyen-khoan?orderId=${order.id}">
                                    <span>Thanh toán ngay</span> <i class="fa-solid fa-arrow-right"></i>
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:if>

                <%-- Thông tin tổng quan --%>
                <section class="summary-grid">
                    <div class="summary-item">
                        <div class="label">Mã đơn</div>
                        <div class="value"><c:out value="${order.orderCode}"/></div>
                    </div>
                    <div class="summary-item">
                        <div class="label">Trạng thái</div>
                        <div class="value">
                            <c:choose>
                                <c:when test="${order.status == 'pending'}"><span class="badge pending">Chờ xử lý</span></c:when>
                                <c:when test="${order.status == 'confirmed'}"><span class="badge confirmed">Đã xác nhận</span></c:when>
                                <c:when test="${order.status == 'shipping'}"><span class="badge shipping">Đang giao</span></c:when>
                                <c:when test="${order.status == 'delivered'}"><span class="badge delivered">Đã giao</span></c:when>
                                <c:when test="${order.status == 'cancelled'}"><span class="badge cancelled">Đã hủy</span></c:when>
                                <c:otherwise><span class="badge pending"><c:out value="${order.status}"/></span></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <div class="summary-item">
                        <div class="label">Ngày tạo</div>
                        <div class="value"><f:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm"/></div>
                    </div>
                    <div class="summary-item">
                        <div class="label">Hình thức nhận hàng</div>
                        <div class="value">
                            <c:choose>
                                <c:when test="${order.receiveType == 'pickup'}">Nhận tại siêu thị</c:when>
                                <c:otherwise>Giao tận nơi</c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <c:if test="${order.receiveType != 'pickup'}">
                        <div class="summary-item">
                            <div class="label">Phương thức giao hàng</div>
                            <div class="value">
                                <c:choose>
                                    <c:when test="${order.deliveryMethod == 'express'}">Giao nhanh</c:when>
                                    <c:otherwise>Giao tiêu chuẩn</c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </c:if>
                    <div class="summary-item">
                        <div class="label">Phương thức thanh toán</div>
                        <div class="value">
                            <c:choose>
                                <c:when test="${order.paymentMethod == 'cod'}">COD (Thanh toán khi nhận)</c:when>
                                <c:when test="${order.paymentMethod == 'vnpay'}">VNPay</c:when>
                                <c:when test="${order.paymentMethod == 'bank'}">Chuyển khoản</c:when>
                                <c:otherwise><c:out value="${order.paymentMethod}"/></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <c:if test="${order.paymentMethod == 'bank' || order.paymentMethod == 'vnpay'}">
                        <div class="summary-item">
                            <div class="label">Trạng thái thanh toán</div>
                            <div class="value">
                                <c:choose>
                                    <c:when test="${order.paymentStatus == 'completed'}">Đã thanh toán</c:when>
                                    <c:when test="${order.paymentStatus == 'failed'}">Thất bại</c:when>
                                    <c:when test="${order.paymentStatus == 'expired'}">Hết hạn</c:when>
                                    <c:otherwise>Chưa thanh toán</c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </c:if>
                    <c:if test="${not empty order.notes}">
                        <div class="summary-item">
                            <div class="label">Ghi chú</div>
                            <div class="value"><c:out value="${order.notes}"/></div>
                        </div>
                    </c:if>
                </section>

                <%-- Thông tin nhận hàng --%>
                <c:if test="${not empty orderUserInfo}">
                    <section class="customer-box">
                        <h3>Thông tin nhận hàng</h3>
                        <div><strong>Người nhận:</strong> <c:out value="${orderUserInfo.fullName}"/></div>
                        <div><strong>Số điện thoại:</strong> <c:out value="${orderUserInfo.phone}"/></div>
                        <div><strong>Địa chỉ:</strong> <c:out value="${orderUserInfo.address}"/></div>
                    </section>
                </c:if>

                <%-- Danh sách sản phẩm --%>
                <section class="items-box">
                    <h3>Sản phẩm</h3>
                    <table>
                        <thead>
                        <tr>
                            <th>Sản phẩm</th>
                            <th>Đơn giá</th>
                            <th>Số lượng</th>
                            <th>Tạm tính</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${orderProducts}">
                            <tr>
                                <td>
                                    <div class="product-cell">
                                        <c:choose>
                                            <c:when test="${not empty p.thumbnailUrl}">
                                                <img class="product-thumb" src="${p.thumbnailUrl}" alt="${p.productName}"/>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="product-thumb placeholder">N/A</div>
                                            </c:otherwise>
                                        </c:choose>
                                        <div class="product-name"><c:out value="${p.productName}"/></div>
                                    </div>
                                </td>
                                <td><f:formatNumber value="${p.unitPrice}" type="number" pattern="#,##0"/>₫</td>
                                <td>${p.quantity}</td>
                                <td><f:formatNumber value="${p.subtotal}" type="number" pattern="#,##0"/>₫</td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty orderProducts}">
                            <tr><td colspan="4" class="no-item">Không có sản phẩm</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </section>

                <%-- Theo dõi giao hàng --%>
                <c:set var="tracking" value="${shipmentTimeline}"/>
                <section class="tracking-box" data-testid="customer-tracking-section">
                    <div class="tracking-box__head">
                        <h3>Theo dõi giao hàng</h3>
                        <c:if test="${tracking.hasTracking}">
                            <span class="tracking-status tracking-status--${tracking.progressStep}">
                                <c:out value="${tracking.currentDisplayStatus}"/>
                            </span>
                        </c:if>
                    </div>

                    <c:choose>
                        <c:when test="${empty tracking || (empty tracking.shipment && empty tracking.events)}">
                            <div class="tracking-empty" data-testid="customer-tracking-empty">
                                Chưa có thông tin giao hàng
                            </div>
                        </c:when>
                        <c:otherwise>
                            <c:if test="${not empty tracking.shipment}">
                                <div class="tracking-summary">
                                    <div>
                                        <span class="tracking-summary__label">
                                            <c:choose>
                                                <c:when test="${tracking.pickupOrder}">Hình thức nhận hàng</c:when>
                                                <c:otherwise>Đơn vị vận chuyển</c:otherwise>
                                            </c:choose>
                                        </span>
                                        <strong><c:out value="${tracking.shipment.carrierName}"/></strong>
                                    </div>
                                    <c:if test="${not empty tracking.shipment.trackingCode}">
                                        <div class="tracking-code">
                                            <span class="tracking-summary__label">Mã vận đơn</span>
                                            <strong><c:out value="${tracking.shipment.trackingCode}"/></strong>
                                        </div>
                                    </c:if>
                                </div>
                            </c:if>

                            <c:choose>
                                <c:when test="${empty tracking.events}">
                                    <div class="tracking-empty" data-testid="customer-tracking-empty-events">
                                        Chưa có mốc timeline giao hàng
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <ol class="tracking-timeline" data-testid="customer-tracking-timeline-list">
                                        <c:forEach var="ev" items="${tracking.events}" varStatus="st">
                                            <li class="tracking-timeline-item ${st.last ? 'tracking-timeline-item--current' : ''}">
                                                <div class="tracking-timeline-item__time">
                                                    <c:if test="${not empty ev.eventTime}">
                                                        <span><f:formatDate value="${ev.eventTime}" pattern="dd/MM"/></span>
                                                        <strong><f:formatDate value="${ev.eventTime}" pattern="HH:mm"/></strong>
                                                    </c:if>
                                                </div>
                                                <div class="tracking-timeline-item__dot"></div>
                                                <div class="tracking-timeline-item__body">
                                                    <div class="tracking-timeline-item__message">
                                                        <c:out value="${ev.eventMessage}"/>
                                                    </div>
                                                    <div class="tracking-timeline-item__meta">
                                                        <c:if test="${not empty ev.eventLocation}">
                                                            <span><c:out value="${ev.eventLocation}"/></span>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </li>
                                        </c:forEach>
                                    </ol>
                                </c:otherwise>
                            </c:choose>
                        </c:otherwise>
                    </c:choose>
                </section>

                <%-- Tổng tiền --%>
                <section class="total-box">
                    <div><span>Tổng sản phẩm</span><strong><f:formatNumber value="${order.totalAmount}" type="number" pattern="#,##0"/>₫</strong></div>
                    <div><span>Phí vận chuyển</span><strong><f:formatNumber value="${order.shippingFee}" type="number" pattern="#,##0"/>₫</strong></div>
                    <div><span>Giảm giá</span><strong><f:formatNumber value="${order.discountAmount}" type="number" pattern="#,##0"/>₫</strong></div>
                    <div class="final"><span>Thành tiền</span><strong><f:formatNumber value="${order.finalAmount}" type="number" pattern="#,##0"/>₫</strong></div>
                </section>
            </div>
            </c:if>
        </div>
    </div>
</main>

<jsp:include page="../header-footer/footer.jsp"/>

<%-- JS chỉ cho nút Hủy đơn (action, không phải render) --%>
<c:if test="${order.status == 'pending'}">
<script>
(function () {
    var ctx = "${pageContext.request.contextPath}";
    var orderId = "${order.id}";
    var cancelBtn = document.getElementById("cancelOrderBtn");
    if (!cancelBtn) return;

    cancelBtn.addEventListener("click", function () {
        if (!confirm("Bạn có chắc muốn hủy đơn hàng này không?")) return;
        cancelBtn.disabled = true;
        cancelBtn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Đang hủy...';

        fetch(ctx + "/api/orders/" + encodeURIComponent(orderId), { method: "DELETE" })
            .then(function (r) { return r.json(); })
            .then(function (data) {
                if (data.success) {
                    window.location.reload();
                } else {
                    alert(data.message || "Hủy đơn thất bại");
                    cancelBtn.disabled = false;
                    cancelBtn.innerHTML = '<i class="fa-solid fa-xmark"></i> Hủy đơn hàng';
                }
            })
            .catch(function () {
                alert("Lỗi kết nối. Vui lòng thử lại.");
                cancelBtn.disabled = false;
                cancelBtn.innerHTML = '<i class="fa-solid fa-xmark"></i> Hủy đơn hàng';
            });
    });
})();
</script>
</c:if>
</body>
</html>
