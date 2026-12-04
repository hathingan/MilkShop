<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<header class="admin-topnav"
        data-context-path="${pageContext.request.contextPath}"
        aria-label="Thanh quản trị">
  <a class="admin-topnav__brand"
     href="${pageContext.request.contextPath}/trang-chu"
     title="Về trang chủ">
    <span class="admin-topnav__logo">
      <img src="${pageContext.request.contextPath}/images/logo/logo.png" alt="Suabottot"/>
    </span>
    <span class="admin-topnav__title">Suabottot</span>
  </a>
  <div class="admin-topnav__tools">
    <button type="button" class="admin-topnav__notify" title="Thông báo" aria-label="Thông báo">
      <i class="fa-regular fa-bell"></i>
      <span class="admin-topnav__notify-badge hidden" aria-hidden="true"></span>
    </button>
    <div class="admin-topnav__profile-wrap">
      <button type="button"
              class="admin-topnav__profile"
              data-admin-profile-toggle
              aria-haspopup="true"
              aria-expanded="false">
        <span class="admin-topnav__avatar" aria-hidden="true"><i class="fa-solid fa-user"></i></span>
        <span class="admin-topnav__name">Admin</span>
        <i class="fa-solid fa-chevron-down admin-topnav__caret"></i>
      </button>
      <div class="admin-profile-menu hidden" data-admin-profile-menu role="menu">
        <button type="button" class="admin-profile-menu__item" data-admin-logout role="menuitem">
          <i class="fa-solid fa-right-from-bracket" aria-hidden="true"></i>
          <span>Đăng xuất</span>
        </button>
      </div>
    </div>
  </div>
</header>
<script src="${pageContext.request.contextPath}/UTIL/admin-layout.js?v=20260615-2"></script>
