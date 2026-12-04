<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Đăng nhập Facebook...</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            text-align: center;
            margin-top: 100px;
        }
    </style>
</head>
<body>

<h2>Đăng nhập bằng Facebook thành công!</h2>
<p>Xin chào</p>
<p>Đang chuyển về trang chủ...</p>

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
    setTimeout(function () {
        window.location.href = contextPath + "/trang-chu";
    }, 4000);
</script>

</body>
</html>