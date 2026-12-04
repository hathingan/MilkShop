<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Admin - Thêm sản phẩm mới</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/product/admin-products.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/product/admin-product-create.css"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"/>
</head>
<body>
<div class="admin-layout">
    <jsp:include page="../_sidebar.jsp">
        <jsp:param name="active" value="products"/>
    </jsp:include>

    <section class="main create-page">
        <jsp:include page="../_topnav.jsp"/>
        <div class="create-container">

            <!-- Topbar -->
            <header class="create-topbar">
                <div class="topbar-left">
                    <a href="${pageContext.request.contextPath}/admin/products" class="btn-back">
                        <i class="fa-solid fa-arrow-left"></i>
                    </a>
                    <div>
                        <p class="breadcrumb">Quản lý sản phẩm</p>
                        <h1>Thêm sản phẩm mới</h1>
                    </div>
                </div>
                <div class="topbar-actions">
                    <a href="${pageContext.request.contextPath}/admin/products" class="btn btn-secondary">
                        Hủy
                    </a>
                    <button type="submit" form="productCreateForm" class="btn btn-primary">
                        <i class="fa-solid fa-floppy-disk"></i> Lưu sản phẩm
                    </button>
                </div>
            </header>

            <!-- Error message nếu có -->
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error">
                    <i class="fa-solid fa-circle-exclamation"></i> ${errorMessage}
                </div>
            </c:if>

            <form id="productCreateForm"
                  action="${pageContext.request.contextPath}/admin/products/create"
                  method="post">

                <div class="create-body">

                    <!-- CỘT TRÁI: thông tin sản phẩm -->
                    <div class="col-main">

                        <!-- Section: Thông tin cơ bản -->
                        <div class="card">
                            <div class="card-header">
                                <i class="fa-solid fa-circle-info"></i>
                                <h2>Thông tin cơ bản</h2>
                            </div>
                            <div class="card-body">
                                <div class="form-group">
                                    <label for="productName">Tên sản phẩm <span class="required">*</span></label>
                                    <input type="text" id="productName" name="name" required
                                           placeholder="VD: Sữa bột Enfa A+ NeuroPro 900g"
                                           value="${param.name}"/>
                                </div>
                                <div class="form-group">
                                    <label for="productSlug">Slug (URL)</label>
                                    <div class="input-with-prefix">
                                        <span class="prefix">/san-pham/</span>
                                        <input type="text" id="productSlug" name="slug"
                                               placeholder="sua-bot-enfa-a-neuropro-900g"
                                               value="${param.slug}"/>
                                    </div>
                                    <p class="field-hint">Tự động tạo từ tên sản phẩm nếu để trống</p>
                                </div>
                                <div class="form-row">
                                    <div class="form-group">
                                        <label for="categoryId">Danh mục <span class="required">*</span></label>
                                        <select id="categoryId" name="category_id" required>
                                            <option value="">-- Chọn danh mục --</option>
                                            <c:forEach var="cat" items="${categories}">
                                                <option value="${cat.id}"
                                                        <c:if test="${cat.id == param.category_id}">selected</c:if>>
                                                        ${cat.name}
                                                </option>
                                            </c:forEach>
                                            <%-- Fallback nếu chưa có data từ Servlet --%>
                                            <c:if test="${empty categories}">
                                                <option value="1">Sữa bột cho bé</option>
                                                <option value="2">Sữa bầu</option>
                                                <option value="3">Sữa cho người lớn</option>
                                            </c:if>
                                        </select>
                                    </div>
                                    <div class="form-group">
                                        <label for="brandId">Thương hiệu <span class="required">*</span></label>
                                        <select id="brandId" name="brand_id" required>
                                            <option value="">-- Chọn thương hiệu --</option>
                                            <c:forEach var="brand" items="${brands}">
                                                <option value="${brand.id}"
                                                        <c:if test="${brand.id == param.brand_id}">selected</c:if>>
                                                        ${brand.name}
                                                </option>
                                            </c:forEach>

                                            <c:if test="${empty brands}">
                                                <option value="1">Abbott</option>
                                                <option value="2">Aptamil</option>
                                                <option value="4">Nestlé</option>
                                                <option value="5">Similac</option>
                                                <option value="6">Nutifood</option>
                                                <option value="7">Enfa</option>
                                                <option value="10">VinaMilk</option>
                                                <option value="11">Anlene</option>
                                                <option value="13">Morinaga</option>
                                            </c:if>
                                        </select>
                                    </div>
                                </div>
                                <div class="form-group">
                                    <label for="description">Mô tả sản phẩm</label>
                                    <textarea id="description" name="description" rows="4"
                                              placeholder="Nhập mô tả ngắn về sản phẩm...">${param.description}</textarea>
                                </div>
                            </div>
                        </div>

                        <!-- Section: Danh sách variant -->
                        <div class="card">
                            <div class="card-header">
                                <i class="fa-solid fa-layer-group"></i>
                                <h2>Danh sách biến thể (Variant)</h2>
                                <span class="variant-count-badge" id="variantCountBadge">0 biến thể</span>
                            </div>

                            <div class="card-body">
                                <div class="variant-table-wrap">
                                    <table class="variant-table" id="variantTable">
                                        <thead>
                                        <tr>
                                            <th>Ảnh</th>
                                            <th>Quy cách <span class="required">*</span></th>
                                            <th>Độ tuổi</th>
                                            <th>Hương vị</th>
                                            <th>Giá gốc (đ)</th>
                                            <th>Giá bán (đ) <span class="required">*</span></th>
                                            <th>Giá nhập (đ)</th>
                                            <th>SL ban đầu</th>
                                            <th>Ngưỡng tối thiểu</th>
                                            <th></th>
                                        </tr>
                                        </thead>
                                        <tbody id="variantBody">
                                        <!-- Các dòng variant được thêm động qua JS -->
                                        </tbody>
                                    </table>
                                </div>

                                <div class="variant-empty" id="variantEmpty">
                                    <i class="fa-solid fa-box-open"></i>
                                    <p>Chưa có biến thể nào. Nhấn nút bên dưới để thêm.</p>
                                </div>

                                <button type="button" class="btn-add-variant" onclick="addVariantRow()">
                                    <i class="fa-solid fa-plus"></i> Thêm biến thể
                                </button>
                            </div>
                        </div>

                    </div><!-- /col-main -->

                    <!-- CỘT PHẢI: trạng thái & meta -->
                    <div class="col-side">

                        <!-- Section: Trạng thái -->
                        <div class="card">
                            <div class="card-header">
                                <i class="fa-solid fa-toggle-on"></i>
                                <h2>Trạng thái</h2>
                            </div>
                            <div class="card-body">
                                <div class="form-group">
                                    <label for="isActive">Trạng thái kinh doanh</label>
                                    <select id="isActive" name="is_active">
                                        <option value="1">Đang kinh doanh</option>
                                        <option value="0">Ngừng kinh doanh</option>
                                    </select>
                                </div>
                                <div class="status-hint">
                                    <i class="fa-solid fa-circle-info"></i>
                                    Sản phẩm sẽ hiển thị trên website khi trạng thái là "Đang kinh doanh" và có ít nhất 1 biến thể.
                                </div>
                            </div>
                        </div>

                        <!-- Section: Tóm tắt variant -->
                        <div class="card">
                            <div class="card-header">
                                <i class="fa-solid fa-chart-simple"></i>
                                <h2>Tóm tắt</h2>
                            </div>
                            <div class="card-body summary-body">
                                <div class="summary-row">
                                    <span>Số biến thể</span>
                                    <strong id="summaryVariantCount">0</strong>
                                </div>
                                <div class="summary-row">
                                    <span>Tổng tồn kho ban đầu</span>
                                    <strong id="summaryTotalStock">0</strong>
                                </div>
                                <div class="summary-row">
                                    <span>Giá bán thấp nhất</span>
                                    <strong id="summaryMinPrice">—</strong>
                                </div>
                                <div class="summary-row">
                                    <span>Giá bán cao nhất</span>
                                    <strong id="summaryMaxPrice">—</strong>
                                </div>
                                <div class="summary-divider"></div>
                                <div class="summary-row summary-row--total">
                                    <span>Giá trị nhập kho</span>
                                    <strong id="summaryTotalCost">0 đ</strong>
                                </div>
                            </div>
                        </div>

                        <!-- Section: Lưu ý kho -->
                        <div class="card card-notice">
                            <div class="card-body">
                                <p class="notice-title"><i class="fa-solid fa-lightbulb"></i> Lưu ý về kho hàng</p>
                                <ul class="notice-list">
                                    <li>Số lượng ban đầu sẽ tự động tạo phiếu nhập kho.</li>
                                    <li>Ngưỡng tối thiểu dùng để cảnh báo sắp hết hàng.</li>
                                    <li>Nhập thêm hàng sau qua mục <strong>Nhập kho</strong>.</li>
                                </ul>
                            </div>
                        </div>

                    </div><!-- /col-side -->

                </div><!-- /create-body -->

            </form>
        </div>
    </section>
</div>

<!-- Template row (ẩn, dùng để clone) -->
<template id="variantRowTemplate">
    <tr class="variant-row">
        <td>
            <div class="variant-thumb-wrap">
                <img class="variant-thumb-preview" src="" alt="" style="display:none"/>
                <label class="variant-thumb-label">
                    <i class="fa-solid fa-image"></i>
                    <input type="text" name="variants[__INDEX__].thumbnail_url"
                           placeholder="URL ảnh"
                           class="variant-thumb-input"
                           oninput="previewThumb(this)"/>
                </label>
            </div>
        </td>
        <td>
            <input type="text" name="variants[__INDEX__].weight"
                   placeholder="VD: 900g" required class="variant-input"/>
        </td>
        <td>
            <input type="text" name="variants[__INDEX__].age_range"
                   placeholder="VD: 0-12 tháng" class="variant-input"/>
        </td>
        <td>
            <input type="text" name="variants[__INDEX__].flavor"
                   placeholder="VD: Vani" class="variant-input"/>
        </td>
        <td>
            <input type="number" name="variants[__INDEX__].original_price"
                   placeholder="0" min="0" class="variant-input variant-price"
                   oninput="updateSummary()"/>
        </td>
        <td>
            <input type="number" name="variants[__INDEX__].price"
                   placeholder="0" min="0" required class="variant-input variant-price"
                   oninput="updateSummary()"/>
        </td>
        <td>
            <input type="number" name="variants[__INDEX__].unit_cost"
                   placeholder="0" min="0" class="variant-input variant-price"
                   oninput="updateSummary()"/>
        </td>
        <td>
            <input type="number" name="variants[__INDEX__].stock_quantity"
                   placeholder="0" min="0" value="0" class="variant-input variant-stock"
                   oninput="updateSummary()"/>
        </td>
        <td>
            <input type="number" name="variants[__INDEX__].min_stock"
                   placeholder="5" min="0" value="5" class="variant-input variant-stock"/>
        </td>
        <td>
            <button type="button" class="btn-remove-variant" onclick="removeVariantRow(this)"
                    title="Xóa biến thể">
                <i class="fa-solid fa-trash"></i>
            </button>
        </td>
    </tr>
</template>

<script>
    let variantIndex = 0;

    function addVariantRow() {
        const template = document.getElementById('variantRowTemplate');
        const tbody = document.getElementById('variantBody');
        const clone = template.content.cloneNode(true);

        // Thay __INDEX__ bằng index thực
        clone.querySelectorAll('[name]').forEach(el => {
            el.name = el.name.replace('__INDEX__', variantIndex);
        });

        tbody.appendChild(clone);
        variantIndex++;
        updateUI();
    }

    function removeVariantRow(btn) {
        btn.closest('tr').remove();
        updateUI();
        updateSummary();
    }

    function previewThumb(input) {
        const wrap = input.closest('.variant-thumb-wrap');
        const img = wrap.querySelector('.variant-thumb-preview');
        if (input.value) {
            img.src = input.value;
            img.style.display = 'block';
        } else {
            img.style.display = 'none';
        }
    }

    function updateUI() {
        const rows = document.querySelectorAll('.variant-row');
        const count = rows.length;

        document.getElementById('variantEmpty').style.display = count === 0 ? 'flex' : 'none';
        document.getElementById('variantCountBadge').textContent = count + ' biến thể';
        document.getElementById('summaryVariantCount').textContent = count;
        updateSummary();
    }

    function updateSummary() {
        const rows = document.querySelectorAll('.variant-row');
        let totalStock = 0, totalCost = 0;
        let minPrice = Infinity, maxPrice = -Infinity;

        rows.forEach(row => {
            const price = parseFloat(row.querySelector('.variant-price:nth-of-type(2)')?.value) || 0;
            const stock = parseInt(row.querySelector('.variant-stock')?.value) || 0;
            const cost  = parseFloat(row.querySelectorAll('.variant-price')[2]?.value) || 0;

            totalStock += stock;
            totalCost  += cost * stock;
            if (price > 0) {
                if (price < minPrice) minPrice = price;
                if (price > maxPrice) maxPrice = price;
            }
        });

        document.getElementById('summaryTotalStock').textContent = totalStock.toLocaleString('vi-VN');
        document.getElementById('summaryTotalCost').textContent = totalCost.toLocaleString('vi-VN') + ' đ';
        document.getElementById('summaryMinPrice').textContent =
            minPrice === Infinity ? '—' : minPrice.toLocaleString('vi-VN') + ' đ';
        document.getElementById('summaryMaxPrice').textContent =
            maxPrice === -Infinity ? '—' : maxPrice.toLocaleString('vi-VN') + ' đ';
    }

    // Auto-generate slug từ tên sản phẩm
    document.getElementById('productName').addEventListener('input', function () {
        const slug = this.value
            .toLowerCase()
            .normalize('NFD').replace(/[\u0300-\u036f]/g, '')
            .replace(/đ/g, 'd').replace(/Đ/g, 'd')
            .replace(/[^a-z0-9\s-]/g, '')
            .trim()
            .replace(/\s+/g, '-');
        const slugInput = document.getElementById('productSlug');
        if (!slugInput.dataset.manual) {
            slugInput.value = slug;
        }
    });

    document.getElementById('productSlug').addEventListener('input', function () {
        this.dataset.manual = this.value ? 'true' : '';
    });

    // Thêm sẵn 1 variant khi mở trang
    addVariantRow();
</script>
</body>
</html>
