<%--
  Created by IntelliJ IDEA.
  User: ASUS
  Date: 17/03/2026
  Time: 8:03 SA
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Đăng ký</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <style>

        body {
            margin: 0;
            background: linear-gradient(135deg, #f3f4f6, #e0f2fe);
            min-height: 100vh;
            font-family: Arial, sans-serif;
        }
        .signup-page {
            padding: 40px 20px;
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .container-signup {
            width: 950px;
            max-width: 100%;
            min-height: 580px;
            background: white;
            display: flex;
            border-radius: 24px;
            overflow: hidden;
            box-shadow: 0 12px 35px rgba(0, 0, 0, 0.15);
        }

        /* Bên trái hình ảnh */
        .left-img {
            width: 50%;
            overflow: hidden;
            background: #f8fafc;
        }

        .left-img img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
        }

        /* Bên phải form */
        .form_dangki {
            width: 50%;
            padding: 45px 40px;
            display: flex;
            flex-direction: column;
            justify-content: center;
            box-sizing: border-box;
        }

        .form_dangki h2 {
            text-align: center;
            color: #1e3a8a;
            font-size: 30px;
            margin-bottom: 10px;
        }

        .form_dangki p {
            text-align: center;
            color: #6b7280;
            margin-bottom: 22px;
            font-size: 14px;
        }

        .form-group {
            display: flex;
            flex-direction: column;
        }

        .form-group label {
            margin-bottom: 6px;
            margin-top: 12px;
            font-weight: bold;
            color: #374151;
            font-size: 14px;
        }

        .form-group input[type="text"],
        .form-group input[type="email"],
        .form-group input[type="password"] {
            padding: 12px 14px;
            border: 1px solid #d1d5db;
            border-radius: 10px;
            outline: none;
            font-size: 14px;
            transition: 0.3s;
        }

        .form-group input[type="text"]:focus,
        .form-group input[type="email"]:focus,
        .form-group input[type="password"]:focus {
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
        }

        .logo_options {
            margin-top: 22px;
        }

        .logo_options p {
            margin-bottom: 14px;
            font-size: 14px;
            color: #6b7280;
            position: relative;
        }

        .logo_options p::before,
        .logo_options p::after {
            content: "";
            position: absolute;
            top: 50%;
            width: 28%;
            height: 1px;
            background-color: #d1d5db;
        }

        .logo_options p::before {
            left: 0;
        }

        .logo_options p::after {
            right: 0;
        }

        .social-login {
            display: flex;
            gap: 12px;
            margin-bottom: 24px;
            flex-wrap: wrap;
        }

        .social-btn {
            flex: 1;
            min-width: 140px;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            padding: 11px 10px;
            border: 1px solid #d1d5db;
            border-radius: 10px;
            text-decoration: none;
            color: #374151;
            font-size: 14px;
            font-weight: bold;
            background: #ffffff;
            transition: 0.3s;
            box-sizing: border-box;
        }

        .social-btn:hover {
            background: #f9fafb;
            border-color: #9ca3af;
            transform: translateY(-2px);
        }

        .social-btn img {
            width: 20px;
            height: 20px;
            object-fit: contain;
        }

        .sign_up-btn {
            width: 100%;
            padding: 13px;
            background: #2563eb;
            color: white;
            border: none;
            border-radius: 10px;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
            transition: 0.3s;
        }

        .sign_up-btn:hover {
            background: #1d4ed8;
        }

        .link-dangnhap {
            margin-top: 20px;
            text-align: center;
            font-size: 14px;
            color: #6b7280;
        }

        .link-dangnhap a {
            text-decoration: none;
            color: #2563eb;
            font-weight: bold;
        }

        .link-dangnhap a:hover {
            text-decoration: underline;
        }

        /*thông báo*/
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

        .password-hint {
            margin-top: 6px;
            font-size: 13px;
            font-weight: 500;
            color: #ef8880;
            transition: all 0.3s ease;
        }

        .password-hint.valid {
            color: #16a34a;
        }

        .password-hint.invalid {
            color: #dc2626;
        }

        .userName-hint {
            margin-top: 6px;
            font-size: 13px;
            font-weight: 500;
            color: #ef8880;
            transition: all 0.3s ease;
        }

        .userName-hint.valid {
            color: #16a34a;
        }

        .userName-hint.invalid {
            color: #dc2626;
        }

        .email-hint {
            margin-top: 6px;
            font-size: 13px;
            font-weight: 500;
            color: #ef8880;
            transition: all 0.3s ease;
        }

        .email-hint.valid {
            color: #16a34a;
        }

        .email-hint.invalid {
            color: #dc2626;
        }

        /* responsive */
        @media (max-width: 900px) {
            .container-signup {
                flex-direction: column;
                width: 100%;
                min-height: auto;
            }

            .left-img,
            .form_dangki {
                width: 100%;
            }

            .left-img {
                height: 250px;
            }

            .form_dangki {
                padding: 30px 25px;
            }

            .social-login {
                flex-direction: column;
            }

            .social-btn {
                width: 100%;
            }
        }
    </style>
</head>
<body>

<jsp:include page="../header-footer/header.jsp"></jsp:include>

<div class="signup-page">
    <div class="container-signup">
        <!-- hình ảnh bên trái -->
        <div class="left-img">
            <img src="${pageContext.request.contextPath}/images/sua_bot2.png" alt="Ảnh đăng ký">
        </div>

        <!-- form đăng ký bên phải -->
        <div class="form_dangki">

            <c:if test="${not empty error}">
                <div class="alert-message alert-error ${empty error ? 'hidden' : ''}" id="alertBox">
                    <span>${error}</span>
                </div>
            </c:if> <c:if test="${not empty success}">
            <div class="alert-message alert-success ${empty success ? 'hidden' : ''}" id="alertBox">
                <span>${success}</span>
            </div> </c:if>

            <h2>Đăng ký</h2>
            <p>Chào mừng bạn đã đến với chúng tôi</p>

            <form action="${pageContext.request.contextPath}/SignUp" method="post">
                <div class="form-group">
                    <label for="username">Tên đăng ký</label>

                    <input type="text" id="username" name="username" value="${username != null ? username : ''}" required>
                    <div id="userNameMessage" class="userName-hint">
                        Tên đăng nhập chỉ gồm chữ (a-z, A-Z) và dấu gạch dưới (_), không chứa khoảng trắng hoặc ký tự đặc biệt.
                    </div>

                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="${email !=null ? email: ''}" required>
                    <div id="emailMessage" class="email-hint">
                    </div>

                    <label for="password">Mật khẩu</label>
                    <input type="password" id="password" name="password" required>
                    <div id="passwordMessage" class="password-hint">
                        Mật khẩu phải có ít nhất 8 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt.
                    </div>
                </div>

                <div class="logo_options">
                    <p>Hoặc đăng ký với</p>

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

                <button type="submit" class="sign_up-btn">Đăng ký</button>
            </form>

            <div class="link-dangnhap">
                Bạn đã có tài khoản?
                <a href="${pageContext.request.contextPath}/JSP/auth/login.jsp">Đăng nhập ngay</a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../header-footer/footer.jsp"></jsp:include>

<script>
    const passwordInput = document.getElementById("password");
    const passwordMessage = document.getElementById("passwordMessage");

    function checkPassword(password) {
        const hasMinLength = password.length >= 8;
        const hasUpperCase = /[A-Z]/.test(password);
        const hasLowerCase = /[a-z]/.test(password);
        const hasNumber = /\d/.test(password);
        const hasSpecialChar = /[^a-zA-Z0-9]/.test(password);

        return hasMinLength && hasUpperCase && hasLowerCase && hasNumber && hasSpecialChar;
    }

    if (passwordInput) {
        passwordInput.addEventListener("input", function () {
            const password = passwordInput.value;

            if (password.length === 0) {
                passwordMessage.textContent = "Mật khẩu phải có ít nhất 8 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt.";
                passwordMessage.classList.remove("valid", "invalid");
                return;
            }

            if (checkPassword(password)) {
                passwordMessage.textContent = "Mật khẩu hợp lệ";
                passwordMessage.classList.remove("invalid");
                passwordMessage.classList.add("valid");
            } else {
                passwordMessage.textContent = "Mật khẩu chưa đúng yêu cầu";
                passwordMessage.classList.remove("valid");
                passwordMessage.classList.add("invalid");
            }
        });
    }
</script>

<!--Kiểm tra tên đăng nhập-->
<script>
    const userNameInput = document.getElementById("username");
    const userNameMessage = document.getElementById("userNameMessage");

    function checkUserName(userName) {

        const regex = /^[a-zA-Z_]+$/;
        if (userName.length === 0) {
            userNameMessage.textContent = "Tên đăng nhập chỉ gồm chữ (a-z, A-Z) và dấu gạch dưới (_)," +
                " không chứa khoảng trắng hoặc ký tự đặc biệt.";
            userNameMessage.classList.remove("valid", "invalid");
            return;
        }

        if (regex.test(userName)) {
            userNameMessage.textContent = "Tên đăng nhập  hợp lệ";
            userNameMessage.classList.remove("invalid");
            userNameMessage.classList.add("valid");

        } else {
            userNameMessage.textContent = "Tên đăng nhập không hợp lệ";
            userNameMessage.classList.remove("valid");
            userNameMessage.classList.add("invalid");

        }
    }
    if (userNameInput) {
        userNameInput.addEventListener("input", function () {
            const userName = userNameInput.value;
            checkUserName(userName);
        });
    }
</script>

<!--kiểm tra định dạng email-->

<script>
    const emailInput = document.getElementById("email");
    const emailMess = document.getElementById("emailMessage");

    function checkEmail(email){
        const regex=/^(?=.{1,254}$)(?=.{1,64}@)[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
        if(email.length===0){
            emailMess.textContent="Email đang trống!";
            emailMess.classList.remove("valid","invalid");
            return;

        }
        if(regex.test(email)){
            emailMess.textContent = "Email hợp lệ";
            emailMess.classList.remove("invalid");
            emailMess.classList.add("valid");
        }else{
            emailMess.textContent="Email không hợp lệ";
            emailMess.classList.remove("valid");
            emailMess.classList.add("invalid");
        }
    }

    if(emailInput){
        emailInput.addEventListener("input", function(){
            const email = emailInput.value;
            checkEmail(email);
        });
    }

</script>

<script>
    window.addEventListener("load", function () {
        const alertBox = document.getElementById("alertBox");

        if (alertBox) {
            setTimeout(() => {
                alertBox.classList.add("alert-hide");

                setTimeout(() => {
                    alertBox.style.display = "none";
                }, 800);
            }, 10000);
        }
    });
</script>

</body>
</html>