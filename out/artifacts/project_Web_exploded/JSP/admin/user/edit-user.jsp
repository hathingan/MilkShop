<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Admin - Chỉnh sửa thông tin thành viên</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet" />
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"/>
</head>

<style>
    .edit-box {
        max-width: 600px;
        margin: 40px auto;
        background: #fff;
        padding: 30px;
        border-radius: 12px;
        box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
    }

    .form-group {
        margin-bottom: 20px;
    }

    .form-group label {
        display: block;
        margin-bottom: 6px;
        font-weight: 600;
        color: #374151;
    }

    .form-group input {
        width: 100%;
        padding: 10px;
        border: 1px solid #d1d5db;
        border-radius: 6px;
        font-size: 14px;
        box-sizing: border-box;
    }

    .form-group input:focus {
        outline: none;
        border-color: #3b82f6;
    }

    .btn-group {
        display: flex;
        gap: 12px;
        margin-top: 24px;
    }

    .btn {
        padding: 10px 20px;
        border: none;
        border-radius: 6px;
        font-weight: 500;
        cursor: pointer;
        text-decoration: none;
        display: inline-flex;
        align-items: center;
        gap: 8px;
    }

    .btn-submit {
        background: #2563eb;
        color: #fff;
    }

    .btn-back {
        background: #f3f4f6;
        color: #4b5563;
    }
</style>
<body>

<div class="admin-layout">
    <jsp:include page="../_sidebar.jsp"/>

    <section class="main">
        <jsp:include page="../_topnav.jsp"/>
        <div class="edit-box">
            <h2 style="margin-bottom: 20px; color: #111827;">Chỉnh sửa thông tin tài khoản</h2>

            <form action="${pageContext.request.contextPath}/admin/user-edit" method="POST">
                <input type="hidden" name="id" value="${userEdit.id}" />
                <input type="hidden" name="fromPage" value="${fromPage}" />

                <div class="form-group">
                    <label>Họ và tên</label>
                    <input type="text" name="fullName" value="${userEdit.full_name}" required />
                </div>

                <div class="form-group">
                    <label>Địa chỉ Email</label>
                    <input type="email" name="email" value="${userEdit.email}"  required  />
                </div>

                <div class="form-group">
                    <label>Số điện thoại</label>
                    <input type="text" name="phone" value="${userEdit.phone ne 'N/A' ? userEdit.phone : ''}" />
                </div>

                <div class="form-group">
                    <label>Địa chỉ</label>
                    <input type="text" name="address" value="${userEdit.address ne 'Chưa cập nhật' ? userEdit.address : ''}" />
                </div>

                <div class="btn-group">
                    <a href="${pageContext.request.contextPath}/admin/${fromPage}" class="btn btn-back">
                        <i class="fa-solid fa-arrow-left"></i> Quay lại
                    </a>
                    <button type="submit" class="btn btn-submit">
                        <i class="fa-solid fa-floppy-disk"></i> Lưu thay đổi
                    </button>
                </div>
            </form>
        </div>
    </section>
</div>

</body>
</html>
