
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>

<html>
<head>
    <title>Quên mật khẩu</title>

    <style>
    * {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: Arial, sans-serif;
    }

    body {
    min-height: 100vh;
    background: linear-gradient(135deg, #f5f7fa, #dfe9f3);
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
    }

    .container {
    width: 900px;
    max-width: 100%;
    background: #fff;
    border-radius: 20px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.12);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 40px;
    gap: 40px;
    position: relative;
    flex-wrap: wrap;
    }

    .left-img {
    flex: 1;
    display: flex;
    justify-content: center;
    align-items: center;
    min-width: 280px;
    }

    .left-img img {
    width: 100%;
    max-width: 320px;
    height: auto;
    object-fit: contain;
    }

    .container > p {
    position: absolute;
    top: 25px;
    right: 90px;
    font-size: 28px;
    font-weight: bold;
    color: #2c3e50;
    }

    .form-forget {
    flex: 1;
    min-width: 320px;
    margin-top: 40px;
    }

    #forget-password {
    width: 100%;
    }

    .form-group {
    display: flex;
    flex-direction: column;
    gap: 10px;
    }

    .form-group label {
    font-size: 15px;
    font-weight: 600;
    color: #34495e;
    margin-top: 8px;
    }

    .form-group input {
    width: 100%;
    padding: 12px 14px;
    border: 1px solid #dcdde1;
    border-radius: 10px;
    font-size: 15px;
    outline: none;
    transition: all 0.3s ease;
    background-color: #f9fafc;
    }

    .form-group input:focus {
    border-color: #3498db;
    background-color: #fff;
    box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.15);
    }

    .forget-password-btn {
    width: 100%;
    margin-top: 22px;
    padding: 13px;
    border: none;
    border-radius: 10px;
    background: linear-gradient(135deg, #3498db, #2980b9);
    color: #fff;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
    transition: all 0.3s ease;
    }

    .forget-password-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 18px rgba(52, 152, 219, 0.3);
    }

    .options {
    margin-top: 18px;
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
    }

    .options a {
    text-decoration: none;
    color: #3498db;
    font-size: 14px;
    font-weight: 600;
    transition: color 0.3s ease;
    }

    .options a:hover {
    color: #21618c;
    text-decoration: underline;
    }

    .options p {
    margin: 0;
    color: #7f8c8d;
    font-size: 14px;
    }

    @media (max-width: 768px) {
    .container {
    flex-direction: column;
    padding: 30px 20px;
    gap: 20px;
    }

    .container > p {
    position: static;
    width: 100%;
    text-align: center;
    margin-bottom: 10px;
    font-size: 24px;
    }

    .form-forget {
    margin-top: 0;
    width: 100%;
    }

    .left-img img {
    max-width: 240px;
    }
    }
    .message {
        width: 100%;
        margin-bottom: 15px;
        padding: 12px 14px;
        border-radius: 10px;
        font-size: 14px;
        font-weight: 500;
        line-height: 1.5;
    }

    .message.error {
        background-color: #fdecea;
        color: #c0392b;
        border: 1px solid #f5c6cb;
    }

    .message.success {
        background-color: #eafaf1;
        color: #1e8449;
        border: 1px solid #b7e4c7;
    }



    </style>
</head>
<body>

<div class="container">

    <div class="left-img">
        <img src="${pageContext.request.contextPath}/images/qmk.png" alt="">
    </div>

    <p>Bạn quên mật khẩu</p>

    <div class="form-forget">
        <form id="forget-password" action="${pageContext.request.contextPath}/forget-password" method="post">

            <!--thông báo lỗi-->

            <c:if test = "${not empty error}">
                <div class="message error">
                    ${error}
                </div>
            </c:if>

            <!-- thông báo thành công -->
            <c:if test="${not empty success}">
                <div class="message success">
                        ${success}
                </div>
            </c:if>

            <div class="form-group">
                <label for="username">Tên đăng nhập</label>
                <input type="text" id="username" name="username" required
                       value="${param.username != null ? param.username : ''}">

                <label for="email">Email</label>
                <input type="email" id="email" name="email" required
                       value="${param.email != null ? param.email : ''}">

            </div>


            <button type="submit" class="forget-password-btn">Quên mật khẩu</button>

            <div class="options">
                <a href="${pageContext.request.contextPath}/JSP/auth/sign_up.jsp">Đăng kí</a>
                <p>Hoặc</p>
                <a href="${pageContext.request.contextPath}/JSP/auth/login.jsp">Đăng nhập</a>
            </div>
        </form>

    </div>


</div>
</body>
</html>
