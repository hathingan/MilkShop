<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Admin - Phiếu nhập hàng</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-inventory-import.css"/>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"/>
</head>
<body>
<div class="admin-layout">
  <jsp:include page="_sidebar.jsp">
    <jsp:param name="active" value="inventory-import"/>
  </jsp:include>

  <main class="main import-page">
    <jsp:include page="_topnav.jsp"/>
    <header class="import-topbar">
      <div>
        <p class="page-kicker">Quản lý tồn kho</p>
        <h1>Chi tiết phiếu nhập hàng <span>(Draft)</span></h1>
      </div>
    </header>

    <div class="import-shell">
      <section class="import-main">
        <article class="import-card">
          <header class="card-heading">
            <span class="heading-icon"><i class="fa-solid fa-circle-info"></i></span>
            <h2>Thông tin chung</h2>
          </header>

          <div class="form-grid">
            <label class="field">
              <span>Mã phiếu</span>
              <input class="readonly strong" id="importCodeInput" value="${importCode}" readonly/>
            </label>
            <label class="field">
              <span>Nhà cung cấp</span>
              <input type="text" id="supplierInput" placeholder="Nhập tên nhà cung cấp"/>
            </label>
            <label class="field">
              <span>Ngày nhập</span>
              <input type="date" id="importDateInput" value="${importDate}"/>
            </label>
            <label class="field">
              <span>Người tạo</span>
              <input class="readonly" value="${adminName}" readonly/>
            </label>
            <label class="field field-wide">
              <span>Ghi chú</span>
              <textarea id="importNoteInput" placeholder="Nhập ghi chú chi tiết về lô hàng hoặc tình trạng vận chuyển..."></textarea>
            </label>
          </div>
        </article>

        <article class="import-card item-card">
          <header class="card-heading item-heading">
            <div>
              <span class="heading-icon"><i class="fa-solid fa-clipboard-list"></i></span>
              <h2>Danh sách hàng hóa</h2>
            </div>
            <button type="button" class="link-action" id="btnOpenAddItem">
              <i class="fa-solid fa-circle-plus"></i> Thêm mặt hàng
            </button>
          </header>

          <div class="import-table-wrap">
            <table class="import-table">
              <thead>
              <tr>
                <th>Hình</th>
                <th>Sản phẩm / SKU</th>
                <th>Số lượng</th>
                <th>Giá nhập</th>
                <th>Thành tiền</th>
              </tr>
              </thead>
              <tbody id="importTableBody">
              <tr>
                <td colspan="5" class="empty-row">Chưa có mặt hàng nào trong phiếu nhập.</td>
              </tr>
              </tbody>
            </table>
          </div>
        </article>
      </section>

      <aside class="import-side">
        <section class="summary-card">
          <h2>Tổng kết phiếu</h2>
          <div class="summary-row">
            <span>Tổng số mặt hàng</span>
            <strong id="summaryItems">0 đơn vị</strong>
          </div>
          <div class="summary-row">
            <span>Tổng tiền hàng</span>
            <strong id="summarySubtotal">0đ</strong>
          </div>
          <div class="summary-total">
            <span>Tổng cộng</span>
            <strong id="summaryTotal">0đ</strong>
          </div>
          <button type="button" class="primary-action" id="btnConfirmImport">Xác nhận nhập kho</button>
          <button type="button" class="secondary-action" id="btnSaveDraft">Lưu bản nháp</button>
          <div class="draft-warning">
            <i class="fa-solid fa-triangle-exclamation"></i>
            <p>Phiếu ở trạng thái nháp. Sau khi xác nhận, phiếu không nên sửa/xóa để đảm bảo lịch sử kho.</p>
          </div>
        </section>

      </aside>
    </div>
  </main>
</div>

<div class="aim-overlay" id="aimOverlay" aria-hidden="true">
  <div class="aim-modal" role="dialog" aria-modal="true" aria-labelledby="aimTitle">
    <header class="aim-header">
      <div>
        <h2 id="aimTitle">Thêm mặt hàng mới</h2>
        <p>Chọn sản phẩm sữa và nhập thông tin lô hàng</p>
      </div>
      <button type="button" class="aim-close" id="aimClose" aria-label="Đóng">
        <i class="fa-solid fa-xmark"></i>
      </button>
    </header>

    <div class="aim-body">
      <section class="aim-left">
        <label class="aim-section-label" for="aimSearchInput">Tìm kiếm sản phẩm</label>
        <div class="aim-search-wrap">
          <i class="fa-solid fa-magnifying-glass"></i>
          <input type="text" id="aimSearchInput" placeholder="Tên sữa hoặc SKU..." autocomplete="off"/>
        </div>
        <div class="aim-dropdown" id="aimDropdown"></div>

        <article class="aim-product-card">
          <span class="aim-product-thumb" id="aimCardThumb"><i class="fa-solid fa-box-open"></i></span>
          <div class="aim-pcard-body">
            <div class="aim-pcard-top">
              <span class="aim-badge-sku" id="aimCardSku">SKU: -</span>
            </div>
            <strong id="aimCardName">Chọn sản phẩm</strong>
            <p id="aimCardMeta">Tìm theo tên sản phẩm hoặc mã VAR</p>
            <small id="aimCardStock"><i class="fa-solid fa-circle-check"></i> Trong kho: -</small>
          </div>
        </article>

        <div class="aim-note-box">
          <i class="fa-solid fa-circle-info"></i>
          <span>Vui lòng kiểm tra kỹ hạn sử dụng trên bao bì thực tế trước khi xác nhận nhập kho.</span>
        </div>
      </section>

      <section class="aim-right">
        <label class="aim-field">
          <span>Hạn sử dụng</span>
          <input type="date" id="aimExpiry"/>
        </label>
        <div class="aim-form-row">
          <label class="aim-field">
            <span>Số lượng nhập</span>
            <div class="aim-qty-control">
              <button type="button" id="aimQtyMinus">-</button>
              <input type="number" min="1" value="1" id="aimQtyInput"/>
              <button type="button" id="aimQtyPlus">+</button>
            </div>
          </label>
          <label class="aim-field">
            <span>Đơn giá nhập (VNĐ)</span>
            <input type="text" id="aimUnitPrice" placeholder="Nhập giá nhập"/>
          </label>
        </div>
        <div class="aim-total-box">
          <div>
            <strong>Tổng tạm tính</strong>
            <span>Theo số lượng và đơn giá nhập</span>
          </div>
          <p><span id="aimTotalValue">0</span> <small>VNĐ</small></p>
        </div>
      </section>
    </div>

    <footer class="aim-footer">
      <button type="button" class="aim-btn-cancel" id="aimCancel">Hủy bỏ</button>
      <button type="button" class="aim-btn-add" id="aimConfirm">
        <i class="fa-solid fa-table-list"></i> Thêm vào danh sách
      </button>
    </footer>
  </div>
</div>

<script>
  (function () {
    const money = new Intl.NumberFormat("vi-VN").format;
    const endpoint = "${pageContext.request.contextPath}/admin/inventory-import";
    const contextPath = "${pageContext.request.contextPath}";
    let selectedProduct = null;
    
    // Lấy tên sản phẩm từ URL parameter
    const urlParams = new URLSearchParams(window.location.search);
    const productNameFromUrl = urlParams.get('productName');
    
    // Debug: kiểm tra giá trị nhận được
    if (productNameFromUrl) {
      console.log("Product name from URL:", productNameFromUrl);
    }

    const tableBody = document.getElementById("importTableBody");
    const cardThumb = document.getElementById("aimCardThumb");
    const overlay = document.getElementById("aimOverlay");
    const searchInput = document.getElementById("aimSearchInput");
    const dropdown = document.getElementById("aimDropdown");
    const qtyInput = document.getElementById("aimQtyInput");
    const priceInput = document.getElementById("aimUnitPrice");
    const totalValue = document.getElementById("aimTotalValue");
    const expiryInput = document.getElementById("aimExpiry");
    const saveDraftBtn = document.getElementById("btnSaveDraft");
    const confirmBtn = document.getElementById("btnConfirmImport");

    function parsePrice(value) {
      return parseInt(String(value || "0").replace(/[^0-9]/g, ""), 10) || 0;
    }

    function text(value, fallback) {
      return value == null || value === "" ? fallback : value;
    }

    function escapeHtml(value) {
      return String(value || "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
    }

    function normalizeImageUrl(url) {
      const value = text(url, "").trim();
      if (!value) return "";
      if (/^(https?:)?\/\//i.test(value) || value.startsWith("data:")) return value;
      if (value.startsWith(contextPath + "/")) return value;
      if (value.startsWith("/")) return contextPath + value;
      return contextPath + "/" + value.replace(/^\.?\//, "");
    }

    function productThumbnail(product) {
      if (!product) return "";
      return product.thumbnailUrl || product.thumbnail_url || product.thumbnailurl || product.thumbnailURL || "";
    }

    function renderPlaceholderThumb(container) {
      container.innerHTML = '<i class="fa-solid fa-box-open"></i>';
    }

    function renderCardThumb(product) {
      const imageUrl = normalizeImageUrl(productThumbnail(product));
      if (!imageUrl) {
        renderPlaceholderThumb(cardThumb);
        return;
      }

      cardThumb.innerHTML = "";
      const img = document.createElement("img");
      img.src = imageUrl;
      img.alt = product.productName || "Sản phẩm";
      img.onerror = function () {
        renderPlaceholderThumb(cardThumb);
      };
      cardThumb.appendChild(img);
    }

    function tableThumbHtml(product) {
      const imageUrl = normalizeImageUrl(productThumbnail(product));
      if (!imageUrl) {
        return '<span class="thumb-placeholder"><i class="fa-solid fa-box-open"></i></span>';
      }
      return '<img class="product-thumb" src="' + escapeHtml(imageUrl) + '" alt="' + escapeHtml(product.productName || "Sản phẩm") + '"/>';
    }

    function recalcTable() {
      let totalQty = 0;
      let totalMoney = 0;
      document.querySelectorAll(".import-line").forEach(function (row) {
        const qtyEl = row.querySelector(".qty-input");
        const qty = Math.max(parseInt(qtyEl.value || "1", 10), 1);
        const cost = Number(row.dataset.unitCost || 0);
        const lineTotal = qty * cost;
        qtyEl.value = qty;
        totalQty += qty;
        totalMoney += lineTotal;
        row.querySelector(".line-total").textContent = money(lineTotal) + "đ";
      });
      document.getElementById("summaryItems").textContent = money(totalQty) + " đơn vị";
      document.getElementById("summarySubtotal").textContent = money(totalMoney) + "đ";
      document.getElementById("summaryTotal").textContent = money(totalMoney) + "đ";
    }

    function bindRow(row) {
      row.querySelectorAll(".qty-btn").forEach(function (btn) {
        btn.addEventListener("click", function () {
          const input = btn.parentElement.querySelector(".qty-input");
          input.value = Math.max(parseInt(input.value || "1", 10) + Number(btn.dataset.step), 1);
          recalcTable();
        });
      });
      row.querySelector(".qty-input").addEventListener("input", recalcTable);
    }

    function refreshProductCard() {
      if (!selectedProduct) {
        renderCardThumb(null);
        document.getElementById("aimCardName").textContent = "Chọn sản phẩm";
        document.getElementById("aimCardSku").textContent = "SKU: -";
        document.getElementById("aimCardMeta").textContent = "Tìm theo tên sản phẩm hoặc mã VAR";
        document.getElementById("aimCardStock").innerHTML = '<i class="fa-solid fa-circle-check"></i> Trong kho: -';
        return;
      }
      const meta = [selectedProduct.weight, selectedProduct.ageRange, selectedProduct.flavor].filter(Boolean).join(" · ");
      renderCardThumb(selectedProduct);
      document.getElementById("aimCardName").textContent = selectedProduct.productName;
      document.getElementById("aimCardSku").textContent = "SKU: " + selectedProduct.sku;
      document.getElementById("aimCardMeta").textContent = text(meta, selectedProduct.categoryName || "Sản phẩm");
      document.getElementById("aimCardStock").innerHTML =
        '<i class="fa-solid fa-circle-check"></i> Trong kho: ' + money(selectedProduct.stockQuantity || 0);
      priceInput.value = money(selectedProduct.unitCost || selectedProduct.price || 0);
      recalcModal();
    }

    function recalcModal() {
      const qty = Math.max(parseInt(qtyInput.value || "1", 10), 1);
      qtyInput.value = qty;
      totalValue.textContent = money(qty * parsePrice(priceInput.value));
    }

    function openModal() {
      overlay.classList.add("aim-overlay--visible");
      overlay.setAttribute("aria-hidden", "false");
      document.body.style.overflow = "hidden";
      refreshProductCard();
      
      // Nếu có tên sản phẩm từ URL, điền vào ô tìm kiếm và tự động search
      if (productNameFromUrl) {
        searchInput.value = productNameFromUrl;
        renderDropdown(productNameFromUrl).catch(function () {
          dropdown.classList.remove("is-open");
        });
      }
      
      searchInput.focus();
    }

    function closeModal() {
      overlay.classList.remove("aim-overlay--visible");
      overlay.setAttribute("aria-hidden", "true");
      document.body.style.overflow = "";
    }

    async function renderDropdown(query) {
      const q = query.trim();
      dropdown.innerHTML = "";
      if (!q) {
        dropdown.classList.remove("is-open");
        return;
      }
      const response = await fetch(endpoint + "?action=search-variants&q=" + encodeURIComponent(q) + "&limit=12");
      const payload = await response.json();
      (payload.data || []).forEach(function (product) {
        const item = document.createElement("button");
        item.type = "button";
        item.className = "aim-dropdown-item";
        item.innerHTML = "<strong>" + escapeHtml(product.productName) + "</strong><span>SKU: " + escapeHtml(product.sku) + " · Kho: " + money(product.stockQuantity || 0) + "</span>";
        item.addEventListener("click", function () {
          selectedProduct = product;
          searchInput.value = "";
          dropdown.classList.remove("is-open");
          refreshProductCard();
        });
        dropdown.appendChild(item);
      });
      dropdown.classList.toggle("is-open", dropdown.children.length > 0);
    }

    function collectItems() {
      return Array.from(document.querySelectorAll(".import-line")).map(function (row) {
        return {
          variantId: Number(row.dataset.variantId || 0),
          quantity: Math.max(parseInt(row.querySelector(".qty-input").value || "1", 10), 1),
          unitCost: Number(row.dataset.unitCost || 0),
          expiryDate: row.dataset.expiryDate || null
        };
      }).filter(function (item) {
        return item.variantId > 0;
      });
    }

    async function submitImport(action) {
      const items = collectItems();
      if (items.length === 0) {
        alert("Phiếu nhập cần ít nhất 1 mặt hàng.");
        return;
      }

      [saveDraftBtn, confirmBtn].forEach(function (btn) { btn.disabled = true; });
      try {
        const response = await fetch(endpoint, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            action: action,
            importCode: document.getElementById("importCodeInput").value,
            supplier: document.getElementById("supplierInput").value,
            importDate: document.getElementById("importDateInput").value,
            note: document.getElementById("importNoteInput").value,
            items: items
          })
        });
        const payload = await response.json();
        if (!response.ok || !payload.success) {
          throw new Error(payload.message || "Không lưu được phiếu nhập");
        }
        alert(payload.message || "Đã lưu phiếu nhập");
        window.location.href = "${pageContext.request.contextPath}/admin/inventory-overview";
      } catch (error) {
        alert(error.message);
      } finally {
        [saveDraftBtn, confirmBtn].forEach(function (btn) { btn.disabled = false; });
      }
    }

    document.querySelectorAll(".import-line").forEach(bindRow);
    recalcTable();

    document.getElementById("btnOpenAddItem").addEventListener("click", openModal);
    document.getElementById("aimClose").addEventListener("click", closeModal);
    document.getElementById("aimCancel").addEventListener("click", closeModal);
    overlay.addEventListener("click", function (event) {
      if (event.target === overlay) closeModal();
    });
    document.addEventListener("keydown", function (event) {
      if (event.key === "Escape" && overlay.classList.contains("aim-overlay--visible")) closeModal();
    });
    searchInput.addEventListener("input", function () {
      renderDropdown(searchInput.value).catch(function () {
        dropdown.classList.remove("is-open");
      });
    });
    document.getElementById("aimQtyMinus").addEventListener("click", function () {
      qtyInput.value = Math.max(parseInt(qtyInput.value || "1", 10) - 1, 1);
      recalcModal();
    });
    document.getElementById("aimQtyPlus").addEventListener("click", function () {
      qtyInput.value = parseInt(qtyInput.value || "1", 10) + 1;
      recalcModal();
    });
    qtyInput.addEventListener("input", recalcModal);
    priceInput.addEventListener("input", recalcModal);

    document.getElementById("aimConfirm").addEventListener("click", function () {
      if (!selectedProduct) {
        alert("Vui lòng chọn sản phẩm.");
        return;
      }
      const emptyRow = tableBody.querySelector(".empty-row");
      const qty = Math.max(parseInt(qtyInput.value || "1", 10), 1);
      const unitCost = parsePrice(priceInput.value);
      const meta = [selectedProduct.weight, selectedProduct.ageRange, selectedProduct.flavor].filter(Boolean).join(" · ");
      const row = document.createElement("tr");
      row.className = "import-line";
      row.dataset.variantId = String(selectedProduct.variantId);
      row.dataset.unitCost = String(unitCost);
      row.dataset.expiryDate = expiryInput.value || "";
      row.innerHTML =
        '<td>' + tableThumbHtml(selectedProduct) + '</td>' +
        '<td class="product-info"><strong>' + escapeHtml(selectedProduct.productName) + '</strong><span>' + escapeHtml(text(meta, selectedProduct.categoryName || "")) + '</span><small>SKU: ' + escapeHtml(selectedProduct.sku) + '</small></td>' +
        '<td><div class="qty-control"><button type="button" class="qty-btn" data-step="-1">-</button><input class="qty-input" type="number" min="1" value="' + qty + '"/><button type="button" class="qty-btn" data-step="1">+</button></div></td>' +
        '<td class="unit-cost">' + money(unitCost) + 'đ</td>' +
        '<td class="line-total">0đ</td>';
      const thumbImage = row.querySelector(".product-thumb");
      if (thumbImage) {
        thumbImage.onerror = function () {
          const placeholder = document.createElement("span");
          placeholder.className = "thumb-placeholder";
          placeholder.innerHTML = '<i class="fa-solid fa-box-open"></i>';
          thumbImage.replaceWith(placeholder);
        };
      }
      if (emptyRow) emptyRow.closest("tr").remove();
      tableBody.appendChild(row);
      bindRow(row);
      recalcTable();
      closeModal();
    });

    saveDraftBtn.addEventListener("click", function () { submitImport("draft"); });
    confirmBtn.addEventListener("click", function () { submitImport("confirm"); });
    
    // Tự động mở modal nếu có productName trong URL
    if (productNameFromUrl) {
      openModal();
    }
  })();
</script>
</body>
</html>
