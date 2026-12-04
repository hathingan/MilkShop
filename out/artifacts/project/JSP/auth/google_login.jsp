<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Đăng nhập Google...</title>
    <style>
        body {
            margin: 0;
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            font-family: Arial, sans-serif;
            background-color: #f8f9fa;
        }

        .success-message {
            font-size: 24px;
            font-weight: bold;
            color: #28a745;
            text-align: center;
        }
    </style>
</head>
<body>

<div class="success-message">
    Đăng nhập bằng Google thành công!
</div>

<script>
    const contextPath = "${pageContext.request.contextPath}";
    const username = "${username}";
    try {
        localStorage.removeItem("token");
    } catch (e) { /* ignore */ }
    if (username) {
        try {
            localStorage.setItem("username", username);
        } catch (e) { /* ignore */ }
    }
    setTimeout(() => {
        window.location.href = contextPath + "/trang-chu";
    }, 1000);
</script>

</body>
</html>