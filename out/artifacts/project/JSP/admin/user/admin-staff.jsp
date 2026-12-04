
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Admin - Quản lý nhân viên</title>

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-staff.css"/>

</head>
<body>


<div class="admin-layout">
    <jsp:include page="../_sidebar.jsp">
        <jsp:param name="active" value="users-staff"/>
    </jsp:include>

    <section class="main staff-page">
        <jsp:include page="../_topnav.jsp"/>
        <div class="staff-container">

            <header class="topbar">
                <div class="topbar-left">
                    <h1>Nhân viên</h1>
                    <div class="search-box">
                        <i class="fa-solid fa-magnifying-glass"></i>
                        <input type="text" id="searchStaffInput" name="search" value="${param.search}"
                               onkeyup="handleSearch(event)" placeholder="Tìm tên, email..."/>
                    </div>
                </div>

                <div class="topbar-right" style="display: flex; align-items: center; gap: 10px;">
                    <a href="${pageContext.request.contextPath}/admin/user/export?search=${param.search}&status=${param.status}&type=management"
                       class="btn-export-excel"
                       style="text-decoration: none; margin-right: 2px;"
                       title="Xuất danh sách nhân viên ra file Excel">
                        <i class="fa-solid fa-file-excel"></i> Xuất file Excel
                    </a>

                    <button class="btn-add-staff" onclick="openAddStaffModal()">
                        <i class="fa-solid fa-plus"></i> Thêm nhân viên
                    </button>
                    <button class="btn-more"><i class="fa-solid fa-ellipsis"></i></button>
                </div>
            </header>

            <c:if test="${param.success eq 'added'}">
                <div class="alert alert-success">
                    <i class="fa-solid fa-circle-check"></i>
                    Khởi tạo tài khoản nhân viên thành công! Hệ thống đang gửi mail mật khẩu kích hoạt cho người dùng.
                </div>
            </c:if>

            <c:if test="${param.error eq 'email_exists'}">
                <div class="alert alert-danger">
                    <i class="fa-solid fa-circle-exclamation"></i>
                    Lỗi: Địa chỉ Email này đã tồn tại trên hệ thống.
                </div>
            </c:if>

            <c:if test="${param.error eq 'system'}">
                <div class="alert alert-danger">
                    <i class="fa-solid fa-circle-exclamation"></i>
                    Lỗi hệ thống: Không thể xử lý yêu cầu khởi tạo nhân viên lúc này.
                </div>
            </c:if>


            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-label">Tổng nhân viên</div>
                    <div class="stat-value">${total}</div>
                    <div class="stat-subtext">Đang hoạt động</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">Admin</div>
                    <div class="stat-value">${adminCount}</div>
                    <div class="stat-subtext">Toàn quyền</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">Staff</div>
                    <div class="stat-value">${staffCount}</div>
                    <div class="stat-subtext">Phân quyền chi tiết</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">Bị khóa</div>
                    <div class="stat-value">${lockedCount}</div>
                    <div class="stat-subtext">Cần xử lý</div>
                </div>
            </div>

            <div class="staff-list">

                <c:if test="${empty users}">
                    <div style="text-align: center; background: #fff; padding: 40px; border-radius: 12px; color: #6b7280;">

                    Không tìm thấy tài khoản nhân viên nào trong hệ thống.
                    </div>
                </c:if>

                <c:forEach var="u" items="${users}">
                    <div class="staff-card">

                        <div class="staff-info-block">
                            <div class="staff-avatar">
                                <c:choose>
                                    <c:when test="${not empty u.full_name}">
                                        ${fn:substring(u.full_name, 0, 2).toUpperCase()}
                                    </c:when>
                                    <c:otherwise>U</c:otherwise>
                                </c:choose>
                            </div>
                            <div class="staff-detail">
                                <p class="staff-name"><c:out value="${u.full_name}" default="Chưa đặt tên"/></p>
                                <p class="staff-meta">
                                    <span class="staff-email"><c:out value="${u.email}"/></span>
                                    <span class="dot">•</span>
                                    <span class="staff-date">Tham gia ${u.created_at}</span>
                                </p>
                            </div>
                        </div>

                        <div class="staff-controls">

                            <c:choose>
                                <c:when test="${u.account_locked == 1}">
                                    <span class="role-badge-text locked-badge">Bị khóa</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="role-badge-text ${u.role eq 'admin' ? '' : 'staff'}">${u.role}</span>
                                </c:otherwise>
                            </c:choose>

                            <select class="role-select" onchange="updateUserRole('${u.id}', this.value)">
                                <option value="admin" ${u.role eq 'admin' ? 'selected' : ''}>admin</option>
                                <option value="staff" ${u.role eq 'staff' ? 'selected' : ''}>staff</option>
                                <option value="customer" ${u.role eq 'customer' ? 'selected' : ''}>customer</option>
                            </select>

                            <div class="action-button-group">
                                <button class="btn-control-icon" onclick="toggleLockUser('${u.id}', ${u.account_locked})" title="Khóa/Mở khóa tài khoản">
                                    <i class="fa-solid ${u.account_locked == 1 ? 'fa-lock' : 'fa-lock-open'}"></i>
                                </button>
                                <a href="${pageContext.request.contextPath}/admin/user-edit?id=${u.id}&from=staff" class="btn-action btn-edit">
                                    <i class="fa-solid fa-pen"></i> Sửa
                                </a>
                            </div>
                        </div>

                    </div>
                </c:forEach>

            </div>
        </div>
    </section>
</div>

<%--modal thêm nhan viên--%>

<div id="addStaffModal" class="modal-overlay" style="display: none;">
    <div class="modal-content">
        <div class="modal-header">
            <h2>Thêm Nhân Viên Mới</h2>
            <button onclick="closeAddStaffModal()" class="btn-close-modal">
                <i class="fa-solid fa-xmark"></i>
            </button>
        </div>
        <p class="modal-note">
            * Mật khẩu đăng nhập nội bộ sẽ được hệ thống phát sinh ngẫu nhiên tự động và gửi trực tiếp thông báo bảo mật đến hòm thư Email của nhân viên.
        </p>

        <form action="${pageContext.request.contextPath}/admin/staff/add" method="POST" class="modal-form">
            <div class="form-group">
                <label>Họ và tên nhân viên <span>*</span></label>
                <input type="text" name="fullName" required placeholder="Ví dụ: Trần Văn B" />
            </div>

            <div class="form-group">
                <label>Địa chỉ Email công việc <span>*</span></label>
                <input type="email" name="email" required placeholder="tranvanb@company.com" />
            </div>

            <div class="form-group">
                <label>Vai trò hệ thống <span>*</span></label>
                <select name="role" required>
                    <option value="staff" selected>staff (Nhân viên)</option>
                    <option value="admin">admin (Quản trị viên toàn quyền)</option>
                </select>
            </div>

            <div class="modal-footer">
                <button type="button" onclick="closeAddStaffModal()" class="btn-cancel">Hủy</button>
                <button type="submit" class="btn-submit">
                    <i class="fa-solid fa-paper-plane"></i> Khởi tạo nhân viên
                </button>
            </div>
        </form>
    </div>
</div>

<script>

    function openAddStaffModal() {
        document.getElementById("addStaffModal").style.display = "flex";
    }

    function closeAddStaffModal() {
        document.getElementById("addStaffModal").style.display = "none";
    }
    window.onclick = function(event) {
        const modal = document.getElementById("addStaffModal");
        if (event.target === modal) {
            modal.style.display = "none";
        }
    }
    function updateUserRole(userId, newRole) {
        if (confirm("Bạn chắc chắn muốn thay đổi quyền của tài khoản này thành: " + newRole + "?")) {
            window.location.href = "${pageContext.request.contextPath}/admin/user/update-role?id=" + userId + "&role=" + newRole + "&from=staff";
        }
    }

    function toggleLockUser(userId, currentStatus) {
        const action = currentStatus === 1 ? "unlock" : "lock";
        const actionText = currentStatus === 1 ? "Mở khóa" : "Khóa";

        if (confirm("Bạn có muốn " + actionText + " tài khoản này không?")) {
            window.location.href = "${pageContext.request.contextPath}/admin/user/lock?id=" + userId + "&action=" + action + "&from=staff";
        }
    }


    function handleSearch(event) {
        if (event.key === "Enter" || event.keyCode === 13) {
            const inputElement = document.getElementById("searchStaffInput");
            if (inputElement) {
                const keyword = inputElement.value.trim();
                window.location.href = "${pageContext.request.contextPath}/admin/staff?search=" + encodeURIComponent(keyword);
            }
        }
    }
</script>
</body>
</html>
