<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>404 - Không tìm thấy trang</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', sans-serif; background: #f8f9fa; display: flex; align-items: center; justify-content: center; min-height: 100vh; }
        .error-container { text-align: center; padding: 40px; }
        .error-code { font-size: 120px; font-weight: 700; color: #e74c3c; line-height: 1; }
        .error-title { font-size: 24px; color: #333; margin: 16px 0 8px; }
        .error-desc { font-size: 16px; color: #666; margin-bottom: 24px; }
        .btn-home { display: inline-block; padding: 12px 32px; background: #ff6b81; color: #fff; text-decoration: none; border-radius: 6px; font-size: 16px; transition: background 0.2s; }
        .btn-home:hover { background: #e55a6f; }
    </style>
</head>
<body>
    <div class="error-container">
        <div class="error-code">404</div>
        <h1 class="error-title">Trang không tồn tại</h1>
        <p class="error-desc">Xin lỗi, trang bạn đang tìm kiếm không tồn tại hoặc đã bị di chuyển.</p>
        <a href="${pageContext.request.contextPath}/trang-chu" class="btn-home">Về trang chủ</a>
    </div>
</body>
</html>
