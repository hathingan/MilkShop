<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Admin - Flash Sale</title>

  <link
          href="https://fonts.googleapis.com/css2?family=Fraunces:opsz,wght@9..144,600;9..144,700&family=Manrope:wght@400;500;600;700&display=swap"
          rel="stylesheet"
  />

  <link
          rel="stylesheet"
          href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"
  />

  <link
          rel="stylesheet"
          href="${pageContext.request.contextPath}/CSS/admin/flash-sell/admin-flash-sell.css"
  />

  <link
          rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"
  />
</head>

<body>
<div class="admin-layout">

  <jsp:include page="../_sidebar.jsp">
    <jsp:param name="active" value="flash-sell" />
  </jsp:include>

  <section class="main flashsale-page">
    <jsp:include page="../_topnav.jsp"/>
    <div class="flashsale-container">

      <header class="flashsale-topbar">
        <div>


          <h1>Flash Sale</h1>

          <p class="flashsale-subtitle">
            Tạo các đợt giảm giá nhanh theo từng biến thể sản phẩm,
            tối ưu cho nhóm mẹ và bé.
          </p>
        </div>

        <div class="flashsale-top-actions">
          <button class="btn btn-outline" type="submit" form="flashsale-form">
            <i class="fa-regular fa-floppy-disk"></i>
            Lưu
          </button>


        </div>
      </header>

      <div class="flashsale-grid">

        <div class="flashsale-card">

          <div class="card-header">
            <div>
              <h2>Thông tin chương trình</h2>
              <p>Đặt tên, thời gian, trạng thái và thông điệp nhanh.</p>
            </div>

          </div>

          <div class="card-body form-grid">

            <div class="form-field">
              <label>Tên chương trình</label>

              <input type="text" name="campaignName" form="flashsale-form" placeholder="Flash Sale Mẹ & Bé" />
            </div>

            <div class="form-field">
              <label>Ngày bắt đầu</label>
              <input type="datetime-local" name="startTime" form="flashsale-form" />
            </div>

            <div class="form-field">
              <label>Ngày kết thúc</label>
              <input type="datetime-local" name="endTime" form="flashsale-form" />
            </div>

            <div class="form-field">
              <label>Trạng thái</label>

              <div class="toggle-wrap">
                <input type="checkbox" id="flashsale-status" name="isActive" form="flashsale-form" checked />

                <label for="flashsale-status">Đang kích hoạt</label>
              </div>
            </div>

            <div class="form-field full">
              <label>Mô tả ngắn</label>

                          <textarea
                            name="description"
                            form="flashsale-form"
                      rows="3"
                      placeholder="Ví dụ: Đợt giảm giá buổi sáng dành cho sữa bột cao cấp."
              ></textarea>
            </div>

          </div>
        </div>


      </div>

      <div class="flashsale-card">

        <div class="card-header">

          <div>
            <h2>Chọn sản phẩm</h2>

            <p>
              Lọc sản phẩm theo danh mục và thương hiệu để đưa vào flash sale.
            </p>
          </div>

          <div class="card-actions">

            <div class="pill">
              <i class="fa-solid fa-circle-check"></i>
              Đã chọn: <strong>0</strong>
            </div>

            <button class="btn btn-outline">
              <i class="fa-solid fa-list-check"></i>
              Chọn tất cả
            </button>

          </div>
        </div>

        <div class="card-body">

          <form class="filter-bar" method="get" action="${pageContext.request.contextPath}/admin/flash-sell">

            <div class="search-wrap">
              <i class="fa-solid fa-magnifying-glass"></i>

              <input
                      type="text"
                      name="q"
                      value="${searchKeyword}"
                      placeholder="Tìm theo tên sản phẩm sữa..."
              />
            </div>

            <select name="categoryId">
              <option value="">Danh mục</option>
              <c:forEach var="c" items="${categories}">
                <option value="${c.id}" <c:if test="${selectedCategoryId == c.id}">selected</c:if>>
                  ${c.name}
                </option>
              </c:forEach>
            </select>

            <select name="brandId">
              <option value="">Thương hiệu</option>
              <c:forEach var="b" items="${brands}">
                <option value="${b.id}" <c:if test="${selectedBrandId == b.id}">selected</c:if>>
                  ${b.name}
                </option>
              </c:forEach>
            </select>
            <input type="hidden" name="page" value="1" />
            <input type="hidden" name="pageSize" value="${pageSize}" />
            <button class="btn btn-outline" type="submit">
              <i class="fa-solid fa-filter"></i>
              Loc
            </button>
          </form>

          <div class="table-wrap">

            <table class="flashsale-table">

              <thead>
              <tr>
                <th>Sản phẩm</th>
                <th>SKU</th>
                <th>Biến thể</th>
                <th>Tồn kho</th>
                <th>Giá bán</th>
                <th>Thao tác</th>
              </tr>
              </thead>

              <tbody>

              <c:if test="${empty flashProducts}">
                <tr>
                  <td colspan="6" class="empty-row">
                    Chưa có sản phẩm.
                    Hãy tìm và chọn sản phẩm cần flash sale.
                  </td>
                </tr>
              </c:if>

              <c:forEach var="p" items="${flashProducts}">
                <tr>

                  <td>
                    <div class="product-cell">

                      <c:choose>
                        <c:when test="${not empty p.img}">
                          <img src="${p.img}" alt="${p.name}" />
                        </c:when>
                        <c:otherwise>
                          <img src="${pageContext.request.contextPath}/images/logo/logo.png" alt="${p.name}" />
                        </c:otherwise>
                      </c:choose>

                      <div>
                        <div class="product-name">${p.name}</div>
                        <div class="product-meta">${p.brand}</div>
                      </div>

                    </div>
                  </td>

                  <td>${p.sku}</td>

                  <td>${p.variantName}</td>

                  <td>${p.quantity}</td>

                  <td>
                    <f:formatNumber value="${p.price}" pattern="#,##0"/>
                    đ
                  </td>

                  <td>
                    <button
                      class="btn btn-link js-add-variant"
                      type="button"
                      data-name="${p.name}"
                      data-img="${p.img}"
                      data-sku="${p.sku}"
                      data-variant-id="${p.variantId}"
                      data-price="${p.price}"
                    >
                      Chỉnh biến thể
                    </button>
                  </td>

                </tr>
              </c:forEach>

              </tbody>
            </table>

          </div>
          <c:if test="${totalPages > 1}">
            <div class="flashsale-pagination">
              <c:if test="${currentPage > 1}">
                <c:url var="prevPageUrl" value="${baseListPath}">
                  <c:param name="page" value="${currentPage - 1}" />
                  <c:param name="pageSize" value="${pageSize}" />
                  <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}" /></c:if>
                  <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}" /></c:if>
                  <c:if test="${not empty selectedBrandId}"><c:param name="brandId" value="${selectedBrandId}" /></c:if>
                </c:url>
                <a class="page-btn" href="${prevPageUrl}">
                  <i class="fa-solid fa-angles-left"></i>
                </a>
              </c:if>

              <c:forEach var="i" begin="${startPage}" end="${endPage}">
                <c:url var="pageUrl" value="${baseListPath}">
                  <c:param name="page" value="${i}" />
                  <c:param name="pageSize" value="${pageSize}" />
                  <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}" /></c:if>
                  <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}" /></c:if>
                  <c:if test="${not empty selectedBrandId}"><c:param name="brandId" value="${selectedBrandId}" /></c:if>
                </c:url>
                <a class="page-btn ${currentPage == i ? 'active' : ''}" href="${pageUrl}">${i}</a>
              </c:forEach>

              <c:if test="${currentPage < totalPages}">
                <c:url var="nextPageUrl" value="${baseListPath}">
                  <c:param name="page" value="${currentPage + 1}" />
                  <c:param name="pageSize" value="${pageSize}" />
                  <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}" /></c:if>
                  <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}" /></c:if>
                  <c:if test="${not empty selectedBrandId}"><c:param name="brandId" value="${selectedBrandId}" /></c:if>
                </c:url>
                <a class="page-btn" href="${nextPageUrl}">
                  <i class="fa-solid fa-angles-right"></i>
                </a>
              </c:if>
            </div>
          </c:if>
        </div>
      </div>

      <div class="flashsale-card">

        <div class="card-header">

          <div>
            <h2>Cấu hình giá Flash Sale</h2>

            <p>
              Thiết lập giá khuyến mãi và giới hạn mua
              cho từng biến thể.
            </p>
          </div>

        </div>

        <div class="card-body">

          <div class="table-wrap">

            <table class="flashsale-table">

              <thead>
              <tr>
                <th>Chọn</th>
                <th>Biến thể</th>
                <th>Giá gốc</th>
                <th>Giá flash</th>
                <th>Tồn flash</th>
                <th>Giới hạn / đơn</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
              </thead>

              <tbody id="campaign-body">
                <tr id="campaign-empty">
                  <td colspan="8" class="empty-row">
                    Chưa có biến thể được thêm vào chương trình.
                  </td>
                </tr>
              </tbody>
            </table>

            <template id="campaign-row-template">
              <tr>
                <td>
                  <input type="checkbox" name="selectedVariants" form="flashsale-form" />
                  <input type="hidden" data-field="variantId" form="flashsale-form" value="" />
                </td>
                <td>
                  <div class="product-cell">
                    <img src="" alt="" />
                    <div>
                      <div class="product-name"></div>
                      <div class="product-meta"></div>
                    </div>
                  </div>
                </td>
                <td class="price-cell"></td>
                <td><input type="text" class="inline-input" data-field="salePrice" form="flashsale-form" value="" placeholder="Nhập giá flash" /></td>
                <td><input type="text" class="inline-input" data-field="flashStock" form="flashsale-form" value="" placeholder="Số lượng" /></td>
                <td><input type="text" class="inline-input" data-field="limitPerOrder" form="flashsale-form" value="" placeholder="Giới hạn" /></td>
                <td><span class="status-pill active">Đang bán</span></td>
                <td><button class="btn btn-link js-remove-variant" type="button">Xóa</button></td>
              </tr>
            </template>

          </div>
        </div>
      </div>

<%--      danh sach hien co--%>
      <div class="flashsale-card active-list-card">
        <div class="card-header">
          <div>
            <h2><i class="fa-solid fa-bolt" style="color:#e24b4b; margin-right:8px;"></i>Danh sách Flash Sale hiện có</h2>
            <p>Tất cả các sản phẩm đang hoặc đã được đưa vào chương trình Flash Sale.</p>
          </div>
          <div class="card-actions">
            <select id="statusFilter" class="status-filter-select">
              <option value="all">Tất cả trạng thái</option>
              <option value="active">Đang chạy</option>
              <option value="ended">Đã kết thúc</option>
            </select>
            <span class="pill">
              <i class="fa-solid fa-layer-group"></i>
              Tổng: <strong id="totalCount">${activeFlashItems.size()}</strong> mục
            </span>
          </div>
        </div>

        <div class="card-body">
          <div class="table-wrap">
            <table class="flashsale-table active-table">
              <thead>
                <tr>
                  <th>Sản phẩm</th>
                  <th>Biến thể</th>
                  <th>Giá gốc</th>
                  <th>Giá Flash</th>
                  <th>Giảm</th>
                  <th>Tồn / Đã bán</th>
                  <th>Thời gian</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                <c:choose>
                  <c:when test="${empty activeFlashItems}">
                    <tr>
                      <td colspan="9" class="empty-row">
                        <i class="fa-solid fa-inbox" style="font-size:2rem; opacity:0.3; display:block; margin-bottom:8px;"></i>
                        Chưa có sản phẩm nào trong Flash Sale.
                      </td>
                    </tr>
                  </c:when>
                  <c:otherwise>
                    <c:set var="lastDate" value="" />
                    <c:forEach var="item" items="${activeFlashItems}" varStatus="status">
                      <%-- Lấy ngày từ endTime --%>
                      <c:set var="currentDate" value="" />
                      <c:if test="${not empty item.endTime}">
                        <f:formatDate value="${item.endTime}" pattern="yyyy-MM-dd" var="currentDate"/>
                      </c:if>
                      
                      <%-- Kiểm tra xem có phải ngày mới không --%>
                      <c:set var="isNewDateGroup" value="${currentDate != lastDate and not empty currentDate}" />
                      
                      <tr class="active-row status-${item.statusLabel} ${isNewDateGroup ? 'date-group-start' : ''}">

                        <%-- Sản phẩm --%>
                        <td>
                          <div class="product-cell">
                            <c:choose>
                              <c:when test="${not empty item.img}">
                                <img src="${item.img}" alt="${item.name}" />
                              </c:when>
                              <c:otherwise>
                                <div class="img-placeholder"><i class="fa-solid fa-image"></i></div>
                              </c:otherwise>
                            </c:choose>
                            <div>
                              <div class="product-name">${item.name}</div>
                              <div class="product-meta">${item.brand} · ${item.sku}</div>
                            </div>
                          </div>
                        </td>

                        <%-- Biến thể --%>
                        <td><span class="variant-tag">${item.variantName}</span></td>

                        <%-- Giá gốc --%>
                        <td class="price-col">
                          <f:formatNumber value="${item.originalPrice}" pattern="#,##0"/>₫
                        </td>

                        <%-- Giá flash --%>
                        <td class="price-col flash-price">
                          <c:choose>
                            <c:when test="${not empty item.salePrice}">
                              <f:formatNumber value="${item.salePrice}" pattern="#,##0"/>₫
                            </c:when>
                            <c:otherwise><span style="color:#aaa">—</span></c:otherwise>
                          </c:choose>
                        </td>

                        <%-- % giảm --%>
                        <td>
                          <c:choose>
                            <c:when test="${item.discountPct > 0}">
                              <span class="discount-chip">-${item.discountPct}%</span>
                            </c:when>
                            <c:otherwise>
                              <span style="color:#aaa; font-size:12px;">—</span>
                            </c:otherwise>
                          </c:choose>
                        </td>

                        <%-- Tồn / Đã bán --%>
                        <td>
                          <div class="stock-info">
                            <span class="stock-num">${item.quantity}</span>
                            <span class="stock-sep">/</span>
                            <span class="sold-num">${item.soldCount} bán</span>
                          </div>
                          <c:if test="${not empty item.quantity and item.quantity > 0}">
                            <div class="mini-progress">
                              <div class="mini-bar" style="width: ${(item.soldCount * 100) / item.quantity}%"></div>
                            </div>
                          </c:if>
                        </td>

                        <%-- Thời gian --%>
                        <td class="time-col">
                          <c:if test="${not empty item.startTime}">
                            <div class="time-row"><i class="fa-regular fa-clock"></i>
                              <f:formatDate value="${item.startTime}" pattern="dd/MM HH:mm"/>
                            </div>
                          </c:if>
                          <c:if test="${not empty item.endTime}">
                            <div class="time-row end"><i class="fa-solid fa-hourglass-end"></i>
                              <f:formatDate value="${item.endTime}" pattern="dd/MM HH:mm"/>
                            </div>
                          </c:if>
                          <c:if test="${empty item.startTime and empty item.endTime}">
                            <span style="color:#aaa; font-size:12px;">Không giới hạn</span>
                          </c:if>
                        </td>

                        <%-- Trạng thái --%>
                        <td>
                          <c:choose>
                            <c:when test="${item.statusLabel == 'active'}">
                              <span class="status-pill active"><i class="fa-solid fa-circle-dot"></i> Đang chạy</span>
                            </c:when>
                            <c:otherwise>
                              <span class="status-pill ended"><i class="fa-solid fa-flag-checkered"></i> Đã kết thúc</span>
                            </c:otherwise>
                          </c:choose>
                        </td>

                        <%-- Thao tác --%>
                        <td>
                          <div class="action-btns">
                            <c:choose>
                              <c:when test="${item.isActive == 1}">
                                <a href="${pageContext.request.contextPath}/admin/flash-sell/toggle?id=${item.id}&active=0"
                                   class="btn btn-link" title="Tạm dừng">
                                  <i class="fa-solid fa-pause"></i>
                                </a>
                              </c:when>
                              <c:otherwise>
                                <a href="${pageContext.request.contextPath}/admin/flash-sell/toggle?id=${item.id}&active=1"
                                   class="btn btn-link" title="Kích hoạt" style="color:#2fb7a0;">
                                  <i class="fa-solid fa-play"></i>
                                </a>
                              </c:otherwise>
                            </c:choose>
                            <a href="${pageContext.request.contextPath}/admin/flash-sell/delete?id=${item.id}"
                               class="btn btn-link" style="color:#e24b4b;" title="Xóa"
                               onclick="return confirm('Xóa flash sale item này?')">
                              <i class="fa-solid fa-trash"></i>
                            </a>
                          </div>
                        </td>

                      </tr>
                      
                      <%-- Cập nhật lastDate --%>
                      <c:if test="${not empty currentDate}">
                        <c:set var="lastDate" value="${currentDate}" />
                      </c:if>
                    </c:forEach>
                  </c:otherwise>
                </c:choose>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </section>

</div>

<form id="flashsale-form" method="post" action="${pageContext.request.contextPath}/admin/flash-sell"></form>

<script>
  (function () {
    function formatPrice(value) {
      if (value === null || value === undefined || value === "") return "";
      var number = Number(value);
      if (Number.isNaN(number)) return value;
      return number.toLocaleString("vi-VN") + "đ";
    }

    function addCampaignRow(sourceBtn) {
      var body = document.getElementById("campaign-body");
      var template = document.getElementById("campaign-row-template");
      if (!body || !template) return;

      var sku = sourceBtn.getAttribute("data-sku") || "";
      var variantId = sourceBtn.getAttribute("data-variant-id") || "";
      
      // Kiểm tra xem variant này đã được thêm chưa
      var existing = body.querySelector("tr[data-variant-id='" + variantId + "']");
      if (existing) {
        alert("Biến thể này đã được thêm rồi!");
        return;
      }

      var clone = template.content.firstElementChild.cloneNode(true);
      var img = clone.querySelector("img");
      var name = clone.querySelector(".product-name");
      var meta = clone.querySelector(".product-meta");
      var priceCell = clone.querySelector(".price-cell");
      var hiddenVariant = clone.querySelector("input[data-field='variantId']");

      var imgSrc = sourceBtn.getAttribute("data-img") || "";
      var productName = sourceBtn.getAttribute("data-name") || "";
      var price = sourceBtn.getAttribute("data-price") || "";

      img.src = imgSrc || "${pageContext.request.contextPath}/images/logo/logo.png";
      img.alt = productName;
      name.textContent = productName;
      meta.textContent = sku;
      priceCell.textContent = formatPrice(price);
      clone.setAttribute("data-variant-id", variantId);
      if (hiddenVariant) hiddenVariant.value = variantId;

      // Xóa dòng empty nếu có
      var emptyRow = document.getElementById("campaign-empty");
      if (emptyRow) emptyRow.remove();

      body.appendChild(clone);
      reindexRows();
    }

    function removeCampaignRow(targetBtn) {
      var row = targetBtn.closest("tr");
      if (!row) return;
      var body = document.getElementById("campaign-body");
      row.remove();
      
      // Nếu không còn dòng nào, hiện lại dòng empty
      if (body && body.querySelectorAll("tr[data-variant-id]").length === 0) {
        var empty = document.createElement("tr");
        empty.id = "campaign-empty";
        empty.innerHTML = "<td colspan='8' class='empty-row'>Chưa có biến thể được thêm vào chương trình.</td>";
        body.appendChild(empty);
      }
      reindexRows();
    }

    function reindexRows() {
      var body = document.getElementById("campaign-body");
      if (!body) return;
      var rows = body.querySelectorAll("tr[data-variant-id]");
      rows.forEach(function (row, index) {
        row.querySelectorAll("[data-field]").forEach(function (input) {
          var field = input.getAttribute("data-field");
          input.name = "items[" + index + "]." + field;
        });
        // Cập nhật name cho checkbox
        var checkbox = row.querySelector("input[type='checkbox']");
        if (checkbox) {
          checkbox.name = "items[" + index + "].selected";
          checkbox.value = "true";
        }
      });
    }

    // Gắn sự kiện cho tất cả nút "Chỉnh biến thể"
    document.querySelectorAll(".js-add-variant").forEach(function (btn) {
      btn.addEventListener("click", function () {
        addCampaignRow(btn);
      });
    });

    // Gắn sự kiện cho nút "Xóa" (dùng event delegation)
    document.addEventListener("click", function (event) {
      var target = event.target;
      if (target && target.classList.contains("js-remove-variant")) {
        removeCampaignRow(target);
      }
    });

    // Trước khi submit form, reindex lại
    var form = document.getElementById("flashsale-form");
    if (form) {
      form.addEventListener("submit", function (e) {
        reindexRows();
        
        // Kiểm tra xem có biến thể nào được chọn không
        var checkedBoxes = document.querySelectorAll("#campaign-body input[type='checkbox']:checked");
        if (checkedBoxes.length === 0) {
          alert("Vui lòng chọn ít nhất một biến thể để lưu!");
          e.preventDefault();
          return false;
        }
      });
    }

    // ===== FILTER FLASH SALE LIST BY STATUS =====
    var statusFilter = document.getElementById("statusFilter");
    if (statusFilter) {
      statusFilter.addEventListener("change", function() {
        var selectedStatus = this.value;
        var rows = document.querySelectorAll(".active-table tbody .active-row");
        var visibleCount = 0;
        
        rows.forEach(function(row) {
          var rowStatus = "";
          if (row.classList.contains("status-active")) {
            rowStatus = "active";
          } else if (row.classList.contains("status-ended")) {
            rowStatus = "ended";
          }
          
          if (selectedStatus === "all" || selectedStatus === rowStatus) {
            row.style.display = "";
            visibleCount++;
          } else {
            row.style.display = "none";
          }
        });
        
        // Cập nhật số lượng hiển thị
        var totalCountEl = document.getElementById("totalCount");
        if (totalCountEl) {
          totalCountEl.textContent = visibleCount;
        }
      });
    }
  })();
</script>
</body>
</html>
