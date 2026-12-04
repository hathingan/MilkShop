<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
language="java" %>
<!DOCTYPE html>
<html lang="vi">
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Thông tin cá nhân</title>

    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
    <link
      href="https://fonts.googleapis.com/css2?family=Baloo+2:wght@600;700&family=Be+Vietnam+Pro:wght@400;500;600;700&display=swap"
      rel="stylesheet"
    />
    <jsp:include page="../header-footer/head-assets.jsp" />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/profile/information.css"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/profile/profile-sidebar.css"
    />
  </head>
  <body>
    <jsp:include page="../header-footer/header.jsp" />

    <div class="profile-page">
      <div class="profile-wrapper">
        <jsp:include page="_sidebar.jsp">
          <jsp:param name="active" value="infomation" />
        </jsp:include>

        <section class="info-content-card">
          <h1 class="content-title">Thông tin cá nhân</h1>

          <form id="profileForm" class="info-form" action="/ca-nhan/thong-tin-ca-nhan" method="post">
            <div class="gender-row" role="radiogroup" aria-label="Giới tính">
              <label class="radio-item">
                <input type="radio" name="gender" value="Nam"
                <c:if test="${sessionScope.auth !=null &&  sessionScope.auth.gender == 'Nam'}">
                  checked
                </c:if>
                />
                <span class="radio-dot"></span>
                <span>Anh</span>
              </label>

              <label class="radio-item">
                <input type="radio" name="gender" value="Nu"
                <c:if test="${sessionScope.auth!=null && sessionScope.auth.gender == 'Nu'}">
                  checked
                </c:if>
                />
                <span class="radio-dot"></span>
                <span>Chị</span>
              </label>
            </div>

            <div class="form-grid">
              <label class="field-group">
                <span class="field-label">Họ và tên <strong>*</strong></span>
                <input type="text" name="fullName" value="${sessionScope.auth.full_name}" />
              </label>

              <label class="field-group">
                <span class="field-label">Ngày sinh</span>
                <input type="date" name="birthday" value="2004-02-25" />
              </label>

              <label class="field-group">
                <span class="field-label"
                  >Số điện thoại <strong>*</strong></span
                >
                <input type="text" name="phone" value="${sessionScope.auth.phone}"  />
              </label>

              <label class="field-group">
                <span class="field-label">Email</span>
                <input type="email" name="email" value="${sessionScope.auth.email}" />
              </label>
            </div>

            <div class="submit-wrap">
              <button type="submit" class="update-btn">Cập nhật</button>
            </div>
          </form>
        </section>
      </div>
    </div>

    <jsp:include page="../header-footer/footer.jsp" />

  <!--cập nhật thông tin -->
  <script>
    document.getElementById("profileForm").addEventListener("submit", function(e){
      e.preventDefault()
      const formData = new FormData(this);
      const phoneInput = document.querySelector("input[name='phone']").value.trim();

      const phoneRegex = /^(03|05|07|08|09)\d{8}$/;
      if (!phoneRegex.test(phoneInput)) {
        alert("Số điện thoại không hợp lệ! Vui lòng nhập số điện thoại di động gồm 10 chữ số (Ví dụ: 0912345678)");
        return;
      }


      fetch("${pageContext.request.contextPath}/ca-nhan/thong-tin-ca-nhan", {
        method:"POST",
        body: formData
      })

              .then(res =>res.json())
              .then(data =>  {
                if (data.success){
                  alert("Cập nhật thành công");
                  document.querySelector("input[name='fullName']").value=data.fullName;
                  document.querySelector("input[name='email']").value=data.email;

                }else{
                  alert(data.message);

                }
              });

    });
  </script>
  </body>
</html>
