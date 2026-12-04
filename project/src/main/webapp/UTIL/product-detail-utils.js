// product-detail-utils.js

function getQtyMax() {
  var qtyInput = document.getElementById("quantity");
  if (!qtyInput) return 99;
  var m = parseInt(
    qtyInput.getAttribute("data-max") || qtyInput.getAttribute("max"),
    10,
  );
  if (Number.isFinite(m) && m > 0) return m;
  return 99;
}

function getQtyStock() {
  var box = document.querySelector(".qty-input-box[data-stock]");
  if (!box) return Infinity;
  var s = parseInt(box.getAttribute("data-stock"), 10);
  return Number.isFinite(s) && s >= 0 ? s : Infinity;
}

function decreaseQty() {
  var qtyInput = document.getElementById("quantity");
  if (!qtyInput) return;
  var current = parseInt(qtyInput.value, 10);
  if (!Number.isFinite(current)) current = 1;
  if (current > 1) {
    qtyInput.value = current - 1;
  }
}

function increaseQty() {
  var qtyInput = document.getElementById("quantity");
  if (!qtyInput) return;
  var current = parseInt(qtyInput.value, 10);
  if (!Number.isFinite(current)) current = 0;
  var max = getQtyMax();
  if (current < max) {
    qtyInput.value = current + 1;
  } else if (typeof window.showCartToastWarning === "function") {
    var stock = getQtyStock();
    var note =
      Number.isFinite(stock) && stock < 99
        ? "Kho chỉ còn " + stock + " sản phẩm."
        : "Mỗi đơn chỉ mua tối đa " + max + " sản phẩm cùng loại.";
    window.showCartToastWarning({
      title: "Đã đạt số lượng tối đa",
      name: "Không thể chọn thêm.",
      note: note,
      hideFooter: true,
    });
  }
}

function changeImage(thumbImg) {
  var src = typeof thumbImg === "string" ? thumbImg : thumbImg.src;
  document.getElementById("mainImg").src = src;

  var zoomBox = document.querySelector(".main-image");
  if (zoomBox) {
    zoomBox.classList.remove("is-zooming");
    zoomBox.style.setProperty("--zoom-x", "50%");
    zoomBox.style.setProperty("--zoom-y", "50%");
  }

  // reset visuals for thumbs
  var thumbs = document.querySelectorAll(".thumb");
  thumbs.forEach((t) => t.classList.remove("active"));
  // Match the clicked element
  if (thumbImg && thumbImg.closest) {
    thumbImg.closest(".thumb").classList.add("active");
  }
}

document.addEventListener("DOMContentLoaded", function () {
  const wishlistBtn = document.getElementById("wishlistBtn");
  if (wishlistBtn) {
    const setWishlistState = function (isActive) {
      wishlistBtn.classList.toggle("active", isActive);
      wishlistBtn.setAttribute("aria-pressed", isActive ? "true" : "false");
      wishlistBtn.setAttribute("title", isActive ? "Đã yêu thích" : "Yêu thích");
    };

    wishlistBtn.addEventListener("click", function () {
      const productId = wishlistBtn.getAttribute("data-id");
      if (!productId || wishlistBtn.disabled) return;

      const willRemove = wishlistBtn.classList.contains("active");
      const ctx =
        typeof window !== "undefined" && window.APP_CTX != null
          ? window.APP_CTX
          : "";
      const body = new URLSearchParams();
      body.set("action", willRemove ? "remove" : "add");
      body.set("productId", productId);
      body.set("ajax", "true");
      body.set("format", "json");

      wishlistBtn.disabled = true;

      fetch(ctx + "/ca-nhan/san-pham-yeu-thich", {
        method: "POST",
        headers: {
          Accept: "application/json",
          "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
          "X-Requested-With": "XMLHttpRequest",
        },
        credentials: "same-origin",
        body: body.toString(),
      })
        .then(function (res) {
          return res
            .json()
            .then(function (data) {
              return { ok: res.ok, status: res.status, data: data };
            })
            .catch(function () {
              return { ok: res.ok, status: res.status, data: null };
            });
        })
        .then(function (result) {
          const data = result.data || {};
          const product = data.product || {};

          if (result.status === 401 || data.status === "unauthorized") {
            setWishlistState(false);
            if (typeof window.showCartToastError === "function") {
              window.showCartToastError(
                data.message || "Vui lòng đăng nhập để thêm sản phẩm yêu thích.",
              );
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
              window.showCartToastError(
                data.message || "Không thể thêm sản phẩm vào danh sách yêu thích.",
              );
            }
            return;
          }

          const isWishlisted = data.wishlisted === true;
          setWishlistState(isWishlisted);
          if (typeof window.showAddToCartToast === "function") {
            window.showAddToCartToast({
              title:
                data.status === "exists"
                  ? "Sản phẩm đã có trong yêu thích"
                  : isWishlisted
                    ? "Đã thêm vào yêu thích"
                    : "Đã xoá khỏi yêu thích",
              name: product.name || "Sản phẩm",
              img: product.img,
              price: product.price,
              hideFooter: true,
            });
          }
        })
        .catch(function (err) {
          if (typeof window.showCartToastError === "function") {
            window.showCartToastError(
              "Không kết nối được máy chủ. Vui lòng thử lại!",
            );
          }
          if (window.console && console.error) {
            console.error("wishlist error:", err);
          }
        })
        .finally(function () {
          wishlistBtn.disabled = false;
        });
    });
  }

  // Hover zoom for the main product image
  const zoomBox = document.querySelector(".main-image");
  const zoomImg = document.getElementById("mainImg");
  if (zoomBox && zoomImg) {
    let rafId = 0;

    const setOrigin = (xPercent, yPercent) => {
      zoomBox.style.setProperty("--zoom-x", xPercent + "%");
      zoomBox.style.setProperty("--zoom-y", yPercent + "%");
    };

    const onMove = (e) => {
      const rect = zoomBox.getBoundingClientRect();
      const x = ((e.clientX - rect.left) / rect.width) * 100;
      const y = ((e.clientY - rect.top) / rect.height) * 100;
      const safeX = Math.max(0, Math.min(100, x));
      const safeY = Math.max(0, Math.min(100, y));

      if (!rafId) {
        rafId = window.requestAnimationFrame(() => {
          setOrigin(safeX, safeY);
          zoomBox.classList.add("is-zooming");
          rafId = 0;
        });
      }
    };

    const onLeave = () => {
      if (rafId) {
        window.cancelAnimationFrame(rafId);
        rafId = 0;
      }
      zoomBox.classList.remove("is-zooming");
      setOrigin(50, 50);
    };

    zoomBox.addEventListener("mousemove", onMove);
    zoomBox.addEventListener("mouseleave", onLeave);
  }

  // Add to Cart Button Logic
  const addToCartBtn = document.getElementById("addToCartBtn");

  if (addToCartBtn) {
    addToCartBtn.addEventListener("click", function () {
      // Get ID from data attribute or fallback
      const productId = this.getAttribute("data-id");
      const quantity = document.getElementById("quantity").value;
      if (typeof addToCart === "function") {
        addToCart(productId, quantity);
      } else {
        console.error(
          "addToCart function not found. Make sure cart-utils.js is included.",
        );
      }
    });
  }

  // Buy Now Button Logic
  const buyNowBtn = document.querySelector(".btn-buy-now-red");
  if (buyNowBtn) {
    buyNowBtn.addEventListener("click", function () {
      const productId = addToCartBtn ? addToCartBtn.getAttribute("data-id") : null;
      const quantity = document.getElementById("quantity").value || 1;
      if (!productId) return;

      const ctx = typeof window.APP_CTX !== "undefined" ? window.APP_CTX : "";
      const url = ctx + "/add-cart?id=" + productId + "&quantity=" + quantity + "&buyNow=true&ajax=true&format=json";

      fetch(url, {
        method: "GET",
        headers: { "Accept": "application/json", "X-Requested-With": "XMLHttpRequest" },
        credentials: "same-origin"
      })
      .then(function(res) { return res.json(); })
      .then(function(data) {
        if (data.success || data.status === "ok" || data.status === "capped") {
          window.location.href = ctx + "/thanh-toan";
        } else if (data.status === "out_of_stock") {
          if (typeof window.showCartToastError === "function") {
            window.showCartToastError(data.message || "Sản phẩm tạm hết hàng.");
          } else {
            alert(data.message || "Sản phẩm tạm hết hàng.");
          }
        } else {
          if (typeof window.showCartToastError === "function") {
            window.showCartToastError(data.message || "Không thể thêm vào giỏ hàng.");
          } else {
            alert(data.message || "Không thể thêm vào giỏ hàng.");
          }
        }
      })
      .catch(function() {
        // Fallback: redirect trực tiếp
        window.location.href = ctx + "/add-cart?id=" + productId + "&quantity=" + quantity + "&buyNow=true";
      });
    });
  }

  // Review Form Logic
  const reviewBtn = document.getElementById("openReviewBtn");
  const reviewForm = document.getElementById("review-form");
  const cancelBtn = document.getElementById("cancelReviewBtn");
  const stars = document.querySelectorAll("#star-rating .fa-star");
  const ratingHint = document.getElementById("ratingHint");
  let selectedRating = 0;

  const ratingLabels = {
    1: "Rất tệ",
    2: "Không hài lòng",
    3: "Bình thường",
    4: "Hài lòng",
    5: "Tuyệt vời",
  };

  // Toggle Review Form (open)
  if (reviewBtn && reviewForm) {
    reviewBtn.addEventListener("click", function () {
      reviewForm.style.display = "block";
      reviewBtn.style.display = "none";
      reviewForm.scrollIntoView({ behavior: "smooth", block: "center" });
    });
  }

  // Cancel review
  if (cancelBtn && reviewForm && reviewBtn) {
    cancelBtn.addEventListener("click", function () {
      reviewForm.style.display = "none";
      reviewBtn.style.display = "";
      // Reset form
      const ratingInput = document.getElementById("ratingValue");
      const reviewText = document.getElementById("reviewText");
      if (ratingInput) ratingInput.value = "0";
      if (reviewText) reviewText.value = "";
      selectedRating = 0;
      stars.forEach((s) => {
        s.classList.remove("active", "fa-solid");
        s.classList.add("fa-regular");
        s.style.color = "";
      });
      if (ratingHint) ratingHint.textContent = "Hãy chọn số sao";
    });
  }

  // Star Selection
  if (stars.length > 0) {
    stars.forEach((star) => {
      star.addEventListener("click", function () {
        selectedRating = parseInt(this.dataset.value);
        const ratingInput = document.getElementById("ratingValue");
        if (ratingInput) ratingInput.value = selectedRating;

        stars.forEach((s) => {
          const v = parseInt(s.dataset.value);
          if (v <= selectedRating) {
            s.classList.remove("fa-regular");
            s.classList.add("fa-solid", "active");
          } else {
            s.classList.remove("fa-solid", "active");
            s.classList.add("fa-regular");
          }
        });
        if (ratingHint) {
          ratingHint.textContent = ratingLabels[selectedRating] || "Hãy chọn số sao";
        }
      });
    });
  }

  // Submit Review Form
  const submitReviewForm = document.getElementById("submitReviewForm");
  if (submitReviewForm) {
    submitReviewForm.addEventListener("submit", function (e) {
      const ratingInput = document.getElementById("ratingValue");
      const reviewTextInput = document.getElementById("reviewText");

      const selectedRating = ratingInput ? parseInt(ratingInput.value) : 0;
      const reviewText = reviewTextInput ? reviewTextInput.value.trim() : "";

      if (selectedRating === 0 || reviewText === "") {
        alert("Vui lòng chọn số sao và nhập nội dung đánh giá.");
        e.preventDefault();
      }
    });
  }

  // Star Coloring for existing reviews
  const starContainers = document.querySelectorAll(".stars[data-rating]");
  starContainers.forEach((container) => {
    const rating = parseInt(container.getAttribute("data-rating"));
    if (!isNaN(rating)) {
      const stars = container.querySelectorAll("i.fa-star");
      stars.forEach((star, index) => {
        if (index < rating) {
          star.style.color = "#ed1164";
        } else {
          star.style.color = "#e0e0e0";
        }
      });
    }
  });
});
