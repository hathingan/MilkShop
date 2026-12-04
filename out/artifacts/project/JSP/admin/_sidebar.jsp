<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
language="java" %> <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"
%> <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="activeMenu" value="${empty param.active ? '' : param.active}" />
<c:set
  var="productsOpen"
  value="${activeMenu eq 'products' or fn:startsWith(activeMenu, 'products-')}"
/>
<c:set var="inventoryOpen" value="${fn:startsWith(activeMenu, 'inventory-')}" />

<aside class="sidebar">
  <div class="brand">
    <i class="fa-solid fa-shield-halved"></i>
    <span>Trang quản lý</span>
  </div>
  <nav class="menu">
    <%-- DashBoard--%>
    <a
      class="menu-item ${activeMenu eq 'dashboard' ? 'active' : ''}"
      href="${pageContext.request.contextPath}/admin"
    >
      <i class="fa-solid fa-chart-line"></i>
      <span>Dashboard</span>
    </a>

  <%--  Nguoi dung--%>
<%--  <c:set var="isUsersSection" value="${param.active eq 'users-staff' || param.active eq 'users-customers'}" />--%>

  <div class="menu-group">
      <button class="menu-item menu-item-toggle ${usersOpen ? 'open active' : ''}"
              type="button" data-collapse="users">
      <i class="fa-solid fa-users"></i>
      <span>Quản lý người dùng</span>
      <span class="menu-item-caret" aria-hidden="true">
      <i class="fa-solid fa-chevron-down"></i>
    </span>
    </button>

      <div class="submenu ${usersOpen ? 'submenu-open' : ''}"
           data-collapse-target="users"
           style="${usersOpen ? 'display: block;' : ''}">

          <c:if test="${not empty sessionScope.auth and fn:trim(fn:toLowerCase(sessionScope.auth.role)) eq 'admin'}">
          <a class="submenu-item ${activeMenu eq 'users-staff' ? 'active' : ''}"
             href="${pageContext.request.contextPath}/admin/staff?active=users-staff">
              Nhân viên
          </a>
          </c:if>

          <a class="submenu-item ${activeMenu eq 'users-customers' ? 'active' : ''}"
             href="${pageContext.request.contextPath}/admin/customer?active=users-customers">
              Khách hàng
          </a>
      </div>
  </div>

    <%-- San Pham--%>
    <div class="menu-group">
      <button
        class="menu-item menu-item-toggle ${productsOpen ? 'open active' : ''}"
        type="button"
        data-collapse="products"
      >
        <i class="fa-solid fa-box"></i>
        <span>Quản lý sản phẩm</span>
        <span class="menu-item-caret" aria-hidden="true">
          <i class="fa-solid fa-chevron-down"></i>
        </span>
      </button>
      <div
        class="submenu ${productsOpen ? 'submenu-open' : ''}"
        data-collapse-target="products"
      >
        <a
          class="submenu-item ${activeMenu eq 'products-categories' ? 'active' : ''}"
          href="${pageContext.request.contextPath}/admin/product-categories"
        >
          Danh mục & Thương hiệu
        </a>
        <a
          class="submenu-item ${activeMenu eq 'products' ? 'active' : ''}"
          href="${pageContext.request.contextPath}/admin/products"
        >
          Quản lý sản phẩm
        </a>

<%--        <a--%>
<%--          class="submenu-item ${activeMenu eq 'flash-sell' ? 'active' : ''}"--%>
<%--          href="${pageContext.request.contextPath}/admin/flash-sell"--%>
<%--        >--%>
<%--          Flash Sell--%>
<%--        </a>--%>
      </div>
    </div>

    <%-- Don Hang--%>
    <a
      class="menu-item ${activeMenu eq 'orders' ? 'active' : ''}"
      href="${pageContext.request.contextPath}/admin/orders"
    >
      <i class="fa-solid fa-receipt"></i>
      <span>Đơn hàng</span>
    </a>

    <%-- Khuyen Mai--%>
<%--    <a class="menu-item" href="javascript:void(0)">--%>
<%--      <i class="fa-solid fa-wallet"></i>--%>
<%--      <span>Khuyến mãi</span>--%>
<%--    </a>--%>

    <%--Quan ly ton kho--%>
<%--    <div class="menu-group">--%>
<%--      <button--%>
<%--        class="menu-item menu-item-toggle ${inventoryOpen ? 'open active' : ''}"--%>
<%--        type="button"--%>
<%--        data-collapse="inventory"--%>
<%--      >--%>
<%--        <i class="fa-solid fa-warehouse"></i>--%>
<%--        <span>Quản lý tồn kho</span>--%>
<%--        <span class="menu-item-caret" aria-hidden="true">--%>
<%--          <i class="fa-solid fa-chevron-down"></i>--%>
<%--        </span>--%>
<%--      </button>--%>
<%--      <div--%>
<%--        class="submenu ${inventoryOpen ? 'submenu-open' : ''}"--%>
<%--        data-collapse-target="inventory"--%>
<%--      >--%>
<%--        <a--%>
<%--          class="submenu-item ${activeMenu eq 'inventory-overview' ? 'active' : ''}"--%>
<%--          href="${pageContext.request.contextPath}/admin/inventory-overview"--%>
<%--        >--%>
<%--          Tổng quan tồn kho--%>
<%--        </a>--%>
<%--        <a--%>
<%--          class="submenu-item ${activeMenu eq 'inventory-management' ? 'active' : ''}"--%>
<%--          href="${pageContext.request.contextPath}/admin/inventory"--%>
<%--        >--%>
<%--          Quản lý tồn kho--%>
<%--        </a>--%>
<%--        <a--%>
<%--          class="submenu-item ${activeMenu eq 'inventory-import' ? 'active' : ''}"--%>
<%--          href="${pageContext.request.contextPath}/admin/inventory-import"--%>
<%--        >--%>
<%--          Nhập hàng--%>
<%--        </a>--%>
<%--        <a--%>
<%--          class="submenu-item ${activeMenu eq 'inventory-analytics' ? 'active' : ''}"--%>
<%--          href="${pageContext.request.contextPath}/admin/sales-analysis?active=inventory-analytics"--%>
<%--        >--%>
<%--          Phân tích bán hàng--%>
<%--        </a>--%>
<%--      </div>--%>
<%--    </div>--%>
  </nav>
</aside>

<script>
  (function () {
    const toggles = document.querySelectorAll(".menu-item-toggle");
    toggles.forEach(function (btn) {
      btn.addEventListener("click", function () {
        const targetName = btn.getAttribute("data-collapse");
        const submenu = btn.parentElement.querySelector(
          '[data-collapse-target="' + targetName + '"]',
        );
        const isOpen = btn.classList.contains("open");
        btn.classList.toggle("open");
        if (submenu) {
          submenu.classList.toggle("submenu-open");
        }
        if (!isOpen) {
          toggles.forEach(function (otherBtn) {
            if (otherBtn === btn) {
              return;
            }
            const otherTarget = otherBtn.getAttribute("data-collapse");
            const otherSubmenu = otherBtn.parentElement.querySelector(
              '[data-collapse-target="' + otherTarget + '"]',
            );
            otherBtn.classList.remove("open");
            if (otherSubmenu) {
              otherSubmenu.classList.remove("submenu-open");
            }
          });
        }
      });
    });
  })();
</script>
