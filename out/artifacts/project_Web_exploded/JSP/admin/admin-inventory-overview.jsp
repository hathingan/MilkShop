<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Admin - Tổng quan tồn kho</title>
  <link rel="preconnect" href="https://fonts.googleapis.com" />
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
  <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-inventory-overview.css" />
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
</head>
<body>
<div class="admin-layout">
  <jsp:include page="_sidebar.jsp">
    <jsp:param name="active" value="inventory-overview" />
  </jsp:include>

  <section class="main inventory-page">
    <jsp:include page="_topnav.jsp"/>

    <%-- ── HEADER ─────────────────────────────────────────────────────── --%>
    <div class="inventory-page__header">
      <div>
        <h1>Tổng quan tồn kho</h1>
        <p class="header-sub">Năm ${chartYear} · Ẩn tháng tương lai để tránh hiển thị số 0 giả</p>
      </div>
      <a href="${pageContext.request.contextPath}/admin/inventory" class="btn btn-light">
        <i class="fa-solid fa-list-ul"></i> Xem chi tiết tồn kho
      </a>
    </div>

    <%-- ── KPI CARDS ───────────────────────────────────────────────────── --%>
    <div class="kpi-grid">
      <article class="kpi-card">
        <div class="kpi-card__icon icon-primary">
          <i class="fa-solid fa-layer-group"></i>
        </div>
        <div class="kpi-card__content">
          <p>Tổng biến thể</p>
          <strong>
            <f:formatNumber value="${summary.totalVariants}" pattern="#,##0" />
          </strong>
        </div>
      </article>

      <article class="kpi-card">
        <div class="kpi-card__icon icon-indigo">
          <i class="fa-solid fa-boxes-stacked"></i>
        </div>
        <div class="kpi-card__content">
          <p>Tổng tồn kho</p>
          <strong>
            <f:formatNumber value="${summary.totalStock}" pattern="#,##0" />
          </strong>
        </div>
      </article>

      <article class="kpi-card warning">
        <div class="kpi-card__icon icon-amber">
          <i class="fa-solid fa-triangle-exclamation"></i>
        </div>
        <div class="kpi-card__content">
          <p>Sắp hết hàng</p>
          <strong>${summary.lowStock}</strong>
        </div>
      </article>

      <article class="kpi-card danger">
        <div class="kpi-card__icon icon-red">
          <i class="fa-solid fa-circle-xmark"></i>
        </div>
        <div class="kpi-card__content">
          <p>Hết hàng</p>
          <strong>${summary.outOfStock}</strong>
        </div>
      </article>

      <article class="kpi-card">
        <div class="kpi-card__icon icon-emerald">
          <i class="fa-solid fa-coins"></i>
        </div>
        <div class="kpi-card__content">
          <p>Giá trị tồn kho</p>
          <strong>${totalValueFormatted}</strong>
        </div>
      </article>
    </div>

    <div class="inventory-secondary">

      <%-- Cảnh báo tồn kho --%>
      <section class="panel-card alert-list">
        <header>
          <h3>Cảnh báo tồn kho</h3>
          <button type="button" class="card-toggle" data-collapse-target="low-stock-body" aria-expanded="true">
            <i class="fa-solid fa-chevron-up"></i> Thu gọn
          </button>
          <span class="tag">${fn:length(lowStockAlerts)} mục</span>
        </header>
        <div class="collapsible-content" id="low-stock-body">
          <c:choose>
            <c:when test="${empty lowStockAlerts}">
              <div class="empty-state">
                <i class="fa-solid fa-circle-check" style="color:#10b981;font-size:28px"></i>
                <p>Tất cả sản phẩm đều đủ hàng!</p>
              </div>
            </c:when>
            <c:otherwise>
              <ul>
                <c:forEach var="a" items="${lowStockAlerts}">
                  <li>
                    <div>
                      <strong>${a.product_name}</strong>
                      <c:choose>
                        <c:when test="${a.stock_quantity le 0}">
                          <span class="badge-out">Hết hàng</span>
                        </c:when>
                        <c:otherwise>
                          <span class="badge-low">Sắp hết</span>
                        </c:otherwise>
                      </c:choose>
                    </div>
                    <p>
                      <c:if test="${not empty a.weight}">${a.weight} · </c:if>
                      <c:if test="${not empty a.age_range}">${a.age_range} · </c:if>
                      Còn <strong>${a.stock_quantity}</strong> / tối thiểu ${a.min_stock}
                    </p>
                  </li>
                </c:forEach>
              </ul>
            </c:otherwise>
          </c:choose>
        </div>
      </section>

      <%-- Sản phẩm chậm luân chuyển --%>
      <section class="panel-card import-history-panel">
        <header>
          <h3>Lịch sử nhập hàng gần đây</h3>
          <span class="tag neutral">${recentImportWindowLabel}</span>
        </header>
        <div class="collapsible-content import-history">
          <c:choose>
            <c:when test="${empty recentImports}">
              <div class="empty-state">
                <i class="fa-solid fa-box-open" style="color:#94a3b8;font-size:28px"></i>
                <p>Chưa có lịch sử nhập hàng!</p>
              </div>
            </c:when>
            <c:otherwise>
              <ul class="import-history-list">
                <c:forEach var="r" items="${recentImports}">
                  <li>
                    <button type="button" class="import-receipt-button" data-import-modal="import-modal-${r.import_id}">
                      <span class="import-thumb ${r.importStatusClass}">
                        <c:if test="${not empty r.thumbnail_url}">
                          <c:choose>
                            <c:when test="${fn:startsWith(r.thumbnail_url, 'http://') or fn:startsWith(r.thumbnail_url, 'https://') or fn:startsWith(r.thumbnail_url, 'data:')}">
                              <img src="${r.thumbnail_url}" alt="${r.product_name}" onerror="this.style.display='none'"/>
                            </c:when>
                            <c:when test="${fn:startsWith(r.thumbnail_url, '/')}">
                              <img src="${pageContext.request.contextPath}${r.thumbnail_url}" alt="${r.product_name}" onerror="this.style.display='none'"/>
                            </c:when>
                            <c:otherwise>
                              <img src="${pageContext.request.contextPath}/${r.thumbnail_url}" alt="${r.product_name}" onerror="this.style.display='none'"/>
                            </c:otherwise>
                          </c:choose>
                        </c:if>
                        <i class="fa-solid fa-file-invoice"></i>
                      </span>
                      <div class="import-history__content">
                        <strong>${r.import_code}</strong>
                        <p>
                          <c:if test="${not empty r.supplier}">${r.supplier} · </c:if>
                          <f:formatNumber value="${r.item_count}" pattern="#,##0" /> mặt hàng ·
                          <f:formatNumber value="${r.total_quantity}" pattern="#,##0" /> hộp ·
                          <f:formatDate value="${r.import_date}" pattern="dd/MM/yyyy" />
                        </p>
                      </div>
                    </button>
                    <span class="import-status ${r.importStatusClass}">${r.importStatusLabel}</span>
                  </li>
                </c:forEach>
              </ul>
              <div class="pagination-wrapper">
                <nav class="pagination" aria-label="Phân trang lịch sử nhập hàng">
                  <button type="button" class="pagination-btn" id="importHistoryPrevBtn" aria-label="Trang trước">
                    <i class="fa-solid fa-chevron-left"></i>
                  </button>
                  <div id="importHistoryPages"></div>
                  <button type="button" class="pagination-btn" id="importHistoryNextBtn" aria-label="Trang sau">
                    <i class="fa-solid fa-chevron-right"></i>
                  </button>
                </nav>
              </div>
              <c:forEach var="r" items="${recentImports}">
                <div class="import-detail-modal" id="import-modal-${r.import_id}" aria-hidden="true">
                  <div class="import-detail-dialog" role="dialog" aria-modal="true" aria-labelledby="import-title-${r.import_id}">
                    <header class="import-detail-header">
                      <div>
                        <p>Thông tin chi tiết phiếu nhập</p>
                        <h2 id="import-title-${r.import_id}">${r.import_code}</h2>
                      </div>
                      <button type="button" class="import-detail-close" data-import-close aria-label="Đóng">
                        <i class="fa-solid fa-xmark"></i>
                      </button>
                    </header>

                    <div class="import-detail-meta">
                      <span><strong>Ngày nhập:</strong> <f:formatDate value="${r.import_date}" pattern="dd/MM/yyyy" /></span>
                      <span><strong>Trạng thái:</strong> ${r.importStatusLabel}</span>
                      <span><strong>Người tạo:</strong> ID ${r.created_by}</span>
                      <c:if test="${not empty r.supplier}">
                        <span><strong>Nhà cung cấp:</strong> ${r.supplier}</span>
                      </c:if>
                    </div>

                    <div class="import-detail-table-wrap">
                      <table class="import-detail-table">
                        <thead>
                        <tr>
                          <th>STT</th>
                          <th>Tên sản phẩm</th>
                          <th>Số lượng</th>
                          <th>Đơn giá</th>
                          <th>Thành tiền</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${r.items}" varStatus="st">
                          <tr>
                            <td>${st.index + 1}</td>
                            <td class="import-detail-product">
                              <strong>${item.product_name}</strong>
                              <span>
                                <c:if test="${not empty item.weight}">${item.weight}</c:if>
                                <c:if test="${not empty item.weight and not empty item.age_range}"> · </c:if>
                                <c:if test="${not empty item.age_range}">${item.age_range}</c:if>
                              </span>
                            </td>
                            <td><f:formatNumber value="${item.quantity}" pattern="#,##0" /> hộp</td>
                            <td><f:formatNumber value="${item.unit_cost}" pattern="#,##0" />đ</td>
                            <td><f:formatNumber value="${item.line_total}" pattern="#,##0" />đ</td>
                          </tr>
                        </c:forEach>
                        </tbody>
                      </table>
                    </div>

                    <footer class="import-detail-footer">
                      <span>Tổng tiền phiếu nhập</span>
                      <strong><f:formatNumber value="${r.total_cost}" pattern="#,##0" />đ</strong>
                    </footer>
                  </div>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </section>
    </div>

    <%-- ── CHARTS ─────────────────────────────────────────────────────── --%>
    <div class="inventory-charts">
      <section class="chart-card category-card">
        <header>
          <div>
            <p>Phân bố tồn kho</p>
            <h2>Tồn kho theo danh mục</h2>
          </div>
        </header>
        <div class="category-bar-list">
          <c:choose>
            <c:when test="${empty stockByCategory}">
              <div class="empty-state">
                <i class="fa-solid fa-chart-column" style="color:#94a3b8;font-size:28px"></i>
                <p>Chưa có dữ liệu danh mục!</p>
              </div>
            </c:when>
            <c:otherwise>
              <c:forEach var="c" items="${stockByCategory}">
                <div class="category-bar-row">
                  <div class="category-bar__label">${c.category_name}</div>
                  <div class="category-bar__track">
                    <span class="category-bar__fill" style="width:${c.barPercent}%"></span>
                  </div>
                  <div class="category-bar__value"><f:formatNumber value="${c.total_stock}" pattern="#,##0" /> hộp</div>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </section>
    </div>

    <%-- ── TABLES ─────────────────────────────────────────────────────── --%>
    <div class="inventory-tables">
      <section class="table-card restock-card">
        <header>
          <div>
            <h3>Hàng sắp về & cần đặt thêm</h3>
            <p class="section-hint compact">Dự báo 14 ngày tới</p>
          </div>
        </header>
        <p class="section-hint">Danh sách này dùng tốc độ bán 90 ngày gần nhất để ước tính số ngày còn dùng được và ưu tiên đặt lại sớm.</p>
        <div class="collapsible-content">
          <c:choose>
            <c:when test="${empty restockSuggestions}">
              <div class="empty-state"><p>Không có sản phẩm cần đặt thêm!</p></div>
            </c:when>
            <c:otherwise>
              <table>
                <thead>
                  <tr>
                    <th class="product-column">Sản phẩm</th>
                    <th>Tồn hiện tại</th>
                    <th>Tốc độ bán/ngày</th>
                    <th>Còn dùng được</th>
                    <th>Trạng thái</th>
                    <th>Hành động</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="s" items="${restockSuggestions}">
                    <tr>
                      <td class="product-column">
                        ${s.product_name}
                        <div class="table-subline">
                          <c:if test="${not empty s.weight}">${s.weight} · </c:if>
                          <c:if test="${not empty s.age_range}">${s.age_range}</c:if>
                        </div>
                      </td>
                      <td><span class="stock-number ${s.total_stock le 0 ? 'danger' : ''}"><f:formatNumber value="${s.total_stock}" pattern="#,##0" /></span></td>
                      <td><span class="speed-number">${s.dailySalesLabel}</span></td>
                      <td><span class="remaining-number ${s.total_stock le 0 ? 'danger' : ''}">${s.remainingLabel}</span></td>
                      <td><span class="status-pill ${s.statusClass}">${s.statusLabel}</span></td>
                      <td><a href="#" class="restock-action ${s.actionClass}" data-product-name="${fn:escapeXml(s.product_name)}" onclick="event.preventDefault(); window.location.href='${pageContext.request.contextPath}/admin/inventory-import?productName=' + encodeURIComponent(this.getAttribute('data-product-name'));">${s.actionLabel}</a></td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </c:otherwise>
          </c:choose>
        </div>
      </section>
    </div>

  </section>
</div>

<script>
  // ── Collapsible lower cards ─────────────────────────────────────────────
  (function () {
    const buttons = document.querySelectorAll("[data-collapse-target]");
    buttons.forEach(button => {
      const targetId = button.getAttribute("data-collapse-target");
      const content = targetId ? document.getElementById(targetId) : null;
      if (!content) return;

      button.addEventListener("click", () => {
        const isCollapsed = content.classList.toggle("is-collapsed");
        button.setAttribute("aria-expanded", String(!isCollapsed));
        button.innerHTML = isCollapsed
          ? '<i class="fa-solid fa-chevron-down"></i> Mở rộng'
          : '<i class="fa-solid fa-chevron-up"></i> Thu gọn';
      });
    });
  })();

  (function () {
    const openers = document.querySelectorAll("[data-import-modal]");

    function openModal(id) {
      const modal = document.getElementById(id);
      if (!modal) return;
      modal.classList.add("is-open");
      modal.setAttribute("aria-hidden", "false");
      document.body.style.overflow = "hidden";
    }

    function closeModal(modal) {
      if (!modal) return;
      modal.classList.remove("is-open");
      modal.setAttribute("aria-hidden", "true");
      document.body.style.overflow = "";
    }

    openers.forEach(function (opener) {
      opener.addEventListener("click", function () {
        openModal(opener.getAttribute("data-import-modal"));
      });
      opener.addEventListener("keydown", function (event) {
        if (event.key === "Enter" || event.key === " ") {
          event.preventDefault();
          openModal(opener.getAttribute("data-import-modal"));
        }
      });
    });

    document.querySelectorAll(".import-detail-modal").forEach(function (modal) {
      modal.addEventListener("click", function (event) {
        if (event.target === modal || event.target.closest("[data-import-close]")) {
          closeModal(modal);
        }
      });
    });

    document.addEventListener("keydown", function (event) {
      if (event.key !== "Escape") return;
      closeModal(document.querySelector(".import-detail-modal.is-open"));
    });
  })();

  // ── Import History Pagination ───────────────────────────────────────────
  (function () {
    const itemsPerPage = 5;
    let currentPage = 1;
    
    const listItems = Array.from(document.querySelectorAll(".import-history-list > li"));
    const totalPages = Math.ceil(listItems.length / itemsPerPage);
    
    const prevBtn = document.getElementById("importHistoryPrevBtn");
    const nextBtn = document.getElementById("importHistoryNextBtn");
    const pagesContainer = document.getElementById("importHistoryPages");
    
    // Kiểm tra xem các element có tồn tại không
    if (!prevBtn || !nextBtn || !pagesContainer) {
      console.log("Pagination elements not found");
      return;
    }
    
    if (!listItems.length) {
      // Ẩn phân trang nếu không có item
      const paginationWrapper = document.querySelector(".import-history .pagination-wrapper");
      if (paginationWrapper) paginationWrapper.style.display = "none";
      return;
    }
    
    console.log("Total items:", listItems.length, "Total pages:", totalPages);
    
    if (totalPages <= 1) {
      // Ẩn phân trang nếu chỉ có 1 trang
      const paginationWrapper = document.querySelector(".import-history .pagination-wrapper");
      if (paginationWrapper) paginationWrapper.style.display = "none";
      return;
    }
    
    function showPage(page) {
      currentPage = page;
      
      // Ẩn tất cả items
      listItems.forEach((item, index) => {
        const itemPage = Math.floor(index / itemsPerPage) + 1;
        item.style.display = itemPage === currentPage ? "" : "none";
      });
      
      // Cập nhật nút prev/next
      prevBtn.disabled = currentPage === 1;
      nextBtn.disabled = currentPage === totalPages;
      
      // Render page numbers
      renderPageNumbers();
    }
    
    function renderPageNumbers() {
      pagesContainer.innerHTML = "";
      
      const maxVisiblePages = 5;
      let startPage = Math.max(1, currentPage - Math.floor(maxVisiblePages / 2));
      let endPage = Math.min(totalPages, startPage + maxVisiblePages - 1);
      
      if (endPage - startPage < maxVisiblePages - 1) {
        startPage = Math.max(1, endPage - maxVisiblePages + 1);
      }
      
      // Trang đầu và dấu ...
      if (startPage > 1) {
        const firstPageBtn = createPageButton(1);
        pagesContainer.appendChild(firstPageBtn);
        
        if (startPage > 2) {
          const ellipsis = document.createElement("span");
          ellipsis.className = "pagination-ellipsis";
          ellipsis.textContent = "...";
          pagesContainer.appendChild(ellipsis);
        }
      }
      
      // Các trang ở giữa
      for (let i = startPage; i <= endPage; i++) {
        const pageBtn = createPageButton(i);
        pagesContainer.appendChild(pageBtn);
      }
      
      // Dấu ... và trang cuối
      if (endPage < totalPages) {
        if (endPage < totalPages - 1) {
          const ellipsis = document.createElement("span");
          ellipsis.className = "pagination-ellipsis";
          ellipsis.textContent = "...";
          pagesContainer.appendChild(ellipsis);
        }
        
        const lastPageBtn = createPageButton(totalPages);
        pagesContainer.appendChild(lastPageBtn);
      }
    }
    
    function createPageButton(pageNum) {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "pagination-page" + (pageNum === currentPage ? " active" : "");
      btn.textContent = pageNum;
      btn.setAttribute("aria-label", "Trang " + pageNum);
      btn.setAttribute("aria-current", pageNum === currentPage ? "page" : "false");
      
      btn.addEventListener("click", () => {
        showPage(pageNum);
      });
      
      return btn;
    }
    
    if (prevBtn && nextBtn) {
      prevBtn.addEventListener("click", () => {
        if (currentPage > 1) {
          showPage(currentPage - 1);
        }
      });
      
      nextBtn.addEventListener("click", () => {
        if (currentPage < totalPages) {
          showPage(currentPage + 1);
        }
      });
    }
    
    // Hiển thị trang đầu tiên
    showPage(1);
  })();
</script>
</body>
</html>
