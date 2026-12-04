<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>

    <title>Trang chủ</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/homepage/home-page.css"/>
</head>


<body>

<%-- Main Layout Container --%>
<div id="full-page">
    <jsp:include page="../header-footer/header.jsp"/>

    <div class="container main-layout">

        <%-- Left Sidebar --%>
        <aside class="sidebar">
            <div class="category-menu">
                <h3>DANH MỤC</h3>
                <ul>
                    <c:forEach var="cate" items="${categories}">
                        <li>
                            <a href="category?slug=${cate.slug}" class="cat-item">
                                <c:choose>
                                    <c:when test="${not empty cate.iconUrl}">
                                        <img src="${cate.iconUrl}" alt="" class="cat-icon-img"/>
                                    </c:when>
                                    <c:otherwise>
                                        <i class="fa-solid fa-caret-right"></i>
                                    </c:otherwise>
                                </c:choose>
                                <span>${cate.name}</span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </div>
            
            <div class="top-brands" style="margin-top: 20px;">
                <h3 style="padding-left: 15px; font-size: 14px; text-transform: uppercase;">Top Thương hiệu</h3>
                <div class="brand-list" style="padding: 0 15px;">
                    <c:forEach var="brand" items="${brands}">
                        <a href="brand?slug=${brand.slug}" class="brand-item-link" title="${brand.name}">
                            <img src="${brand.logoUrl}" alt="${brand.name}" class="brand-logo-img"/>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </aside>

        <%-- Right Main Content --%>
        <div class="main-content">
            
            <%-- Banner Slider --%>
            <section class="banner-slider">
                <div class="slider-container">
                    <div class="slides">
                        <div class="slide">
                            <img src="https://img.tgdd.vn/imgt/ecom/f_webp,fit_outside,quality_95/https://cdnv2.tgdd.vn/mwg-static/common/Banner/96/00/9600fca9384f7c1b5a084607d70109eb.png" alt="Banner 1"/>
                        </div>
                        <div class="slide">
                            <img src="https://img.tgdd.vn/imgt/ecom/f_webp,fit_outside,quality_95/https://cdnv2.tgdd.vn/mwg-static/common/Banner/07/ad/07ad97ae724e158fadd353ee912b1666.png" alt="Banner 2"/>
                        </div>
                        <div class="slide">
                            <img src="https://img.tgdd.vn/imgt/ecom/f_webp,fit_outside,quality_95/https://cdnv2.tgdd.vn/mwg-static/common/Banner/fb/9a/fb9ae8d0df1cf607effa9d5368573832.png" alt="Banner 3"/>
                        </div>
                        <div class="slide">
                            <img src="https://img.tgdd.vn/imgt/ecom/f_webp,fit_outside,quality_95/https://cdnv2.tgdd.vn/mwg-static/common/Banner/9d/c6/9dc64b60a09002aa23e604c25bf5ea45.png" alt="Banner 4"/>
                        </div>
                    </div>
                </div>
                <button class="prev" onclick="plusSlides(-1)">&#10094;</button>
                <button class="next" onclick="plusSlides(1)">&#10095;</button>
            </section>

            <main id="main" class="site-main" style="padding: 0;">

                <%--Flash Sale --%>
                <div class="section-container flash-sale-section">
                    <section class="head-text">
                        <div class="text">
                            <i class="fa-solid fa-bolt" style="margin-right: 10px;"></i> FLASH SALE
                            <span id="flash-sale-countdown" style="margin-left: 15px; font-weight: normal; font-size: 16px; color: #333;"></span>
                        </div>
                    </section>

                    <div class="flash-sale-carousel" id="flash-sale-carousel">
                        <c:if test="${not empty product_best_seller and not empty product_best_seller[0].endTime}">
                            <input type="hidden" id="flash-sale-end-time" value="${product_best_seller[0].endTime.time}" />
                        </c:if>

                        <button class="flash-sale-nav flash-sale-prev" type="button" aria-label="Sản phẩm trước">&#10094;</button>
                        <div class="flash-sale-track-container">
                            <div class="flash-sale-track">
                                <c:forEach var="pr" items="${product_best_seller}">
                                    <div class="product-detail flash-sale-item">
                                        <a href="${pageContext.request.contextPath}/san-pham-chi-tiet/${pr.slug}">
                                            <img src="${pr.img}" alt="${pr.name}"/>
                                        </a>

                                        <div class="price-wrapper">
                                            <c:choose>
                                                <c:when test="${pr.originalPrice > pr.price}">
                                                    <p class="old-price">
                                                        <f:formatNumber value="${pr.originalPrice}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                                    </p>
                                                    <div class="new-price-row">
                                                        <span class="new-price">
                                                            <f:formatNumber value="${pr.price}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                                        </span>
                                                        <span class="discount-badge">
                                                            -<f:formatNumber value="${(1 - pr.price/pr.originalPrice) * 100}" maxFractionDigits="0"/>%
                                                        </span>
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <p class="price">
                                                        <f:formatNumber value="${pr.price}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                                    </p>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>

                                        <p class="name">${pr.name}</p>

                                        <%-- Progress Bar --%>
                                        <div class="flash-sale-progress" style="margin-bottom: 5px;">
                                            <div class="progress-bg" style="background: #ffbda6; border-radius: 10px; height: 16px; position: relative; overflow: hidden;">
                                                <div class="progress-bar" style="width: ${(pr.soldCount * 100.0) / pr.quantity}%; background: #e31b23; height: 100%; border-radius: 10px;"></div>
                                                <div style="position: absolute; top: 0; left: 0; width: 100%; text-align: center; color: #fff; font-size: 10px; line-height: 16px; font-weight: bold; text-transform: uppercase;">
                                                    Đã bán ${pr.soldCount}
                                                </div>
                                            </div>
                                        </div>

                                        <a href="javascript:void(0)" data-product-id="${pr.id}" onclick="addToCart(this.getAttribute('data-product-id'), 1)" class="buy addToCartBtn">Chọn mua</a>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                        <button class="flash-sale-nav flash-sale-next" type="button" aria-label="Sản phẩm tiếp theo">&#10095;</button>
                    </div>
                </div>

                <%-- Sản Phẩm Mới --%>
                <div class="section-container">
                    <section class="head-text">
                        <div class="text">SẢN PHẨM MỚI</div>
                    </section>
                    <div class="element-product element-product--2rows">
                        <c:forEach var="p" items="${productsNew}" end="7">
                            <div class="product-detail">
                                <a href="${pageContext.request.contextPath}/san-pham-chi-tiet/${p.slug}"> 
                                    <img src="${p.img}" alt="${p.name}"/>
                                </a>
                                
                                <div class="price-wrapper">
                                    <c:choose>
                                        <c:when test="${p.originalPrice > p.price}">
                                            <p class="old-price">
                                                <f:formatNumber value="${p.originalPrice}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                            </p>
                                            <div class="new-price-row">
                                                <span class="new-price">
                                                    <f:formatNumber value="${p.price}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                                </span>
                                                <span class="discount-badge">
                                                    -<f:formatNumber value="${(1 - p.price/p.originalPrice) * 100}" maxFractionDigits="0"/>%
                                                </span>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <p class="price">
                                                <f:formatNumber value="${p.price}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                            </p>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <p class="name">${p.name}</p>

                                <a href="javascript:void(0)" data-product-id="${p.id}" onclick="addToCart(this.getAttribute('data-product-id'), 1)" class="buy addToCartBtn">Chọn mua</a>
                            </div>
                        </c:forEach>
                    </div>
                    <div class="view-all-wrapper">
                        <a href="${pageContext.request.contextPath}/san-pham-moi" class="view-all-btn">Xem tất cả sản phẩm &rsaquo;</a>
                    </div>
                </div>

                <%-- Sữa Cho Người Lớn --%>
                <div class="section-container">
                    <section class="head-text">
                        <div class="text">SỮA CHO NGƯỜI LỚN</div>
                    </section>
                    <div class="element-product">
                            <c:forEach var="pn" items="${product_adult}">
                                <div class="product-detail">
                                    <a href="${pageContext.request.contextPath}/san-pham-chi-tiet/${pn.slug}"> 
                                        <img src="${pn.img}" alt="${pn.name}"/>
                                    </a>
                                    
                                    <div class="price-wrapper">
                                        <c:choose>
                                            <c:when test="${pn.originalPrice > pn.price}">
                                                <p class="old-price">
                                                    <f:formatNumber value="${pn.originalPrice}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                                </p>
                                                <div class="new-price-row">
                                                    <span class="new-price">
                                                        <f:formatNumber value="${pn.price}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                                    </span>
                                                    <span class="discount-badge">
                                                        -<f:formatNumber value="${(1 - pn.price/pn.originalPrice) * 100}" maxFractionDigits="0"/>%
                                                    </span>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <p class="price">
                                                    <f:formatNumber value="${pn.price}" type="number" pattern="#,##0" currencySymbol="₫"/>₫
                                                </p>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <p class="name">${pn.name}</p>
                                    <a href="javascript:void(0)" data-product-id="${pn.id}" onclick="addToCart(this.getAttribute('data-product-id'), 1)" class="buy addToCartBtn">Chọn mua</a>
                                </div>
                            </c:forEach>
                        </div>
                    <div class="view-all-wrapper">
                        <a href="${pageContext.request.contextPath}/san-pham-nguoi-lon" class="view-all-btn">Xem tất cả sản phẩm &rsaquo;</a>
                    </div>
                </div>

            </main>
        </div>
    </div>
</div>

<jsp:include page="../header-footer/footer.jsp"/>
<script src="${pageContext.request.contextPath}/UTIL/cart-utils.js"></script>
<script>
    document.addEventListener("DOMContentLoaded", function () {
        // Flash Sale Countdown
        const endTimeInput = document.getElementById('flash-sale-end-time');
        if (endTimeInput) {
            const endTime = parseInt(endTimeInput.value);
            const countdownEl = document.getElementById('flash-sale-countdown');
            function updateCountdown() {
                const dist = endTime - new Date().getTime();
                if (dist < 0) { if(countdownEl) countdownEl.innerHTML = 'ĐÃ KẾT THÚC'; return; }
                const h = Math.floor((dist % 86400000) / 3600000);
                const m = Math.floor((dist % 3600000) / 60000);
                const s = Math.floor((dist % 60000) / 1000);
                if(countdownEl) countdownEl.innerHTML =
                    (h<10?'0'+h:h)+' : '+(m<10?'0'+m:m)+' : '+(s<10?'0'+s:s);
            }
            if (countdownEl && !isNaN(endTime)) { setInterval(updateCountdown,1000); updateCountdown(); }
        }

        // Flash Sale Carousel
        const flashSaleCarousel = document.getElementById('flash-sale-carousel');
        if (flashSaleCarousel) {
            const track = flashSaleCarousel.querySelector('.flash-sale-track');
            const items = flashSaleCarousel.querySelectorAll('.flash-sale-item');
            const prevBtn = flashSaleCarousel.querySelector('.flash-sale-prev');
            const nextBtn = flashSaleCarousel.querySelector('.flash-sale-next');
            let currentIndex = 0;

            function getVisibleItems() {
                if (window.innerWidth <= 480) return 1;
                if (window.innerWidth <= 768) return 2;
                if (window.innerWidth <= 1100) return 3;
                return 4;
            }

            function updateCarousel() {
                if (!track || items.length === 0) return;

                const visibleItems = getVisibleItems();
                const maxIndex = Math.max(0, items.length - visibleItems);
                currentIndex = Math.max(0, Math.min(currentIndex, maxIndex));

                const activeItem = items[currentIndex];
                const offsetX = activeItem ? activeItem.offsetLeft : 0;
                track.style.transform = 'translateX(-' + offsetX + 'px)';

                const showNav = items.length > 4;
                prevBtn.style.display = showNav ? 'flex' : 'none';
                nextBtn.style.display = showNav ? 'flex' : 'none';

                prevBtn.disabled = currentIndex <= 0;
                nextBtn.disabled = currentIndex >= maxIndex;
            }

            prevBtn.addEventListener('click', function () {
                currentIndex -= 1;
                updateCarousel();
            });

            nextBtn.addEventListener('click', function () {
                currentIndex += 1;
                updateCarousel();
            });

            window.addEventListener('resize', updateCarousel);
            updateCarousel();
        }

        // const addToCartButtons = document.querySelectorAll('.addToCartBtn'); // Lấy tất cả các nút "Chọn mua"

        // addToCartButtons.forEach(button => {
        //     button.addEventListener('click', function () {
        //         const productId = this.getAttribute('data-id'); // Lấy ID sản phẩm từ thuộc tính data-id

        //         // Gửi yêu cầu AJAX tới servlet add-cart
        //         fetch('add-cart?pid=' + productId, {
        //             method: 'GET',
        //         })
        //             .then(response => response.text())  // Nhận phản hồi từ server
        //             .then(data => {
        //                 if (data === 'success') {
        //                     alert('Sản phẩm đã được thêm vào giỏ hàng!');
        //                 } else {
        //                     alert('Có lỗi xảy ra, vui lòng thử lại.');
        //                 }
        //             })
        //             .catch(error => {
        //                 console.error('Có lỗi xảy ra:', error);
        //             });
        //     });
        // });
        
        // Auto-play slider
        showSlides(slideIndex);
        setInterval(() => plusSlides(1), 5000);
    });

    // Slider Logic
    let slideIndex = 1;
    function plusSlides(n) {
        showSlides(slideIndex += n);
    }
    function showSlides(n) {
        let i;
        let slides = document.getElementsByClassName("slide");
        if (n > slides.length) {slideIndex = 1}
        if (n < 1) {slideIndex = slides.length}
        for (i = 0; i < slides.length; i++) {
            slides[i].style.display = "none";
        }
        if (slides.length > 0)
            slides[slideIndex-1].style.display = "block";
    }
</script>

</body>
</html>