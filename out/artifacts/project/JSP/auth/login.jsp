<%--
  Created by IntelliJ IDEA.
  User: ASUS
  Date: 16/03/2026
  Time: 2:32 CH
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Đăng nhập</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <style>
        body {
            margin: 0;
            background: linear-gradient(135deg, #f3f4f6, #e0f2fe);
            min-height: 100vh;
            font-family: Arial, sans-serif;
        }

        .login-page {
            padding: 50px 20px;
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .login-container {
            width: 900px;
            max-width: 100%;
            min-height: 500px;
            background: rgba(255, 255, 255, 0.96);
            display: flex;
            border-radius: 24px;
            overflow: hidden;
            box-shadow: 0 15px 40px rgba(0, 0, 0, 0.15);
            backdrop-filter: blur(6px);
        }

        /* bên hình ảnh */
        .left-img {
            width: 50%;
            overflow: hidden;
            background: linear-gradient(135deg, #fdf2f8, #fce7f3);
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .left-img img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
        }

        /* bên phải form */
        .form_dangnhap {
            width: 50%;
            padding: 40px;
            display: flex;
            flex-direction: column;
            justify-content: center;
            box-sizing: border-box;
        }

        .form_dangnhap h2 {
            text-align: center;
            color: #1e3a8a;
            margin: 0 0 10px 0;
        }

        .form_dangnhap p {
            text-align: center;
            color: #6b7280;
            margin: 0 0 25px 0;
        }

        .form-group {
            display: flex;
            flex-direction: column;
        }

        .form-group label {
            margin-bottom: 6px;
            margin-top: 10px;
            font-weight: bold;
            color: #374151;
        }

        .form-group input[type="email"],
        .form-group input[type="password"] {
            padding: 12px;
            border: 1px solid #d1d5db;
            border-radius: 8px;
            outline: none;
            font-size: 14px;
        }

        .form-group input[type="email"]:focus,
        .form-group input[type="password"]:focus {
            border-color: #2563eb;
        }

        .options {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin: 15px 0 20px 0;
            font-size: 14px;
        }

        .options a {
            text-decoration: none;
            color: #2563eb;
        }

        .options a:hover {
            text-decoration: underline;
        }

        .login-btn {
            width: 100%;
            padding: 12px;
            background: #2563eb;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 16px;
            cursor: pointer;
        }

        .login-btn:hover {
            background: #ea4f8a;
        }

        .link-dangki {
            margin-top: 20px;
            text-align: center;
            font-size: 14px;
            color: #6b7280;
        }

        .link-dangki a {
            text-decoration: none;
            color: #2563eb;
            font-weight: bold;
        }

        .link-dangki a:hover {
            text-decoration: underline;
        }

        /* thông báo */
        .alert-message {
            width: 100%;
            min-height: 64px;
            padding: 14px 16px;
            margin-bottom: 16px;
            display: flex;
            align-items: center;
            gap: 12px;
            border-radius: 14px;
            font-size: 14px;
            font-weight: 500;
            line-height: 1.5;
            box-sizing: border-box;
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
            animation: fadeInDown 0.4s ease;
            transition: opacity 0.8s ease, transform 0.8s ease;
        }

        .alert-error {
            background: #fff1f2;
            color: #b42318;
            border: 1px solid #fda4af;
        }

        .alert-success {
            background: #ecfdf3;
            color: #067647;
            border: 1px solid #86efac;
        }

        @keyframes fadeInDown {
            from {
                opacity: 0;
                transform: translateY(-10px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        .alert-hide {
            opacity: 0;
            transform: translateY(-10px);
        }

        /* responsive */
        @media (max-width: 768px) {
            .login-container {
                flex-direction: column;
            }

            .left-img,
            .form_dangnhap {
                width: 100%;
            }

            .left-img {
                height: 250px;
            }
        }

        /* đăng nhập bằng google và facebook */

        .logo-options {
            margin: 20px 0;
            text-align: center;
        }

        .logo-options p {
            margin: 0 0 14px 0;
            color: #6b7280;
            font-size: 14px;
            position: relative;
        }

        .social-login {
            display: flex;
            gap: 12px;
            justify-content: center;
            align-items: center;
            margin-bottom: 20px;
            flex-wrap: wrap;
        }

        .social-btn {
            flex: 1;
            min-width: 140px;
            max-width: 180px;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
            padding: 12px 14px;
            border: 1px solid #d1d5db;
            border-radius: 10px;
            background: #ffffff;
            color: #374151;
            text-decoration: none;
            font-size: 14px;
            font-weight: 600;
            transition: all 0.3s ease;
            box-sizing: border-box;
        }

        .social-btn img {
            width: 20px;
            height: 20px;
            object-fit: contain;
        }

        .social-btn:hover {
            border-color: #2563eb;
            background: #eff6ff;
            color: #2563eb;
            transform: translateY(-2px);
            box-shadow: 0 8px 18px rgba(37, 99, 235, 0.15);
        }

    </style>
</head>

<body>

<jsp:include page="../header-footer/header.jsp"/>

<div class="login-page">
    <div class="login-container">

        <!-- hình ảnh bên trái -->
        <div class="left-img">
            <img src="${pageContext.request.contextPath}/images/sua_bot1.png" alt="Ảnh đăng nhập">
        </div>

        <!-- form đăng nhập bên phải -->
        <div class="form_dangnhap">

    <div id="alertBox" style="display: none;"></div>

            <h2>Đăng nhập</h2>
            <p>Chào mừng bạn đã quay trở lại</p>

            <form id="loginForm" action="${pageContext.request.contextPath}/login" method="post">
                <div class="form-group">
                    <label for="email">Email đăng nhập</label>
                    <input type="email" id="email" name="email" >

                    <label for="password">Mật khẩu</label>
                    <input type="password" id="password" name="password" >
                </div>

                <div class="options">
                    <label>
                        <input type="checkbox" name="remember"> Ghi tài khoản
                    </label>
                    <a href="${pageContext.request.contextPath}/JSP/auth/forget_password.jsp">Quên mật khẩu</a>
                </div>

                <div class="logo-options">
                    <p>Hoặc đăng nhập bằng</p>

                    <!-- nút Google và Facebook -->
                    <div class="social-login">
                        <a href="${pageContext.request.contextPath}/auth/google" class="social-btn">
                            <img src="${pageContext.request.contextPath}/images/social_logo/google.png" alt="Google">
                            Google
                        </a>

                        <a href="${pageContext.request.contextPath}/auth/facebook" class="social-btn">
                            <img src="${pageContext.request.contextPath}/images/social_logo/facebook.png" alt="Facebook">
                            Facebook
                        </a>
                    </div>
                </div>

                <button type="submit" class="login-btn">Đăng nhập</button>
            </form>

            <div class="link-dangki">
                Bạn chưa có tài khoản?
                <a href="${pageContext.request.contextPath}/JSP/auth/sign_up.jsp">Đăng kí ngay</a>
            </div>

        </div>
    </div>
</div>

<jsp:include page="../header-footer/footer.jsp"/>


<script>
    const contextPath = "${pageContext.request.contextPath}";
    function getPostLoginUrl(data) {

        if (data && data.redirectUrl) {
            return data.redirectUrl;
        }
        return contextPath + "/trang-chu";

    // if (data && data.redirectUrl && data.redirectUrl.includes("/admin")) {
    //         return data.redirectUrl;
    //     }
    //
    //     try {
    //         var r = new URLSearchParams(window.location.search).get("redirect");
    //         if (r && r.charAt(0) === "/") {
    //             return r;
    //         }
    //     } catch (e) { /* ignore */ }
    //
    //     if (data && data.redirectUrl) {
    //         return data.redirectUrl;
    //     }
    //     return contextPath + "/trang-chu";
    }

    const loginForm = document.getElementById("loginForm");
    const alertBox = document.getElementById("alertBox");

    // hiển thị thông báo lỗi hoặc thành công
    function showAlert(message, type){
        alertBox.innerHTML = "<span>" + message + "</span>";
        alertBox.className = "alert-message " + (type === "success" ? "alert-success" : "alert-error");
        alertBox.style.display = "block";

        setTimeout(() => {
            alertBox.classList.add("alert-hide");
            setTimeout(() => {
                alertBox.style.display = "none";
                alertBox.classList.remove("alert-hide");
            }, 800);
        }, 5000);
    }

    loginForm.addEventListener("submit", async function (e){
        e.preventDefault(); // chặn submit thông thường

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value.trim();
        const remember = document.querySelector("input[name='remember']").checked;

        if(!email || !password){
            showAlert("Vui lòng nhập đầy đủ thông tin!", "error");
            return;
        }

        try {
            const response = await fetch(contextPath + "/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: new URLSearchParams({
                    email: email,
                    password: password,
                    remember: remember
                })
            });

            const data = await response.json();

            if(data.success){
                try {
                    localStorage.removeItem("token");
                } catch (e) { /* ignore */ }

                if (data.username) {
                    try {
                        localStorage.setItem("username", data.username);
                    } catch (e) { /* ignore */ }
                }

                showAlert(data.message || "Đăng nhập thành công!", "success");

                setTimeout(() => {
                    const targetUrl = getPostLoginUrl(data);
                    window.location.href = targetUrl;
                }, 2000);

            } else {
                showAlert(data.message || "Email hoặc mật khẩu không đúng!", "error");
            }
        } catch (error) {
            console.error("Lỗi khi đăng nhập:", error);
            showAlert("Có lỗi xảy ra khi kết nối đến máy chủ!", "error");
        }
    });
</script>

</body>
</html>