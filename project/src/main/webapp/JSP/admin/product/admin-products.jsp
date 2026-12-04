<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin - Quản lý sản phẩm</title>
    <link
      href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap"
      rel="stylesheet"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/admin/product/admin-products.css"
    />
    <link
      rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"
    />
  </head>

  <body>
    <div class="admin-layout">
      <jsp:include page="../_sidebar.jsp">
        <jsp:param name="active" value="products" />
      </jsp:include>

      <section class="main products-page">
        <jsp:include page="../_topnav.jsp"/>
        <div class="products-container">
          <header class="topbar">
            <div class="topbar-title">
              <h1>Quản lý sản phẩm</h1>
            </div>
            <div class="actions">
              <a href="${pageContext.request.contextPath}/admin/products/create"
                 class="btn btn-danger">
                <i class="fa-solid fa-plus"></i> Thêm sản phẩm
              </a>
            </div>
          </header>

          <form class="products-filter-bar" method="get" action="${pageContext.request.contextPath}/admin/products">
            <div class="search-input-wrap">
              <input type="text" name="q" value="${searchKeyword}" placeholder="Tìm kiếm sản phẩm..." />
            </div>
            <select class="filter-select" name="categoryId">
              <option value="">Danh mục</option>
              <c:forEach var="c" items="${categories}">
                <option value="${c.id}" <c:if test="${selectedCategoryId == c.id}">selected</c:if>>
                  ${c.name}
                </option>
              </c:forEach>
            </select>
            <select class="filter-select" name="status">
              <option value="" <c:if test="${empty selectedStatus}">selected</c:if>>Trạng thái: Tất cả</option>
              <option value="in_stock" <c:if test="${selectedStatus == 'in_stock'}">selected</c:if>>Còn hàng</option>
              <option value="low_stock" <c:if test="${selectedStatus == 'low_stock'}">selected</c:if>>Sắp hết hàng</option>
              <option value="out_stock" <c:if test="${selectedStatus == 'out_stock'}">selected</c:if>>Hết hàng</option>
            </select>
            <input type="hidden" name="pageSize" value="${pageSize}" />
            <button class="btn-search" type="submit">
              <i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm
            </button>
          </form>

          <div class="panel">
            <div class="panel-toolbar">
              <div class="tools-left">
                <i
                  class="fa-solid fa-box-open"
                  style="font-size: 16px; margin-right: 4px"
                ></i>
                <span style="font-weight: 600; font-size: 15px; color: #111827">
                  <c:out value="${productCount}" />
                </span>
                sản phẩm
              </div>
            </div>

            <div class="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Sản phẩm</th>
                    <th>Giá</th>
                    <th>Thương hiệu</th>
                    <th>Tồn kho</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  <c:if test="${empty products}">
                    <tr>
                      <td colspan="6" style="text-align: center; padding: 24px; color: #6b7280;">
                        Chưa có sản phẩm nào.
                      </td>
                    </tr>
                  </c:if>
                  <c:forEach var="p" items="${products}">
                    <tr>
                      <td>
                        <div class="product-cell">
                          <c:choose>
                            <c:when test="${not empty p.img}">
                              <img
                                src="${p.img}"
                                alt="${p.name}"
                                class="product-img"
                              />
                            </c:when>
                            <c:otherwise>
                              <img
                                src="${pageContext.request.contextPath}/images/logo/logo.png"
                                alt="${p.name}"
                                class="product-img"
                              />
                            </c:otherwise>
                          </c:choose>
                          <div class="product-info">
                            <h4 class="product-name">${p.name}</h4>
                            <p class="product-sku">#${p.id}</p>
                          </div>
                        </div>
                      </td>
                      <td><span class="price-text"><f:formatNumber value="${p.price}" pattern="#,##0"/>₫</span></td>
                      <td><span class="brand-text">${p.brand}</span></td>
                      <td><span class="stock-text">${p.quantity}</span></td>
                      <td>
                        <c:choose>
                          <c:when test="${p.quantity gt 0 && p.quantity le 5}">
                            <span class="badge badge-low-stock">Sắp hết hàng</span>
                          </c:when>
                          <c:when test="${p.quantity gt 5}">
                            <span class="badge badge-in-stock">Còn hàng</span>
                          </c:when>
                          <c:otherwise>
                            <span class="badge badge-out-stock">Hết hàng</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td>
                        <div class="table-actions">
                          <a class="btn-action btn-edit" href="${pageContext.request.contextPath}/admin/products/edit?id=${p.id}">
                            <i class="fa-solid fa-pen"></i> Sửa
                          </a>
<%--                          <form action="${pageContext.request.contextPath}/admin/products/delete" method="post">--%>
<%--                            <input type="hidden" name="id" value="${p.id}" />--%>
<%--                            <button class="btn-action btn-delete" type="submit">--%>
<%--                              <i class="fa-solid fa-trash"></i> Xóa--%>
<%--                            </button>--%>
<%--                          </form>--%>

                          <form action="${pageContext.request.contextPath}/admin/products/delete"
                                method="post"
                                onsubmit="return confirm('Bạn có chắc chắn muốn xóa sản phẩm này không?');">

                            <input type="hidden" name="id" value="${p.id}" />

                            <button class="btn-action btn-delete" type="submit">
                              <i class="fa-solid fa-trash"></i> Xóa
                            </button>
                          </form>
                        </div>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>

            <!-- Panel Footer -->
            <div class="panel-footer">
              <div class="footer-stats">
                Hiển thị <strong style="color: #1f2937">${startItem}–${endItem}</strong> / ${productCount} sản phẩm
              </div>
              <div class="pagination-controls">
                <div class="pagination-pages">
                  <c:if test="${totalPages > 1}">
                    <c:if test="${currentPage > 1}">
                      <c:url var="prevPageUrl" value="${baseListPath}">
                        <c:param name="page" value="${currentPage - 1}" />
                        <c:param name="pageSize" value="${pageSize}" />
                        <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}" /></c:if>
                        <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}" /></c:if>
                        <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}" /></c:if>
                      </c:url>
                      <a class="page-btn" href="${prevPageUrl}">
                        <i class="fa-solid fa-angles-left"></i>
                      </a>
                    </c:if>

                    <c:forEach begin="1" end="${totalPages}" var="i">
                      <c:choose>
                        <c:when test="${i == currentPage}">
                          <span class="page-btn active">${i}</span>
                        </c:when>
                        <c:when test="${i == 1 || i == totalPages || (i >= currentPage-2 && i <= currentPage+2)}">
                          <c:url var="pageUrl" value="${baseListPath}">
                            <c:param name="page" value="${i}" />
                            <c:param name="pageSize" value="${pageSize}" />
                            <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}" /></c:if>
                            <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}" /></c:if>
                            <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}" /></c:if>
                          </c:url>
                          <a class="page-btn" href="${pageUrl}">${i}</a>
                        </c:when>
                        <c:when test="${i == currentPage-3 || i == currentPage+3}">
                          <span class="page-btn" style="cursor:default;opacity:0.6">...</span>
                        </c:when>
                      </c:choose>
                    </c:forEach>

                    <c:if test="${currentPage < totalPages}">
                      <c:url var="nextPageUrl" value="${baseListPath}">
                        <c:param name="page" value="${currentPage + 1}" />
                        <c:param name="pageSize" value="${pageSize}" />
                        <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}" /></c:if>
                        <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}" /></c:if>
                        <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}" /></c:if>
                      </c:url>
                      <a class="page-btn" href="${nextPageUrl}">
                        <i class="fa-solid fa-angles-right"></i>
                      </a>
                    </c:if>
                  </c:if>
                </div>
                <form class="page-size-wrap" method="get" action="${pageContext.request.contextPath}/admin/products">
                  <i class="fa-solid fa-bars" style="color: #9ca3af"></i>
                  <input type="hidden" name="q" value="${searchKeyword}" />
                  <input type="hidden" name="categoryId" value="${selectedCategoryId}" />
                  <input type="hidden" name="status" value="${selectedStatus}" />
                  <input type="hidden" name="page" value="1" />
                  <select class="page-size-select" name="pageSize" onchange="this.form.submit()">
                    <option value="10" <c:if test="${pageSize == 10}">selected</c:if>>10</option>
                    <option value="20" <c:if test="${pageSize == 20}">selected</c:if>>20</option>
                    <option value="50" <c:if test="${pageSize == 50}">selected</c:if>>50</option>
                  </select>
                </form>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>

  </body>
</html>
