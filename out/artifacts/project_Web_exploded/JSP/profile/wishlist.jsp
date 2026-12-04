<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Danh sách yêu thích</title>

    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
    <link
      href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=Baloo+2:wght@600;700&display=swap"
      rel="stylesheet"
    />
    <jsp:include page="../header-footer/head-assets.jsp" />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/profile/wishlist.css"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/profile/profile-sidebar.css"
    />
  </head>
  <body>
    <jsp:include page="../header-footer/header.jsp" />

    <div class="profile-page">
      <div class="profile-wrapper">
        <jsp:include page="_sidebar.jsp">
          <jsp:param name="active" value="wishlist" />
        </jsp:include>

        <section class="wishlist-content">
          <div class="wishlist-card">
            <header class="wishlist-header">
              <h1>Danh sách yêu thích</h1>
              <div class="wishlist-actions">
                <a href="#" id="selectAllWishlist">Chọn tất cả</a>
                <a href="#" id="deleteSelectedWishlist">Xoá</a>
              </div>
            </header>

            <div class="wishlist-grid">
              <c:forEach var="wl" items="${wishlist}">
                <article class="wish-item" data-product-id="${wl.product_id}">
                  <label class="check-wrap" aria-label="Chọn sản phẩm">
                    <input type="checkbox" class="wish-check" data-product-id="${wl.product_id}" />
                    <span></span>
                  </label>

                  <a href="${pageContext.request.contextPath}/san-pham-chi-tiet/${wl.slug}">
                    <img src="${wl.thumbnailUrl}" alt="${wl.name}" />
                  </a>

                  <div class="wish-info">
                    <h3>${wl.name}</h3>

                    <c:choose>
                      <c:when test="${wl.originalPrice > wl.currentPrice}">
                        <p class="old-price">
                          <f:formatNumber value="${wl.originalPrice}" pattern="#,##0"/>₫
                        </p>

                        <div class="price-row">
                          <strong>
                            <f:formatNumber value="${wl.currentPrice}" pattern="#,##0"/>₫
                          </strong>

                          <span class="discount">
                            -
                            <f:formatNumber
                              value="${(1.0 - wl.currentPrice / wl.originalPrice) * 100}"
                              maxFractionDigits="0"/>
                            %
                          </span>
                        </div>
                      </c:when>

                      <c:otherwise>
                        <div class="price-row">
                          <strong>
                            <f:formatNumber value="${wl.currentPrice}" pattern="#,##0"/>₫
                          </strong>
                        </div>
                      </c:otherwise>
                    </c:choose>
                  </div>
                </article>
              </c:forEach>

              <c:if test="${empty wishlist}">
                <p class="wishlist-empty">Chưa có sản phẩm yêu thích.</p>
              </c:if>
            </div>
          </div>
        </section>
      </div>
    </div>

    <jsp:include page="../header-footer/footer.jsp" />
    <script>
      (function () {
        var endpoint = "${pageContext.request.contextPath}/ca-nhan/san-pham-yeu-thich";
        var selectAllBtn = document.getElementById("selectAllWishlist");
        var deleteBtn = document.getElementById("deleteSelectedWishlist");
        var grid = document.querySelector(".wishlist-grid");

        function getChecks() {
          return Array.prototype.slice.call(document.querySelectorAll(".wish-check"));
        }

        function getSelectedChecks() {
          return getChecks().filter(function (check) {
            return check.checked;
          });
        }

        function syncSelectAllText() {
          if (!selectAllBtn) return;
          var checks = getChecks();
          var allSelected = checks.length > 0 && checks.every(function (check) {
            return check.checked;
          });
          selectAllBtn.textContent = allSelected ? "Bỏ chọn" : "Chọn tất cả";
        }

        function showEmptyState() {
          if (!grid || grid.querySelector(".wish-item")) return;
          if (!grid.querySelector(".wishlist-empty")) {
            var empty = document.createElement("p");
            empty.className = "wishlist-empty";
            empty.textContent = "Chưa có sản phẩm yêu thích.";
            grid.appendChild(empty);
          }
        }

        if (grid) {
          grid.addEventListener("change", function (event) {
            if (event.target && event.target.classList.contains("wish-check")) {
              syncSelectAllText();
            }
          });
        }

        if (selectAllBtn) {
          selectAllBtn.addEventListener("click", function (event) {
            event.preventDefault();
            var checks = getChecks();
            var shouldCheck = !checks.every(function (check) {
              return check.checked;
            });
            checks.forEach(function (check) {
              check.checked = shouldCheck;
            });
            syncSelectAllText();
          });
        }

        if (deleteBtn) {
          deleteBtn.addEventListener("click", function (event) {
            event.preventDefault();

            var selected = getSelectedChecks();
            if (selected.length === 0) {
              if (typeof window.showCartToastError === "function") {
                window.showCartToastError("Vui lòng chọn sản phẩm cần xoá.");
              }
              return;
            }

            var body = new URLSearchParams();
            body.set("action", "removeMany");
            body.set("ajax", "true");
            body.set("format", "json");
            selected.forEach(function (check) {
              body.append("productId", check.getAttribute("data-product-id"));
            });

            deleteBtn.classList.add("is-disabled");
            deleteBtn.setAttribute("aria-disabled", "true");

            fetch(endpoint, {
              method: "POST",
              headers: {
                Accept: "application/json",
                "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
                "X-Requested-With": "XMLHttpRequest"
              },
              credentials: "same-origin",
              body: body.toString()
            })
              .then(function (res) {
                return res.json().then(function (data) {
                  return { ok: res.ok, status: res.status, data: data };
                }).catch(function () {
                  return { ok: res.ok, status: res.status, data: null };
                });
              })
              .then(function (result) {
                var data = result.data || {};

                if (result.status === 401 || data.status === "unauthorized") {
                  if (typeof window.showCartToastError === "function") {
                    window.showCartToastError(data.message || "Vui lòng đăng nhập để thao tác danh sách yêu thích.");
                  }
                  if (data.loginUrl) {
                    window.setTimeout(function () {
                      window.location.href = data.loginUrl;
                    }, 700);
                  }
                  return;
                }

                if (!result.ok || data.success === false) {
                  if (typeof window.showCartToastError === "function") {
                    window.showCartToastError(data.message || "Không thể xoá sản phẩm đã chọn.");
                  }
                  return;
                }

                selected.forEach(function (check) {
                  var item = check.closest(".wish-item");
                  if (item) item.remove();
                });
                syncSelectAllText();
                showEmptyState();

                if (typeof window.showAddToCartToast === "function") {
                  window.showAddToCartToast({
                    title: data.message || "Đã xoá sản phẩm yêu thích",
                    name: "Danh sách yêu thích đã được cập nhật.",
                    hideFooter: true
                  });
                }
              })
              .catch(function (err) {
                if (typeof window.showCartToastError === "function") {
                  window.showCartToastError("Không kết nối được máy chủ. Vui lòng thử lại!");
                }
                if (window.console && console.error) {
                  console.error("wishlist delete error:", err);
                }
              })
              .finally(function () {
                deleteBtn.classList.remove("is-disabled");
                deleteBtn.setAttribute("aria-disabled", "false");
              });
          });
        }

        syncSelectAllText();
      })();
    </script>
  </body>
</html>
