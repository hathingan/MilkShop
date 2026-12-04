<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Admin - Sửa sản phẩm</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-products.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/product/admin-product-create.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/product/admin-product-edit.css"/>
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
                        <h1>Sửa sản phẩm</h1>
                    </div>
                </div>
                <div class="topbar-actions">
                    <a href="${pageContext.request.contextPath}/admin/products" class="btn btn-secondary">
                        Hủy
                    </a>
                    <button type="submit" form="productEditForm" class="btn btn-primary">
                        <i class="fa-solid fa-floppy-disk"></i> Lưu thay đổi
                    </button>
                </div>
            </header>

            <!-- Thông báo lỗi / thành công -->
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error">
                    <i class="fa-solid fa-circle-exclamation"></i> ${errorMessage}
                </div>
            </c:if>
            <c:if test="${not empty successMessage}">
                <div class="alert alert-success">
                    <i class="fa-solid fa-circle-check"></i> ${successMessage}
                </div>
            </c:if>

            <form id="productEditForm"
                action="${pageContext.request.contextPath}/admin/products/edit"
                  method="post">

                <!-- ID sản phẩm — bắt buộc để Servlet biết update dòng nào -->
                <input type="hidden" name="id" value="${product.id}"/>

                <div class="create-body">

                    <!-- CỘT TRÁI -->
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
                                           value="${product.name}"/>
                                </div>
                                <div class="form-group">
                                    <label for="productSlug">Slug (URL)</label>
                                    <div class="input-with-prefix">
                                        <span class="prefix">/san-pham/</span>
                                        <input type="text" id="productSlug" name="slug"
                                               placeholder="sua-bot-enfa-a-neuropro-900g"
                                               value="${product.slug}"/>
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
                                                        <c:if test="${cat.id == product.categoryId}">selected</c:if>>
                                                        ${cat.name}
                                                </option>
                                            </c:forEach>
                                            <c:if test="${empty categories}">
                                                <option value="1" <c:if test="${product.categoryId == 1}">selected</c:if>>Sữa bột cho bé</option>
                                                <option value="2" <c:if test="${product.categoryId == 2}">selected</c:if>>Sữa bầu</option>
                                                <option value="3" <c:if test="${product.categoryId == 3}">selected</c:if>>Sữa cho người lớn</option>
                                            </c:if>
                                        </select>
                                    </div>
                                    <div class="form-group">
                                        <label for="brandId">Thương hiệu <span class="required">*</span></label>
                                        <select id="brandId" name="brand_id" required>
                                            <option value="">-- Chọn thương hiệu --</option>
                                            <c:forEach var="brand" items="${brands}">
                                                <option value="${brand.id}"
                                                        <c:if test="${brand.id == product.brandId}">selected</c:if>>
                                                        ${brand.name}
                                                </option>
                                            </c:forEach>
                                            <c:if test="${empty brands}">
                                                <option value="1"  <c:if test="${product.brandId == 1}">selected</c:if>>Abbott</option>
                                                <option value="2"  <c:if test="${product.brandId == 2}">selected</c:if>>Aptamil</option>
                                                <option value="4"  <c:if test="${product.brandId == 4}">selected</c:if>>Nestlé</option>
                                                <option value="5"  <c:if test="${product.brandId == 5}">selected</c:if>>Similac</option>
                                                <option value="6"  <c:if test="${product.brandId == 6}">selected</c:if>>Nutifood</option>
                                                <option value="7"  <c:if test="${product.brandId == 7}">selected</c:if>>Enfa</option>
                                                <option value="10" <c:if test="${product.brandId == 10}">selected</c:if>>VinaMilk</option>
                                                <option value="11" <c:if test="${product.brandId == 11}">selected</c:if>>Anlene</option>
                                                <option value="13" <c:if test="${product.brandId == 13}">selected</c:if>>Morinaga</option>
                                            </c:if>
                                        </select>
                                    </div>
                                </div>
                                <div class="form-group">
                                    <label for="description">Mô tả sản phẩm</label>
                                    <textarea id="description" name="description" rows="4"
                                              placeholder="Nhập mô tả ngắn về sản phẩm...">${product.description}</textarea>
                                </div>
                            </div>
                        </div>

                        <!-- Section: Danh sách variant -->
                        <div class="card">
                            <div class="card-header">
                                <i class="fa-solid fa-layer-group"></i>
                                <h2>Danh sách biến thể (Variant)</h2>
                                <span class="variant-count-badge" id="variantCountBadge">
                  ${fn:length(variants)} biến thể
                </span>
                            </div>
                            <div class="card-body">

                                <div class="variant-table-wrap">
                                    <table class="variant-table">
                                        <thead>
                                        <tr>
                                            <th>Ảnh</th>
                                            <th>Quy cách <span class="required">*</span></th>
                                            <th>Độ tuổi</th>
                                            <th>Hương vị</th>
                                            <th>Giá gốc (đ)</th>
                                            <th>Giá bán (đ) <span class="required">*</span></th>
                                            <th>Tồn kho</th>
                                            <th>Đã bán</th>
                                        </tr>
                                        </thead>
                                        <tbody>
                                        <c:forEach var="v" items="${variants}" varStatus="st">
                                            <tr class="variant-row">
                                                <!-- Ảnh -->
                                                <td>
                                                    <!-- Hidden: ID variant để Servlet biết update dòng nào -->
                                                    <input type="hidden" name="variants[${st.index}].id" value="${v.id}"/>
                                                    <div class="variant-thumb-wrap">
                                                        <img class="variant-thumb-preview"
                                                             src="${not empty v.thumbnailUrl ? v.thumbnailUrl : ''}"
                                                             alt=""
                                                             style="${not empty v.thumbnailUrl ? 'display:block' : 'display:none'}"/>
                                                        <label class="variant-thumb-label">
                                                            <c:if test="${empty v.thumbnailUrl}">
                                                                <i class="fa-solid fa-image"></i>
                                                            </c:if>
                                                            <input type="text"
                                                                   name="variants[${st.index}].thumbnail_url"
                                                                   value="${v.thumbnailUrl}"
                                                                   placeholder="URL ảnh"
                                                                   class="variant-thumb-input"
                                                                   oninput="previewThumb(this)"/>
                                                        </label>
                                                    </div>
                                                </td>

                                                <!-- Quy cách -->
                                                <td>
                                                    <input type="text"
                                                           name="variants[${st.index}].weight"
                                                           value="${v.weight}"
                                                           placeholder="VD: 900g"
                                                           required
                                                           class="variant-input"/>
                                                </td>

                                                <!-- Độ tuổi -->
                                                <td>
                                                    <input type="text"
                                                           name="variants[${st.index}].age_range"
                                                           value="${v.ageRange}"
                                                           placeholder="VD: 0-12 tháng"
                                                           class="variant-input"/>
                                                </td>

                                                <!-- Hương vị -->
                                                <td>
                                                    <input type="text"
                                                           name="variants[${st.index}].flavor"
                                                           value="${v.flavor}"
                                                           placeholder="—"
                                                           class="variant-input"/>
                                                </td>

                                                <!-- Giá gốc -->
                                                <td>
                                                    <input type="number"
                                                           name="variants[${st.index}].original_price"
                                                           value="${v.originalPrice}"
                                                           min="0"
                                                           class="variant-input variant-price"
                                                           oninput="updateSummary()"/>
                                                </td>

                                                <!-- Giá bán -->
                                                <td>
                                                    <input type="number"
                                                           name="variants[${st.index}].price"
                                                           value="${v.price}"
                                                           min="0"
                                                           required
                                                           class="variant-input variant-price"
                                                           oninput="updateSummary()"/>
                                                </td>

                                                <!-- Tồn kho: READONLY -->
                                                <td>
                                                    <div class="stock-readonly">
                              <span class="stock-value ${v.stockQuantity == 0 ? 'out' : v.stockQuantity <= v.minStock ? 'low' : 'ok'}">
                                      ${v.stockQuantity}
                              </span>
                                                        <a href="${pageContext.request.contextPath}/admin/inventory/adjust?variantId=${v.id}"
                                                           class="stock-adjust-link" title="Điều chỉnh kho">
                                                            <i class="fa-solid fa-arrow-right-arrow-left"></i>
                                                        </a>
                                                    </div>
                                                </td>

                                                <!-- Đã bán: READONLY -->
                                                <td>
                                                    <span class="sold-readonly">${v.soldCount}</span>
                                                </td>
                                            </tr>
                                        </c:forEach>

                                        <%-- Fallback nếu chưa có data từ Servlet --%>
                                        <c:if test="${empty variants}">
                                            <tr>
                                                <td colspan="8" class="variant-empty-cell">
                                                    <i class="fa-solid fa-box-open"></i>
                                                    Sản phẩm này chưa có biến thể nào.
                                                </td>
                                            </tr>
                                        </c:if>
                                        </tbody>
                                    </table>
                                </div>

                                <!-- Ghi chú: không cho sửa kho trực tiếp -->
                                <div class="inventory-locked-notice">
                                    <i class="fa-solid fa-lock"></i>
                                    Tồn kho và số lượng đã bán chỉ được thay đổi qua
                                    <a href="${pageContext.request.contextPath}/admin/inventory">Quản lý kho</a>.
                                </div>

                            </div>
                        </div>

                    </div><!-- /col-main -->

                    <!-- CỘT PHẢI -->
                    <div class="col-side">

                        <!-- Trạng thái -->
                        <div class="card">
                            <div class="card-header">
                                <i class="fa-solid fa-toggle-on"></i>
                                <h2>Trạng thái</h2>
                            </div>
                            <div class="card-body">
                                <div class="form-group">
                                    <label for="isActive">Trạng thái kinh doanh</label>
                                    <select id="isActive" name="is_active">
                                        <option value="1" <c:if test="${product.isActive == 1}">selected</c:if>>
                                            Đang kinh doanh
                                        </option>
                                        <option value="0" <c:if test="${product.isActive == 0}">selected</c:if>>
                                            Ngừng kinh doanh
                                        </option>
                                    </select>
                                </div>
                                <div class="status-hint">
                                    <i class="fa-solid fa-circle-info"></i>
                                    Sản phẩm sẽ hiển thị trên website khi đang kinh doanh và có ít nhất 1 biến thể.
                                </div>
                            </div>
                        </div>

                        <!-- Tóm tắt variant -->
                        <div class="card">
                            <div class="card-header">
                                <i class="fa-solid fa-chart-simple"></i>
                                <h2>Tóm tắt</h2>
                            </div>
                            <div class="card-body summary-body">
                                <div class="summary-row">
                                    <span>Số biến thể</span>
                                    <strong id="summaryVariantCount">${fn:length(variants)}</strong>
                                </div>
                                <div class="summary-row">
                                    <span>Tổng tồn kho</span>
                                    <strong id="summaryTotalStock">
                                        <%-- Tính tổng stock từ variants --%>
                                        <c:set var="totalStock" value="0"/>
                                        <c:forEach var="v" items="${variants}">
                                            <c:set var="totalStock" value="${totalStock + v.stockQuantity}"/>
                                        </c:forEach>
                                        ${totalStock}
                                    </strong>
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
                                    <span>Tổng đã bán</span>
                                    <strong id="summaryTotalSold">
                                        <c:set var="totalSold" value="0"/>
                                        <c:forEach var="v" items="${variants}">
                                            <c:set var="totalSold" value="${totalSold + v.soldCount}"/>
                                        </c:forEach>
                                        ${totalSold}
                                    </strong>
                                </div>
                            </div>
                        </div>

                        <!-- Meta info -->
                        <div class="card">
                            <div class="card-header">
                                <i class="fa-solid fa-clock-rotate-left"></i>
                                <h2>Thông tin hệ thống</h2>
                            </div>
                            <div class="card-body meta-body">
                                <div class="meta-row">
                                    <span>ID sản phẩm</span>
                                    <strong>#${product.id}</strong>
                                </div>
                                <div class="meta-row">
                                    <span>Ngày tạo</span>
                                    <strong>${product.createdAt}</strong>
                                </div>
                            </div>
                        </div>

                    </div><!-- /col-side -->

                </div><!-- /create-body -->
            </form>

        </div>
    </section>
</div>

<script>
    // Preview ảnh thumbnail variant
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

    // Cập nhật giá min/max trong tóm tắt khi admin sửa giá
    function updateSummary() {
        const priceInputs = document.querySelectorAll('.variant-price');
        let minPrice = Infinity, maxPrice = -Infinity;

        // Chỉ lấy cột giá bán (input thứ 2 trong mỗi row = index lẻ)
        document.querySelectorAll('.variant-row').forEach(row => {
            const priceInputsInRow = row.querySelectorAll('.variant-price');
            // priceInputsInRow[0] = giá gốc, priceInputsInRow[1] = giá bán
            const price = parseFloat(priceInputsInRow[1]?.value) || 0;
            if (price > 0) {
                if (price < minPrice) minPrice = price;
                if (price > maxPrice) maxPrice = price;
            }
        });

        document.getElementById('summaryMinPrice').textContent =
            minPrice === Infinity ? '—' : minPrice.toLocaleString('vi-VN') + ' đ';
        document.getElementById('summaryMaxPrice').textContent =
            maxPrice === -Infinity ? '—' : maxPrice.toLocaleString('vi-VN') + ' đ';
    }

    // Auto-generate slug từ tên sản phẩm (chỉ khi admin chưa tự sửa slug)
    document.getElementById('productName').addEventListener('input', function () {
        const slugInput = document.getElementById('productSlug');
        if (slugInput.dataset.manual) return;
        slugInput.value = this.value
            .toLowerCase()
            .normalize('NFD').replace(/[\u0300-\u036f]/g, '')
            .replace(/đ/g, 'd')
            .replace(/[^a-z0-9\s-]/g, '')
            .trim()
            .replace(/\s+/g, '-');
    });

    document.getElementById('productSlug').addEventListener('input', function () {
        this.dataset.manual = this.value ? 'true' : '';
    });

    // Chạy updateSummary ngay khi load để hiện giá min/max từ data thật
    updateSummary();
</script>
</body>
</html>
