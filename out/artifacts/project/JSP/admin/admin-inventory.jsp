<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Admin — Quản lý tồn kho</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-inventory.css"/>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"/>
</head>
<body>
<div class="admin-layout">

  <jsp:include page="_sidebar.jsp">
    <jsp:param name="active" value="inventory-management"/>
  </jsp:include>

  <section class="main inv-page">
    <jsp:include page="_topnav.jsp"/>

    <%-- Header --%>
    <div class="inv-header">
      <div>
        <h1><i class="fa-solid fa-warehouse"></i> Quản lý tồn kho</h1>
        <p class="inv-subtitle">Theo dõi và điều chỉnh số lượng tồn kho theo từng biến thể sản phẩm</p>
      </div>
    </div>

    <%-- KPI Cards --%>
    <div class="inv-kpi-row">
      <div class="inv-kpi">
        <div class="inv-kpi__icon inv-kpi__icon--blue"><i class="fa-solid fa-boxes-stacked"></i></div>
        <div>
          <p>Tổng biến thể</p>
          <strong>${summary.totalVariants}</strong>
        </div>
      </div>
      <div class="inv-kpi">
        <div class="inv-kpi__icon inv-kpi__icon--green"><i class="fa-solid fa-cubes"></i></div>
        <div>
          <p>Tổng tồn kho</p>
          <strong><f:formatNumber value="${summary.totalStock}" pattern="#,##0"/></strong>
        </div>
      </div>
      <div class="inv-kpi inv-kpi--warn">
        <div class="inv-kpi__icon inv-kpi__icon--amber"><i class="fa-solid fa-triangle-exclamation"></i></div>
        <div>
          <p>Sắp hết hàng</p>
          <strong>${summary.lowStock}</strong>
        </div>
      </div>
      <div class="inv-kpi inv-kpi--danger">
        <div class="inv-kpi__icon inv-kpi__icon--red"><i class="fa-solid fa-circle-xmark"></i></div>
        <div>
          <p>Hết hàng</p>
          <strong>${summary.outOfStock}</strong>
        </div>
      </div>
      <div class="inv-kpi">
        <div class="inv-kpi__icon inv-kpi__icon--purple"><i class="fa-solid fa-coins"></i></div>
        <div>
          <p>Giá trị tồn kho</p>
          <strong><f:formatNumber value="${summary.totalValue}" pattern="#,##0"/>₫</strong>
        </div>
      </div>
    </div>

    <%-- Filter bar --%>
    <div class="inv-card">
      <form class="inv-filter" method="get" action="${pageContext.request.contextPath}/admin/inventory">
        <div class="inv-search">
          <i class="fa-solid fa-magnifying-glass"></i>
          <input type="text" name="q" value="${keyword}" placeholder="Tìm tên sản phẩm..."/>
        </div>

        <select name="categoryId">
          <option value="">Tất cả danh mục</option>
          <c:forEach var="cat" items="${categories}">
            <option value="${cat.id}" ${selectedCat == cat.id ? 'selected' : ''}>${cat.name}</option>
          </c:forEach>
        </select>

        <select name="brandId">
          <option value="">Tất cả thương hiệu</option>
          <c:forEach var="br" items="${brands}">
            <option value="${br.id}" ${selectedBrand == br.id ? 'selected' : ''}>${br.name}</option>
          </c:forEach>
        </select>

        <select name="stock">
          <option value="" ${stockFilter == '' ? 'selected' : ''}>Tất cả trạng thái</option>
          <option value="ok"  ${stockFilter == 'ok'  ? 'selected' : ''}>✅ Còn hàng</option>
          <option value="low" ${stockFilter == 'low' ? 'selected' : ''}>⚠️ Sắp hết</option>
          <option value="out" ${stockFilter == 'out' ? 'selected' : ''}>❌ Hết hàng</option>
        </select>

        <button class="btn btn-primary" type="submit">
          <i class="fa-solid fa-filter"></i> Lọc
        </button>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/inventory">
          <i class="fa-solid fa-rotate"></i> Reset
        </a>
      </form>

      <%-- Bảng tồn kho --%>
      <div class="inv-table-wrap">
        <table class="inv-table">
          <thead>
            <tr>
              <th>Sản phẩm</th>
              <th>Danh mục</th>
              <th>Thương hiệu</th>
              <th>Biến thể</th>
              <th>Tồn kho</th>
              <th>Ngưỡng tối thiểu</th>
              <th>Đã bán</th>
              <th>Trạng thái</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            <c:choose>
              <c:when test="${empty items}">
                <tr>
                  <td colspan="9" class="inv-empty">
                    <i class="fa-solid fa-box-open"></i>
                    <p>Không tìm thấy sản phẩm nào.</p>
                  </td>
                </tr>
              </c:when>
              <c:otherwise>
                <c:forEach var="item" items="${items}">
                  <c:set var="qty"    value="${item.stock_quantity != null ? item.stock_quantity : 0}"/>
                  <c:set var="minQty" value="${item.min_stock != null ? item.min_stock : 5}"/>
                  <tr class="${qty <= 0 ? 'row-out' : qty <= minQty ? 'row-low' : ''}">

                    <%-- Sản phẩm --%>
                    <td>
                      <div class="inv-product-cell">
                        <c:choose>
                          <c:when test="${not empty item.thumbnail_url}">
                            <img src="${item.thumbnail_url}" alt="${item.product_name}"/>
                          </c:when>
                          <c:otherwise>
                            <div class="inv-img-placeholder"><i class="fa-solid fa-image"></i></div>
                          </c:otherwise>
                        </c:choose>
                        <span class="inv-product-name">${item.product_name}</span>
                      </div>
                    </td>

                    <td>${item.category_name}</td>
                    <td>${item.brand_name}</td>

                    <%-- Biến thể --%>
                    <td>
                      <span class="inv-variant-tag">
                        <c:if test="${not empty item.weight}">${item.weight}</c:if>
                        <c:if test="${not empty item.weight and not empty item.age_range}"> · </c:if>
                        <c:if test="${not empty item.age_range}">${item.age_range}</c:if>
                      </span>
                    </td>

                    <%-- Tồn kho --%>
                    <td>
                      <span class="inv-qty ${qty <= 0 ? 'inv-qty--out' : qty <= minQty ? 'inv-qty--low' : 'inv-qty--ok'}">
                        <f:formatNumber value="${qty}" pattern="#,##0"/>
                      </span>
                    </td>

                    <td>${minQty}</td>

                    <%-- Đã bán --%>
                    <td>
                      <f:formatNumber value="${item.sold_count != null ? item.sold_count : 0}" pattern="#,##0"/>
                    </td>

                    <%-- Trạng thái --%>
                    <td>
                      <c:choose>
                        <c:when test="${qty <= 0}">
                          <span class="inv-badge inv-badge--out">Hết hàng</span>
                        </c:when>
                        <c:when test="${qty <= minQty}">
                          <span class="inv-badge inv-badge--low">Sắp hết</span>
                        </c:when>
                        <c:otherwise>
                          <span class="inv-badge inv-badge--ok">Còn hàng</span>
                        </c:otherwise>
                      </c:choose>
                    </td>

                    <%-- Thao tác --%>
                    <td>
                      <button class="btn btn-sm btn-outline js-adjust-btn"
                              data-id="${item.variant_id}"
                              data-name="${item.product_name}"
                              data-qty="${qty}"
                              title="Điều chỉnh tồn kho">
                        <i class="fa-solid fa-pen-to-square"></i> Điều chỉnh
                      </button>
                    </td>

                  </tr>
                </c:forEach>
              </c:otherwise>
            </c:choose>
          </tbody>
        </table>
      </div>

      <%-- Pagination --%>
      <c:if test="${totalPages > 1}">
        <div class="inv-pagination">
          <span class="inv-page-info">${totalItems} sản phẩm · Trang ${currentPage}/${totalPages}</span>
          <div class="inv-page-btns">
            <c:if test="${currentPage > 1}">
              <a class="page-btn" href="?page=${currentPage-1}&q=${keyword}&categoryId=${selectedCat}&brandId=${selectedBrand}&stock=${stockFilter}">
                <i class="fa-solid fa-angles-left"></i>
              </a>
            </c:if>
            <c:forEach begin="${startPage}" end="${endPage}" var="i">
              <a class="page-btn ${i == currentPage ? 'active' : ''}"
                 href="?page=${i}&q=${keyword}&categoryId=${selectedCat}&brandId=${selectedBrand}&stock=${stockFilter}">${i}</a>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
              <a class="page-btn" href="?page=${currentPage+1}&q=${keyword}&categoryId=${selectedCat}&brandId=${selectedBrand}&stock=${stockFilter}">
                <i class="fa-solid fa-angles-right"></i>
              </a>
            </c:if>
          </div>
        </div>
      </c:if>
    </div>

  </section>
</div>

<%-- Modal điều chỉnh tồn kho --%>
<div class="inv-modal-backdrop" id="adjustModal" aria-hidden="true">
  <div class="inv-modal">
    <div class="inv-modal__header">
      <h2><i class="fa-solid fa-pen-to-square"></i> Điều chỉnh tồn kho</h2>
      <button type="button" class="inv-modal__close" id="closeAdjustModal">
        <i class="fa-solid fa-xmark"></i>
      </button>
    </div>
    <div class="inv-modal__body">
      <p class="inv-modal__product-name" id="adjustProductName"></p>
      <div class="inv-modal__current">
        Tồn kho hiện tại: <strong id="adjustCurrentQty"></strong>
      </div>
      <div class="inv-field">
        <label>Số lượng mới <span class="req">*</span></label>
        <input type="number" id="adjustQtyInput" min="0" placeholder="Nhập số lượng mới"/>
      </div>
      <div class="inv-field">
        <label>Ghi chú</label>
        <input type="text" id="adjustNoteInput" placeholder="Lý do điều chỉnh (tuỳ chọn)"/>
      </div>
      <div class="inv-modal__error" id="adjustError" style="display:none;"></div>
    </div>
    <div class="inv-modal__footer">
      <button type="button" class="btn btn-outline" id="cancelAdjustModal">Hủy</button>
      <button type="button" class="btn btn-primary" id="confirmAdjust">
        <i class="fa-solid fa-check"></i> Xác nhận
      </button>
    </div>
  </div>
</div>

<script>
(function () {
  var ctx = "${pageContext.request.contextPath}";
  var modal    = document.getElementById("adjustModal");
  var nameEl   = document.getElementById("adjustProductName");
  var curQtyEl = document.getElementById("adjustCurrentQty");
  var qtyInput = document.getElementById("adjustQtyInput");
  var noteInput= document.getElementById("adjustNoteInput");
  var errEl    = document.getElementById("adjustError");
  var currentVariantId = null;

  function openModal(btn) {
    currentVariantId = btn.getAttribute("data-id");
    nameEl.textContent   = btn.getAttribute("data-name");
    curQtyEl.textContent = btn.getAttribute("data-qty");
    qtyInput.value  = btn.getAttribute("data-qty");
    noteInput.value = "";
    errEl.style.display = "none";
    modal.classList.add("is-open");
    modal.setAttribute("aria-hidden", "false");
    qtyInput.focus();
  }

  function closeModal() {
    modal.classList.remove("is-open");
    modal.setAttribute("aria-hidden", "true");
    currentVariantId = null;
  }

  document.querySelectorAll(".js-adjust-btn").forEach(function (btn) {
    btn.addEventListener("click", function () { openModal(btn); });
  });

  document.getElementById("closeAdjustModal").addEventListener("click", closeModal);
  document.getElementById("cancelAdjustModal").addEventListener("click", closeModal);
  modal.addEventListener("click", function (e) { if (e.target === modal) closeModal(); });

  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape" && modal.classList.contains("is-open")) closeModal();
  });

  document.getElementById("confirmAdjust").addEventListener("click", function () {
    var qty = parseInt(qtyInput.value, 10);
    if (isNaN(qty) || qty < 0) {
      errEl.textContent = "Số lượng không hợp lệ (phải >= 0).";
      errEl.style.display = "block";
      return;
    }
    errEl.style.display = "none";

    var body = "action=adjust"
      + "&variantId=" + encodeURIComponent(currentVariantId)
      + "&quantity="  + encodeURIComponent(qty)
      + "&note="      + encodeURIComponent(noteInput.value);

    fetch(ctx + "/admin/inventory", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: body
    })
    .then(function (r) { return r.json(); })
    .then(function (data) {
      if (data.success) {
        closeModal();
        window.location.reload();
      } else {
        errEl.textContent = data.message || "Có lỗi xảy ra.";
        errEl.style.display = "block";
      }
    })
    .catch(function () {
      errEl.textContent = "Lỗi kết nối.";
      errEl.style.display = "block";
    });
  });
})();
</script>
</body>
</html>
