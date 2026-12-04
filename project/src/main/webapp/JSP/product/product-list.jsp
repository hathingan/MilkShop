<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>${empty pageTitle ? 'Sữa bột cho bé' : pageTitle}</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/product/product-list.css"/>
</head>
<body>

<jsp:include page="../header-footer/header.jsp"/>

<!-- Breadcrumb -->
<div class="breadcrumb">
  <div class="container">
    <a href="${pageContext.request.contextPath}/trang-chu">Trang chủ</a>
    <i class="fa-solid fa-angle-right"></i>
    <span>${empty pageTitle ? 'Sản phẩm' : pageTitle}</span>
  </div>
</div>

<div class="pl-wrapper">
    <div class="pl-container">


        <%-- ===== SECTION: SUB-CATEGORY + BRANDS + FILTER ===== --%>
        <div class="pl-section-box">

            <%-- Tiêu đề danh mục --%>
            <div class="pl-section-title">
                <span class="pl-title-text">${empty pageTitle ? 'Sữa bột cho bé' : pageTitle}</span>
            </div>

            <%-- Sub-categories (icon row) --%>
            <div class="pl-subcats">
                <c:forEach var="cate" items="${categories}">
                    <a href="${pageContext.request.contextPath}/danh-muc/${cate.slug}"
                       class="pl-subcat ${cate.slug == categorySlug ? 'active' : ''}">
                        <div class="pl-subcat-img">
                            <c:choose>
                                <c:when test="${not empty cate.iconUrl}">
                                    <img src="${cate.iconUrl}" alt="${cate.name}"/>
                                </c:when>
                                <c:otherwise>
                                    <i class="fa-solid fa-bottle-droplet"></i>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <span>${cate.name}</span>
                    </a>
                </c:forEach>
            </div>

            <%-- Brand logos --%>
            <c:if test="${not empty brands}">
                <div class="pl-brands">
                    <c:forEach var="brand" items="${brands}">
                        <a href="${pageContext.request.contextPath}/thuong-hieu/${brand.slug}"
                           class="pl-brand-item ${brand.slug == brandSlug ? 'active' : ''}"
                           title="${brand.name}">
                            <img src="${brand.logoUrl}" alt="${brand.name}"/>
                        </a>
                    </c:forEach>
                </div>
            </c:if>


        </div>

        <%-- ===== SORT + PRODUCT GRID ===== --%>
        <div class="pl-content" id="pl-content">

            <%-- Sort bar --%>
            <div class="pl-sort-bar">
                <span class="pl-result-count">
                    <c:choose>
                        <c:when test="${not empty totalProducts}">${totalProducts} sản phẩm</c:when>
                        <c:when test="${not empty products}">${products.size()} sản phẩm</c:when>
                    </c:choose>
                </span>
                <div class="pl-sort-btns">
                    <span>Sắp xếp:</span>
                    <c:url var="sortNewestUrl" value="${baseListPath}">
                        <c:param name="sort" value="newest"/>
                        <c:param name="page" value="1"/>
                        <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}"/></c:if>
                        <c:if test="${appendSlugParam and not empty categorySlug}"><c:param name="slug" value="${categorySlug}"/></c:if>
                        <c:if test="${appendSlugParam and not empty brandSlug}"><c:param name="slug" value="${brandSlug}"/></c:if>
                    </c:url>
                    <c:url var="sortBestSellerUrl" value="${baseListPath}">
                        <c:param name="sort" value="bestseller"/>
                        <c:param name="page" value="1"/>
                        <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}"/></c:if>
                        <c:if test="${appendSlugParam and not empty categorySlug}"><c:param name="slug" value="${categorySlug}"/></c:if>
                        <c:if test="${appendSlugParam and not empty brandSlug}"><c:param name="slug" value="${brandSlug}"/></c:if>
                    </c:url>
                    <c:url var="sortPriceAscUrl" value="${baseListPath}">
                        <c:param name="sort" value="price_asc"/>
                        <c:param name="page" value="1"/>
                        <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}"/></c:if>
                        <c:if test="${appendSlugParam and not empty categorySlug}"><c:param name="slug" value="${categorySlug}"/></c:if>
                        <c:if test="${appendSlugParam and not empty brandSlug}"><c:param name="slug" value="${brandSlug}"/></c:if>
                    </c:url>
                    <c:url var="sortPriceDescUrl" value="${baseListPath}">
                        <c:param name="sort" value="price_desc"/>
                        <c:param name="page" value="1"/>
                        <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}"/></c:if>
                        <c:if test="${appendSlugParam and not empty categorySlug}"><c:param name="slug" value="${categorySlug}"/></c:if>
                        <c:if test="${appendSlugParam and not empty brandSlug}"><c:param name="slug" value="${brandSlug}"/></c:if>
                    </c:url>
                    <a href="${sortNewestUrl}" class="pl-sort-btn ${sort == 'newest' || empty sort ? 'active' : ''}">Mới nhất</a>
                    <a href="${sortBestSellerUrl}" class="pl-sort-btn ${sort == 'bestseller' ? 'active' : ''}">Bán chạy</a>
                    <a href="${sortPriceAscUrl}" class="pl-sort-btn ${sort == 'price_asc' ? 'active' : ''}">Giá tăng dần</a>
                    <a href="${sortPriceDescUrl}" class="pl-sort-btn ${sort == 'price_desc' ? 'active' : ''}">Giá giảm dần</a>
                </div>
            </div>

            <%-- Product Grid --%>
            <c:choose>
                <c:when test="${not empty products}">
                    <div class="pl-grid">
                        <c:forEach var="p" items="${products}">
                            <div class="pl-card">
                                <a class="pl-card-img" href="${pageContext.request.contextPath}/san-pham-chi-tiet/${p.slug}">
                                    <img src="${p.img}" alt="${p.name}" loading="lazy"/>
                                </a>
                                <div class="pl-card-body">
                                    <div class="pl-card-price">
                                        <c:choose>
                                            <c:when test="${p.originalPrice > p.price}">
                                                <del class="pl-old-price"><f:formatNumber value="${p.originalPrice}" pattern="#,##0"/>₫</del>
                                                <div class="pl-price-row">
                                                    <span class="pl-new-price"><f:formatNumber value="${p.price}" pattern="#,##0"/>₫</span>
                                                    <span class="pl-badge">-<f:formatNumber value="${(1 - p.price/p.originalPrice) * 100}" maxFractionDigits="0"/>%</span>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="pl-new-price"><f:formatNumber value="${p.price}" pattern="#,##0"/>₫</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <a class="pl-card-name" href="${pageContext.request.contextPath}/san-pham-chi-tiet/${p.slug}">${p.name}</a>
                                    <div class="pl-card-tags">
                                        <c:if test="${not empty p.category}"><span class="pl-tag">${p.category}</span></c:if>
                                        <c:if test="${not empty p.brand}"><span class="pl-tag">${p.brand}</span></c:if>
                                    </div>
                                    <c:if test="${p.soldCount > 0}">
                                        <div class="pl-sold">Đã bán
                                            <c:choose>
                                                <c:when test="${p.soldCount >= 1000}"><f:formatNumber value="${p.soldCount / 1000.0}" maxFractionDigits="1"/>k</c:when>
                                                <c:otherwise>${p.soldCount}</c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:if>
                                </div>
                                <div class="pl-card-footer">
                                    <button class="pl-btn-buy addToCartBtn" data-id="${p.id}">Chọn mua</button>
                                </div>
                            </div>
                        </c:forEach>
                    </div>

                    <%-- Pagination --%>
                    <c:if test="${totalPages > 1}">
                        <div class="pl-pagination">
                            <c:if test="${currentPage > 1}">
                                <c:url var="prevPageUrl" value="${baseListPath}">
                                    <c:param name="page" value="${currentPage - 1}"/>
                                    <c:param name="sort" value="${sort}"/>
                                    <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}"/></c:if>
                                    <c:if test="${appendSlugParam and not empty categorySlug}"><c:param name="slug" value="${categorySlug}"/></c:if>
                                    <c:if test="${appendSlugParam and not empty brandSlug}"><c:param name="slug" value="${brandSlug}"/></c:if>
                                </c:url>
                                <a href="${prevPageUrl}" class="pl-page-prev">Trang trước</a>
                            </c:if>
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <c:choose>
                                    <c:when test="${i == currentPage}"><span class="active">${i}</span></c:when>
                                    <c:when test="${i == 1 || i == totalPages || (i >= currentPage-2 && i <= currentPage+2)}">
                                        <c:url var="pageUrl" value="${baseListPath}">
                                            <c:param name="page" value="${i}"/>
                                            <c:param name="sort" value="${sort}"/>
                                            <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}"/></c:if>
                                            <c:if test="${appendSlugParam and not empty categorySlug}"><c:param name="slug" value="${categorySlug}"/></c:if>
                                            <c:if test="${appendSlugParam and not empty brandSlug}"><c:param name="slug" value="${brandSlug}"/></c:if>
                                        </c:url>
                                        <a href="${pageUrl}">${i}</a>
                                    </c:when>
                                    <c:when test="${i == currentPage-3 || i == currentPage+3}"><span class="dots">…</span></c:when>
                                </c:choose>
                            </c:forEach>
                            <c:if test="${currentPage < totalPages}">
                                <c:url var="nextPageUrl" value="${baseListPath}">
                                    <c:param name="page" value="${currentPage + 1}"/>
                                    <c:param name="sort" value="${sort}"/>
                                    <c:if test="${not empty searchKeyword}"><c:param name="q" value="${searchKeyword}"/></c:if>
                                    <c:if test="${appendSlugParam and not empty categorySlug}"><c:param name="slug" value="${categorySlug}"/></c:if>
                                    <c:if test="${appendSlugParam and not empty brandSlug}"><c:param name="slug" value="${brandSlug}"/></c:if>
                                </c:url>
                                <a href="${nextPageUrl}" class="pl-page-next">Trang sau</a>
                            </c:if>
                        </div>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <div class="pl-empty">
                        <i class="fa-solid fa-box-open"></i>
                        <p>Không tìm thấy sản phẩm nào.</p>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

    </div>
</div>

<jsp:include page="../header-footer/footer.jsp"/>

<script>
    // Banner slider
    let bSlide = 0;
    const bSlides = document.querySelectorAll('.pl-slide');
    function showBanner(n) {
        bSlides.forEach(s => s.style.display = 'none');
        bSlide = (n + bSlides.length) % bSlides.length;
        if (bSlides[bSlide]) bSlides[bSlide].style.display = 'block';
    }
    function plusBannerSlide(n) { showBanner(bSlide + n); }
    showBanner(0);
    setInterval(() => plusBannerSlide(1), 5000);

    function bindAddToCartHandlers(root) {
        const scope = root || document;
        scope.querySelectorAll('.addToCartBtn').forEach(btn => {
            if (btn.dataset.bound === '1') return;
            btn.dataset.bound = '1';
            btn.addEventListener('click', function () {
                if (typeof window.addToCart === 'function') {
                    window.addToCart(this.dataset.id, 1);
                } else if (typeof window.showCartToastError === 'function') {
                    window.showCartToastError('Không tải được module giỏ hàng, vui lòng tải lại trang.');
                }
            });
        });
    }

    function bindPagingAndSortAjax() {
        document.querySelectorAll('.pl-pagination a, .pl-sort-btn').forEach(link => {
            if (link.dataset.bound === '1') return;
            link.dataset.bound = '1';
            link.addEventListener('click', function (event) {
                event.preventDefault();
                const targetUrl = this.getAttribute('href');
                fetch(targetUrl, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                    .then(res => res.text())
                    .then(html => {
                        const parser = new DOMParser();
                        const doc = parser.parseFromString(html, 'text/html');
                        const newContent = doc.querySelector('#pl-content');
                        const currentContent = document.querySelector('#pl-content');
                        if (!newContent || !currentContent) {
                            window.location.href = targetUrl;
                            return;
                        }
                        currentContent.innerHTML = newContent.innerHTML;
                        window.history.pushState({}, '', targetUrl);
                        bindAddToCartHandlers(currentContent);
                        bindPagingAndSortAjax();
                        currentContent.scrollIntoView({ behavior: 'smooth', block: 'start' });
                    })
                    .catch(() => {
                        window.location.href = targetUrl;
                    });
            });
        });
    }

    bindAddToCartHandlers(document);
    bindPagingAndSortAjax();

    window.addEventListener('popstate', function () {
        window.location.reload();
    });
</script>
</body>
</html>
