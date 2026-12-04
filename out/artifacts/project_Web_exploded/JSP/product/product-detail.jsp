<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix = "c" uri = "http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix = "f" uri = "http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Sản phẩm chi tiết</title>
  <jsp:include page="../header-footer/head-assets.jsp"/>
  <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/product/product-detail.css">
</head>
<body>
<jsp:include page="../header-footer/header.jsp"/>

<main class="product-page">
  <section class="pd-hero">
    <div class="pd-breadcrumb">
      <div class="container">
        <a href="trang-chu">Trang chủ</a> <i class="fa-solid fa-angle-right"></i>
        <c:url var="allProductsUrl" value="/san-pham" />
        <c:choose>
          <c:when test="${not empty detail.categorySlug}">
            <c:url var="categoryUrl" value="/category">
              <c:param name="slug" value="${detail.categorySlug}" />
            </c:url>
            <a href="${categoryUrl}">${detail.category != null ? detail.category : 'Sản phẩm'}</a>
          </c:when>
          <c:otherwise>
            <a href="${allProductsUrl}">${detail.category != null ? detail.category : 'Sản phẩm'}</a>
          </c:otherwise>
        </c:choose>
        <i class="fa-solid fa-angle-right"></i>
        <span>${detail.name}</span>
      </div>
    </div>

    <div class="container">
      <div class="pd-hero-grid">
        <div class="pd-gallery">
          <div class="main-image-container">
            <div class="main-image">
              <img src="${detail.img}" alt="${detail.name}" id="mainImg" />
            </div>
            <button type="button"
                    class="btn-wishlist ${isWishlisted ? 'active' : ''}"
                    id="wishlistBtn"
                    data-id="${detail.id}"
                    aria-label="Yêu thích sản phẩm"
                    aria-pressed="${isWishlisted ? 'true' : 'false'}"
                    title="${isWishlisted ? 'Đã yêu thích' : 'Yêu thích'}">
                <i class="fa-solid fa-heart" aria-hidden="true"></i>
            </button>
          </div>

          <div class="thumbnail-list">
            <div class="thumb active"><img src="${detail.img}" onclick="changeImage(this)" /></div>
            <c:if test="${not empty detail.imageGallery}">
                <c:forEach var="imgUrl" items="${detail.imageGallery}">
                    <div class="thumb"><img src="${imgUrl}" onclick="changeImage(this)" /></div>
                </c:forEach>
            </c:if>
          </div>
        </div>

        <div class="pd-info">
          <div class="pd-tag-row">
            <span class="pd-tag">Premium Quality</span>
            <span class="pd-sku">SKU: ${detail.id}</span>
            <span class="pd-stock">${detail.quantity > 0 ? 'Còn hàng' : 'Hết hàng'}</span>
          </div>

          <h1 class="pd-title">${detail.name}</h1>

          <div class="pd-rating">
            <c:if test="${not empty comments}">
                <div class="stars">
                  <c:forEach begin="1" end="5" var="i">
                    <c:choose>
                        <c:when test="${averageRating >= i}">
                            <i class="fa-solid fa-star"></i>
                        </c:when>
                         <c:when test="${averageRating >= i - 0.5}">
                            <i class="fa-solid fa-star-half-stroke"></i>
                        </c:when>
                        <c:otherwise>
                             <i class="fa-regular fa-star"></i>
                        </c:otherwise>
                    </c:choose>
                  </c:forEach>
                </div>
                <span class="rating-count">(${count5 + count4 + count3 + count2 + count1} đánh giá)</span>
            </c:if>
            <span class="sold-count">Đã bán ${detail.soldCount}</span>
          </div>

          <div class="pd-price-row">
            <c:choose>
              <c:when test="${detail.originalPrice > detail.price && detail.originalPrice > 0}">
                <div class="pd-old-price">
                  <f:formatNumber value="${detail.originalPrice}" type="number" pattern="#,##0" />₫
                </div>
                <div class="pd-price pd-price--sale">
                  <f:formatNumber value="${detail.price}" type="number" pattern="#,##0" />₫
                </div>
              </c:when>
              <c:otherwise>
                <div class="pd-price">
                  <f:formatNumber value="${detail.price}" type="number" pattern="#,##0" />₫
                </div>
              </c:otherwise>
            </c:choose>
          </div>

          <div class="pd-feature-card">
            <c:choose>
                <c:when test="${not empty detail.features}">
                    <c:forEach var="feat" items="${detail.features}">
                        <div class="pd-feature-item">
                          <i class="fa-solid fa-check"></i>
                          <span>${feat}</span>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                  <div class="pd-feature-item">
                    <i class="fa-solid fa-check"></i>
                    <span>Thương hiệu: ${detail.brand != null ? detail.brand : 'Đang cập nhật'}</span>
                  </div>
                  <div class="pd-feature-item">
                    <i class="fa-solid fa-check"></i>
                    <span>Xuất xứ: ${detail.origin != null ? detail.origin : 'Đang cập nhật'}</span>
                  </div>
                  <c:if test="${not empty detail.age}">
                    <div class="pd-feature-item">
                      <i class="fa-solid fa-check"></i>
                      <span>Phù hợp cho: ${detail.age}</span>
                    </div>
                  </c:if>
                  <c:if test="${not empty detail.weight}">
                    <div class="pd-feature-item">
                      <i class="fa-solid fa-check"></i>
                      <span>Trọng lượng: ${detail.weight}</span>
                    </div>
                  </c:if>
                </c:otherwise>
            </c:choose>
          </div>

          <div class="pd-actions">
            <c:set var="__pdStock" value="${detail.quantity}"/>
            <c:set var="__pdMax" value="${__pdStock lt 99 ? __pdStock : 99}"/>
            <div class="quantity-control-group">
              <span class="qty-label">Số lượng</span>
              <div class="qty-input-box" data-stock="${__pdStock}" data-max="${__pdMax}">
                  <button type="button" onclick="decreaseQty()">-</button>
                  <input type="number" id="quantity" value="1" min="1" max="${__pdMax le 0 ? 1 : __pdMax}" data-max="${__pdMax le 0 ? 1 : __pdMax}"/>
                  <button type="button" onclick="increaseQty()">+</button>
              </div>
                  <div class="pd-stock-hint">Chỉ còn ${__pdStock} sản phẩm</div>
              <c:if test="${__pdStock le 0}">
                  <div class="pd-stock-hint pd-stock-hint--out">Tạm hết hàng</div>
              </c:if>
            </div>

            <div class="action-buttons-group">
              <button id="addToCartBtn" class="btn-add-cart-blue" data-id="${detail.id}">
                <i class="fa-solid fa-cart-shopping"></i>
                <span>Thêm vào giỏ hàng</span>
              </button>
              <button class="btn-buy-now-red">
                <span>Mua ngay</span>
              </button>
            </div>
          </div>

          <div class="pd-guarantees">
            <div class="pd-guarantee-item">
              <i class="fa-regular fa-gem"></i>
              <span>Chính hãng 100%</span>
            </div>
            <div class="pd-guarantee-item">
              <i class="fa-solid fa-truck-fast"></i>
              <span>Giao hàng miễn phí</span>
            </div>
            <div class="pd-guarantee-item">
              <i class="fa-regular fa-clock"></i>
              <span>Đổi trả 7 ngày</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <section class="pd-tabs">
    <div class="container">
      <div class="pd-tabs-shell">
        <input type="radio" name="pd-tab" id="pd-tab-desc" checked />
        <input type="radio" name="pd-tab" id="pd-tab-nutri" />

        <div class="pd-tab-labels">
          <label for="pd-tab-desc">Mô tả sản phẩm</label>
          <label for="pd-tab-nutri">Thành phần dinh dưỡng</label>
        </div>

        <div class="pd-tab-panels">
          <div class="pd-tab-panel pd-desc-panel">
            <div class="pd-desc-grid">
              <div>
                <h3>Dinh dưỡng hoàn hảo cho khởi đầu vượt trội</h3>
                <c:choose>
                    <c:when test="${not empty detail.description}">
                        <p>${detail.description}</p>
                    </c:when>
                    <c:otherwise>
                        <p><strong>${detail.name}</strong> là dòng sữa bột cao cấp giúp bé phát triển toàn diện.</p>
                        <p>Sản phẩm cung cấp đầy đủ các vitamin và khoáng chất thiết yếu cho sự phát triển của trẻ trong giai đoạn <strong>${detail.age}</strong>.</p>
                        <p>Hỗ trợ tiêu hóa, tăng cường hệ miễn dịch và phát triển trí não vượt trội.</p>
                    </c:otherwise>
                </c:choose>
                <div class="pd-desc-points">
                  <div class="pd-desc-point"><i class="fa-solid fa-circle-check"></i><span>Bổ sung DHA & ARA hỗ trợ phát triển trí não.</span></div>
                  <div class="pd-desc-point"><i class="fa-solid fa-circle-check"></i><span>GOS/FOS cải thiện hệ vi sinh đường ruột.</span></div>
                  <div class="pd-desc-point"><i class="fa-solid fa-circle-check"></i><span>Canxi & Vitamin D3 hỗ trợ xương răng chắc khỏe.</span></div>
                </div>
              </div>
              <div class="pd-desc-visual">
                <div class="pd-desc-card"></div>
              </div>
            </div>
          </div>

          <div class="pd-tab-panel pd-nutri-panel">
            <div class="pd-nutri-grid">
              <div class="pd-nutri-table">
                <div class="pd-nutri-row">
                  <span>Thương hiệu</span>
                  <span>${detail.brand != null ? detail.brand : 'Đang cập nhật'}</span>
                </div>
                <div class="pd-nutri-row">
                  <span>Xuất xứ</span>
                  <span>${detail.origin != null ? detail.origin : 'Đang cập nhật'}</span>
                </div>
                <div class="pd-nutri-row">
                  <span>Độ tuổi / Đối tượng</span>
                  <span>${detail.age}</span>
                </div>
                <div class="pd-nutri-row">
                  <span>Khối lượng</span>
                  <span>${detail.weight}</span>
                </div>
                <div class="pd-nutri-row">
                  <span>Nhiệt độ pha</span>
                  <span>${detail.temperature}</span>
                </div>
                <c:if test="${not empty detail.flavor}">
                  <div class="pd-nutri-row">
                    <span>Hương vị</span>
                    <span>${detail.flavor}</span>
                  </div>
                </c:if>
                <c:if test="${not empty detail.yield}">
                  <div class="pd-nutri-row">
                    <span>Quy cách pha</span>
                    <span>${detail.yield}</span>
                  </div>
                </c:if>
                <div class="pd-nutri-row">
                  <span>Hạn sử dụng</span>
                  <span>Xem trên bao bì</span>
                </div>
              </div>
              <div class="pd-nutri-note">
                <h4>Gợi ý dinh dưỡng</h4>
                <p>Thông tin chi tiết về thành phần dinh dưỡng sẽ được cập nhật trên bao bì sản phẩm.</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <section class="pd-related">
    <div class="container">
      <div class="pd-related-head">
        <h3>Sản phẩm liên quan</h3>
      </div>
      <div class="pd-related-grid">
        <c:if test="${not empty relatedProducts}">
            <c:forEach var="rp" items="${relatedProducts}">
              <div class="pd-related-card">
                <a href="${pageContext.request.contextPath}/san-pham-chi-tiet/${rp.slug}">
                  <div class="pd-related-thumb">
                    <img src="${rp.img}" alt="${rp.name}" />
                  </div>
                  <div class="pd-related-body">
                    <div class="r-name">${rp.name}</div>
                    <div class="r-price"><f:formatNumber value="${rp.price}" type="number" pattern="#,##0" />₫</div>
                    <span class="pd-related-cta">Chi tiết</span>
                  </div>
                </a>
              </div>
            </c:forEach>
        </c:if>
        <c:if test="${empty relatedProducts}">
          <div class="pd-related-empty">Không có sản phẩm tương tự.</div>
        </c:if>
      </div>
    </div>
  </section>

  <section class="pd-reviews">
    <div class="container">
      <div class="review-section">
        <div class="review-section__header">
          <h3>Khách hàng đánh giá</h3>
          <c:if test="${count5 + count4 + count3 + count2 + count1 > 0}">
            <span class="review-count-badge">${count5 + count4 + count3 + count2 + count1} đánh giá</span>
          </c:if>
        </div>

  <c:set var="totalReviews" value="${count5 + count4 + count3 + count2 + count1}"/>

  <%-- Tổng quan đánh giá --%>
  <div class="review-summary">
    <div class="review-summary__score">
      <div class="rs-score-num">
        <c:choose>
          <c:when test="${totalReviews > 0}">
            <f:formatNumber value="${averageRating}" maxFractionDigits="1"/>
          </c:when>
          <c:otherwise>0.0</c:otherwise>
        </c:choose>
        <span class="rs-score-max">/5</span>
      </div>
      <div class="rs-score-stars">
        <c:forEach begin="1" end="5" var="i">
          <c:choose>
            <c:when test="${averageRating >= i}"><i class="fa-solid fa-star"></i></c:when>
            <c:when test="${averageRating >= i - 0.5}"><i class="fa-solid fa-star-half-stroke"></i></c:when>
            <c:otherwise><i class="fa-regular fa-star"></i></c:otherwise>
          </c:choose>
        </c:forEach>
      </div>
      <div class="rs-score-total">
        <c:choose>
          <c:when test="${totalReviews > 0}">${totalReviews} đánh giá</c:when>
          <c:otherwise>Chưa có đánh giá</c:otherwise>
        </c:choose>
      </div>
    </div>

    <div class="review-summary__stats">
      <c:forEach begin="1" end="5" var="i">
        <c:set var="starNum" value="${6 - i}"/>
        <c:set var="starCount" value="${starNum == 5 ? count5 : (starNum == 4 ? count4 : (starNum == 3 ? count3 : (starNum == 2 ? count2 : count1)))}"/>
        <c:set var="starPercent" value="${starNum == 5 ? percent5 : (starNum == 4 ? percent4 : (starNum == 3 ? percent3 : (starNum == 2 ? percent2 : percent1)))}"/>
        <div class="rs-stat-row">
          <span class="rs-stat-label">${starNum} <i class="fa-solid fa-star"></i></span>
          <div class="rs-stat-bar"><div class="rs-stat-fill" style="width:${starPercent}%"></div></div>
          <span class="rs-stat-count">${starCount}</span>
        </div>
      </c:forEach>
    </div>

    <div class="review-summary__action">
      <button type="button" id="openReviewBtn" class="btn-review-open">
        <i class="fa-regular fa-pen-to-square"></i>
        <span>Viết đánh giá</span>
      </button>
    </div>
  </div>

  <%-- Form đánh giá (ẩn mặc định) --%>
  <div id="review-form" class="review-form" style="display: none;">
    <div class="review-form__header">
      <h4>Đánh giá của bạn về <span class="rf-product-name">${detail.name}</span></h4>
    </div>
    <form id="submitReviewForm" action="${pageContext.request.contextPath}/add-comment" method="post">
      <input type="hidden" name="product_id" value="${detail.id}" />

      <div class="rf-rating-group">
        <label>Chấm điểm sản phẩm</label>
        <div id="star-rating" class="rf-stars">
          <i class="fa-regular fa-star" data-value="1"></i>
          <i class="fa-regular fa-star" data-value="2"></i>
          <i class="fa-regular fa-star" data-value="3"></i>
          <i class="fa-regular fa-star" data-value="4"></i>
          <i class="fa-regular fa-star" data-value="5"></i>
        </div>
        <input type="hidden" id="ratingValue" name="rating" value="0" />
        <span class="rf-rating-hint" id="ratingHint">Hãy chọn số sao</span>
      </div>

      <div class="rf-content-group">
        <label for="reviewText">Cảm nhận của bạn</label>
        <textarea id="reviewText" name="content" rows="4"
                  placeholder="Hãy chia sẻ trải nghiệm của bạn về sản phẩm này..."></textarea>
      </div>

      <div class="rf-actions">
        <button type="button" class="btn-review-cancel" id="cancelReviewBtn">Hủy</button>
        <button type="submit" class="btn-review-submit">
          <i class="fa-solid fa-paper-plane"></i> Gửi đánh giá
        </button>
      </div>
    </form>
  </div>

  <%-- Danh sách đánh giá --%>
  <div class="review-list">
    <c:choose>
      <c:when test="${not empty comments}">
        <c:forEach var="comment" items="${comments}">
          <div class="review-item">
            <div class="review-item__avatar">
              <c:set var="initial" value="${not empty comment.nameCus ? comment.nameCus.substring(0,1).toUpperCase() : '?'}"/>
              <span>${initial}</span>
            </div>
            <div class="review-item__body">
              <div class="review-item__top">
                <span class="review-item__name">${comment.nameCus}</span>
                <span class="review-item__date">
                  <f:formatDate value="${comment.createdAt}" pattern="dd/MM/yyyy"/>
                </span>
              </div>
              <div class="review-item__stars">
                <c:forEach begin="1" end="5" var="i">
                  <c:choose>
                    <c:when test="${comment.rating >= i}"><i class="fa-solid fa-star"></i></c:when>
                    <c:otherwise><i class="fa-regular fa-star"></i></c:otherwise>
                  </c:choose>
                </c:forEach>
              </div>
              <p class="review-item__content">${comment.content}</p>
            </div>
          </div>
        </c:forEach>
      </c:when>
      <c:otherwise>
        <div class="review-empty">
          <i class="fa-regular fa-comment-dots"></i>
          <p>Chưa có đánh giá nào. Hãy là người đầu tiên đánh giá sản phẩm này!</p>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
  </div>
    </div>
  </section>
</main>

<!-- Font Awesome để hiển thị sao -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />

    <jsp:include page="../header-footer/footer.jsp"/>
    <script src="${pageContext.request.contextPath}/UTIL/cart-utils.js"></script>
    <script src="${pageContext.request.contextPath}/UTIL/product-detail-utils.js"></script>
</body>
</html>
