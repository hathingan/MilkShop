<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin - Trang khách hàng</title>

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet" />
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-customer.css"/>

</head>

<body>

<div class="admin-layout">

    <jsp:include page="../_sidebar.jsp">
        <jsp:param name="active" value="${activeMenu}" />
    </jsp:include>

    <section class="main customer-page">
        <jsp:include page="../_topnav.jsp"/>
        <div class="customer-container">

            <header class="topbar">
                <div class="topbar-title">
                    <h1>Quản lý danh sách khách hàng</h1>
                </div>

                <div class="actions">
                <a href="${pageContext.request.contextPath}/admin/user/export?search=${param.search}&status=${param.status}&type=customer"
                   class="btn btn-success">
                    <i class="fa-solid fa-file-excel"></i>
                    Xuất file Excel
                </a>

                    <button class="btn btn-danger" onclick="openAddCustomerModal()">
                        <i class="fa-solid fa-plus"></i> Thêm khách hàng
                    </button>
                </div>

            </header>


            <form action="${pageContext.request.contextPath}/admin/customer" method="GET" class="customer-filter-bar">
                <div class="search-input-wrap">
                    <input type="text"  name="search" value="${param.search}"
                           placeholder="Tìm kiếm tên, email, sđt..." />
                </div>


                <select class="filter-select" name="status">
                    <option value="" ${empty param.status ? 'selected' : ''}>Trạng thái: Tất cả</option>
                    <option value="active" ${param.status eq 'active'? 'selected' : ''}>Đang hoạt động</option>
                    <option value="locked" ${param.status eq 'locked'? 'selected' : ''}>Bị khóa</option>
                </select>

                <button type="submit" class="btn-search">
                    <i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm
                </button>
            </form>

            <c:if test="${param.success eq 'added'}">
                <div class="alert alert-success">
                    <i class="fa-solid fa-circle-check"></i>
                    Khởi tạo tài khoản khách hàng thành công! Hệ thống đang gửi mail mật khẩu kích hoạt cho người dùng.
                </div>
            </c:if>

            <c:if test="${param.error eq 'email_exists'}">
                <div class="alert alert-danger">
                    <i class="fa-solid fa-circle-exclamation"></i>
                    Lỗi: Địa chỉ Email này đã tồn tại trên hệ thống.
                </div>
            </c:if>

<%--            thông báo thành công / thất bại chức năng khóa tài khoản--%>
            <c:if test="${param.status eq 'lock_success'}">
                <div class="alert alert-success">
                    <i class="fa-solid fa-circle-check"></i> Tạm khóa tài khoản khách hàng thành công!
                </div>
            </c:if>

            <c:if test="${param.status eq 'unlock_success'}">
                <div class="alert alert-success">
                    <i class="fa-solid fa-circle-check"></i> Mở khóa tài khoản khách hàng thành công!
                </div>
            </c:if>

            <c:if test="${param.error eq 'lock_failed'}">
                <div class="alert alert-danger">
                    <i class="fa-solid fa-circle-exclamation"></i> Có lỗi xảy ra, không thể thay đổi trạng thái tài khoản.
                </div>
            </c:if>


<%--            --%>
            <div class="panel">
                <div class="panel-toolbar">
                    <div class="tools-left">
                        <i class="fa-solid fa-users" style="font-size: 16px; margin-right: 6px; color: #4b5563;"></i>
                        <span style="font-weight: 600; font-size: 15px; color: #111827; margin-right: 4px;">
                            ${totalCustomers}
                        </span> khách hàng hiển thị

                    </div>
                </div>

                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>Người dùng</th>
                            <th>Ngày đăng ký</th>
                            <th>Địa chỉ</th>
                            <th>Số điện thoại</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
    <c:when test="${not empty customers}">
        <c:forEach var="cust" items="${customers}">
            <tr>
                <td>
                    <div class="user-cell">
                        <div class="user-avatar-circle">
                                ${fn:substring(cust.full_name, 0, 1)}
                        </div>
                        <div class="product-info">
                            <h4 class="product-name">${cust.full_name}</h4>
                            <p class="product-sku">${cust.email}</p>
                        </div>
                    </div>
                </td>
                <td><span class="brand-text">${cust.created_at}</span></td>
                <td><span class="brand-text">${not empty cust.address ? cust.address : 'Chưa cập nhật'}</span></td>
                <td><span class="stock-text">${not empty cust.phone ? cust.phone : 'N/A'}</span></td>
                <td>
                    <c:choose>
                        <c:when test="${cust.account_locked eq 1}">
                            <span class="badge badge-locked">Bị khóa</span>

                        </c:when>
                        <c:otherwise>

                            <span class="badge badge-active">Hoạt động</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <div class="table-actions">
                        <a href="${pageContext.request.contextPath}/admin/user-edit?id=${cust.id}&from=customer" class="btn-action btn-edit">
                            <i class="fa-solid fa-pen"></i> Sửa
                        </a>

                        <c:choose>
                        <c:when test="${cust.account_locked eq 1}">
                            <button class="btn-action btn-unlock" onclick="toggleLockUser(${cust.id}, 'unlock')" title="Mở khóa tài khoản">
                                <i class="fa-solid fa-lock-open"></i> Mở khóa
                            </button>
                        </c:when>
                        <c:otherwise>

                        <button class="btn-action btn-lock" onclick="toggleLockUser(${cust.id}, 'lock')">
                            <i class="fa-solid fa-lock"></i> Khóa
                        </button>
                        </c:otherwise>
                        </c:choose>
                    </div>
                </td>
            </tr>
        </c:forEach>
    </c:when>
    <c:otherwise>
        <tr>
            <td colspan="6" style="text-align: center; color: #6b7280; padding: 30px;">
                Không có dữ liệu khách hàng nào được tìm thấy.
            </td>
        </tr>
    </c:otherwise>
</c:choose>
                        </tbody>
                    </table>
                </div>

                <div class="panel-footer">
                    <div class="footer-stats">
                    </div>

                    <div class="pagination-controls">
                        <div class="pagination-pages">
                            <button class="page-btn"><i class="fa-solid fa-angles-left"></i></button>
                            <button class="page-btn active">1</button>
                            <button class="page-btn">2</button>
                            <button class="page-btn">3</button>
                            <button class="page-btn"><i class="fa-solid fa-angles-right"></i></button>
                        </div>

                        <div class="page-size-wrap">
                            <i class="fa-solid fa-bars" style="color: #9ca3af"></i>
                            <select class="page-size-select">
                                <option value="10">10</option>
                                <option value="20">20</option>
                                <option value="50">50</option>
                            </select>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    </section>
</div>

<%--modal thêm khách hàng--%>
<div id="addCustomerModal" class="modal-overlay">
    <div class="modal-content">

        <div class="modal-header">
            <h2>Thêm Khách Hàng Mới</h2>
            <button onclick="closeAddCustomerModal()" class="modal-close-btn">
                <i class="fa-solid fa-xmark"></i>
            </button>
        </div>

        <p class="modal-note">
            * Mật khẩu đăng nhập sẽ được hệ thống phát sinh ngẫu nhiên tự động và gửi trực tiếp thông báo bảo mật đến hòm thư Email của khách hàng.
        </p>

        <form action="${pageContext.request.contextPath}/admin/customer/add" method="POST" class="modal-form">

            <div class="form-group">
                <label>Họ và tên khách hàng <span>*</span></label>
                <input type="text" name="fullName" required placeholder="Ví dụ: Nguyễn Văn A" />
            </div>

            <div class="form-group">
                <label>Địa chỉ Email nhận thông tin <span>*</span></label>
                <input type="email" name="email" required placeholder="nguyenvana@gmail.com" />
            </div>

            <div class="form-group">
                <label>Số điện thoại liên lạc</label>
                <input type="tel" name="phone" placeholder="Ví dụ: 0901234567" />
            </div>

            <div class="form-group">
                <label>Địa chỉ cư trú</label>
                <input type="text" name="address" placeholder="Số nhà, tên đường, phường/xã..." />
            </div>

            <div class="modal-actions">
                <button type="button" onclick="closeAddCustomerModal()" class="btn-modal-cancel">Hủy</button>
                <button type="submit" class="btn-modal-submit">
                    <i class="fa-solid fa-paper-plane"></i> Khởi tạo tài khoản
                </button>
            </div>
        </form>
    </div>
</div>

<script>
    function openAddCustomerModal() {
        const modal = document.getElementById("addCustomerModal");
        modal.style.display = "flex";
    }
    function closeAddCustomerModal() {
        const modal = document.getElementById("addCustomerModal");
        modal.style.display = "none";
    }
    window.onclick = function(event) {
        const modal = document.getElementById("addCustomerModal");
        if (event.target === modal) {
            modal.style.display = "none";
        }
    }

    //toggle mở/ khóa tài khoản
    function toggleLockUser(userId, action){
        const message = action === 'lock' ? 'Bạn có chắc chắn muốn tamk khóa tài khoản này?' : 'Bạn có chắc chắn muốn mở khóa tài khoản này?';
        if (confirm(message)) {
            //chuyển đến controller xử lý
            window.location.href = "${pageContext.request.contextPath}/admin/user/lock?id=" + userId + "&action=" + action + "&from=customer";

        }
    }
</script>

</body>
</html>
