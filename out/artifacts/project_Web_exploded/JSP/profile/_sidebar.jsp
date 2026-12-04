<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
language="java" %> <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"
%>

<aside class="profile-sidebar">
  <div class="profile-card">
    <div class="user-head">
      <div class="avatar-wrap" aria-hidden="true">
        <div class="avatar-face">
          <span class="avatar-eye eye-left"></span>
          <span class="avatar-eye eye-right"></span>
          <span class="avatar-mouth"></span>
        </div>
      </div>
      <h2 class="user-name">Anh Linh</h2>
    </div>

    <nav class="profile-menu" aria-label="Profile menu">
      <a
              href="${pageContext.request.contextPath}/ca-nhan/thong-tin-ca-nhan"
              class="menu-item ${param.active eq 'infomation' ? 'active' : ''}"
      >
        <span class="menu-left">
          <i class="fa-solid fa-user"></i>
          <span>Thông tin cá nhân</span>
        </span>
        <i class="fa-solid fa-angle-right"></i>
      </a>

      <a
        href="${pageContext.request.contextPath}/ca-nhan/lich-su-don-hang"
        class="menu-item ${param.active eq 'order' ? 'active' : ''}"
      >
        <span class="menu-left">
          <i class="fa-solid fa-bookmark"></i>
          <span>Lịch sử đơn hàng</span>
        </span>
        <i class="fa-solid fa-angle-right"></i>
      </a>

      <a
        href="${pageContext.request.contextPath}/ca-nhan/dia-chi"
        class="menu-item ${param.active eq 'address' ? 'active' : ''}"
      >
        <span class="menu-left">
          <i class="fa-solid fa-address-card"></i>
          <span>Sổ địa chỉ</span>
        </span>
        <i class="fa-solid fa-angle-right"></i>
      </a>

      <a
        href="${pageContext.request.contextPath}/ca-nhan/thong-bao"
        class="menu-item ${param.active eq 'notification' ? 'active' : ''}"
      >
        <span class="menu-left">
          <i class="fa-solid fa-bell"></i>
          <span>Thông báo</span>
        </span>
        <i class="fa-solid fa-angle-right"></i>
      </a>

      <a
        href="${pageContext.request.contextPath}/ca-nhan/san-pham-yeu-thich"
        class="menu-item ${param.active eq 'wishlist' ? 'active' : ''}"
      >
        <span class="menu-left">
          <i class="fa-solid fa-heart"></i>
          <span>Sản phẩm yêu thích</span>
        </span>
        <i class="fa-solid fa-angle-right"></i>
      </a>
    </nav>
  </div>

  <button type="button" class="logout-btn">Đăng xuất</button>


  <script>
    document.addEventListener("DOMContentLoaded", function(){

      const logoutBtn = document.querySelector(".profile-sidebar .logout-btn");
      if(logoutBtn){
        logoutBtn.addEventListener("click", function(e){
          e.preventDefault();

          if(confirm("Bạn có chắc chắn muốn đăng xuất?")){
            //fetch api gửi lên servlet
            fetch("${pageContext.request.contextPath}/Logout", {
              method: "POST"
            })
                    .then(res =>{
                      return res.json();

            })
                    .then(data =>{
                      if(data.success){
                        localStorage.clear();
                        sessionStorage.clear();
                        window.location.href = "${pageContext.request.contextPath}/Login";

                      }else{
                        alert(data.message || "Đăng xuất thất bại. Vui lòng thử lại!");

                      }
                    })
                    .catch(error =>{
                      console.error("Lỗi kết nối", error);
                      window.location.href = "${pageContext.request.contextPath}/import javax.servlet";
                    });
          }

        });

      }

    });

  </script>
</aside>
