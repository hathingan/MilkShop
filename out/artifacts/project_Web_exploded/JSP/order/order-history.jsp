<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Lịch sử đơn hàng</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/profile/profile-sidebar.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/order/order-history.css"/>
    <style>
        .pagination {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 6px;
            padding: 20px 0 10px;
        }
        .page-link {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: 36px;
            height: 36px;
            padding: 0 10px;
            border-radius: 8px;
            border: 1px solid #e5e7ef;
            background: #fff;
            color: #374151;
            font-size: 14px;
            font-weight: 500;
            text-decoration: none;
            transition: all 0.15s;
        }
        .page-link:hover {
            background: #fce4ec;
            border-color: #ed1164;
            color: #ed1164;
        }
        .page-link--active {
            background: #ed1164;
            color: #fff;
            border-color: #ed1164;
        }
        .page-link--active:hover {
            background: #d50f5a;
            border-color: #d50f5a;
            color: #fff;
        }
    </style>
</head>
<body>
<jsp:include page="../header-footer/header.jsp"/>

<div class="profile-page">
    <div class="profile-wrapper">
        <jsp:include page="../profile/_sidebar.jsp">
            <jsp:param name="active" value="order"/>
        </jsp:include>

        <section class="order-page">
            <div class="card">
                <div class="card-header">Lịch sử đơn hàng</div>

                <c:choose>
                    <c:when test="${empty orders}">
                        <div class="empty">
                            <div class="empty-title">Bạn chưa có đơn hàng nào</div>
                            <div class="empty-sub">Hãy chọn sản phẩm và đặt đơn, lịch sử sẽ hiển thị tại đây.</div>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                            <tr>
                                <th>Mã đơn</th>
                                <th>Trạng thái</th>
                                <th>Tổng tiền</th>
                                <th>Ngày tạo</th>
                                <th>Hành động</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="o" items="${orders}">
                                <tr>
                                    <td><c:out value="${o.orderCode}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${o.status == 'pending'}">
                                                <span class="badge pending">Chờ xử lý</span>
                                            </c:when>
                                            <c:when test="${o.status == 'confirmed'}">
                                                <span class="badge confirmed">Đã xác nhận</span>
                                            </c:when>
                                            <c:when test="${o.status == 'shipping'}">
                                                <span class="badge shipping">Đang giao</span>
                                            </c:when>
                                            <c:when test="${o.status == 'delivered'}">
                                                <span class="badge delivered">Đã giao</span>
                                            </c:when>
                                            <c:when test="${o.status == 'cancelled'}">
                                                <span class="badge cancelled">Đã hủy</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge pending"><c:out value="${o.status}"/></span>
                                            </c:otherwise>
                                        </c:choose>
                                        <c:set var="trackingSummary" value="${shipmentTimelineByOrderId[o.id]}"/>
                                        <div
                                            class="order-tracking-summary ${empty trackingSummary || !trackingSummary.hasTracking ? 'order-tracking-summary--empty' : ''} order-tracking-summary--${trackingSummary.progressStep}"
                                            data-testid="customer-order-tracking-summary-${o.id}"
                                        >
                                            <c:choose>
                                                <c:when test="${empty trackingSummary || empty trackingSummary.currentDisplayStatus}">
                                                    Chưa có thông tin giao hàng
                                                </c:when>
                                                <c:otherwise>
                                                    <c:out value="${trackingSummary.currentDisplayStatus}"/>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </td>
                                    <td><f:formatNumber value="${o.finalAmount}" type="number" pattern="#,##0"/>₫</td>
                                    <td><f:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                    <td>
                                        <a class="btn" href="${pageContext.request.contextPath}/chi-tiet-don-hang?orderId=${o.id}">Chi tiết</a>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>

                <%-- Phân trang --%>
                <c:if test="${totalPages >= 1}">
                    <div class="pagination">
                        <c:if test="${currentPage > 1}">
                            <a class="page-link" href="${pageContext.request.contextPath}/ca-nhan/lich-su-don-hang?page=${currentPage - 1}">
                                <i class="fa-solid fa-chevron-left"></i>
                            </a>
                        </c:if>

                        <c:forEach begin="1" end="${totalPages}" var="p">
                            <c:choose>
                                <c:when test="${p == currentPage}">
                                    <span class="page-link page-link--active">${p}</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="page-link" href="${pageContext.request.contextPath}/ca-nhan/lich-su-don-hang?page=${p}">${p}</a>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>

                        <c:if test="${currentPage < totalPages}">
                            <a class="page-link" href="${pageContext.request.contextPath}/ca-nhan/lich-su-don-hang?page=${currentPage + 1}">
                                <i class="fa-solid fa-chevron-right"></i>
                            </a>
                        </c:if>
                    </div>
                </c:if>
            </div>
        </section>
    </div>
</div>

<jsp:include page="../header-footer/footer.jsp"/>
</body>
</html>
