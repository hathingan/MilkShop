/* Cart utilities — addToCart(productId, quantity)
 * Gọi /add-cart?…&format=json, hiển thị toast góc trái dưới và cập nhật badge.
 * Không dùng alert(). Xử lý các trạng thái capped / limit_reached / out_of_stock.
 * Yêu cầu: cart-toast.js đã được nạp trước.
 */
function addToCart(productId, quantity) {
  if (!productId) {
    if (typeof window.showCartToastError === "function") {
      window.showCartToastError("Sản phẩm không hợp lệ!");
    }
    return Promise.resolve(false);
  }

  var ctx = (typeof window !== "undefined" && window.APP_CTX != null)
    ? window.APP_CTX
    : "";

  var parsedQty = parseInt(quantity, 10);
  var safeQty = Number.isFinite(parsedQty) && parsedQty > 0 ? parsedQty : 1;

  var url = ctx
    + "/add-cart?id=" + encodeURIComponent(productId)
    + "&quantity=" + encodeURIComponent(safeQty)
    + "&ajax=true&format=json";

  return fetch(url, {
    method: "GET",
    headers: {
      "Accept": "application/json",
      "X-Requested-With": "XMLHttpRequest"
    },
    credentials: "same-origin"
  })
    .then(function (res) {
      return res.json().then(function (data) {
        return { ok: res.ok, data: data };
      }).catch(function () {
        return { ok: res.ok, data: null };
      });
    })
    .then(function (result) {
      var data = result.data || {};
      var product = data.product || {};
      var status = data.status || (data.success ? "ok" : "error");

      // Cập nhật badge dù thành công hay capped (totalQuantity luôn có)
      if (data.totalQuantity != null && typeof window.updateCartBadge === "function") {
        window.updateCartBadge(data.totalQuantity);
      }

      // Ngưỡng stock-limited dùng chung với MAX_PER_ITEM phía server (99)
      var stockLimited = Number.isFinite(data.stock) && data.stock < 99;

      // --- Không thể thêm: đã đạt giới hạn hoặc hết hàng ---
      if (data.success === false) {
        if (status === "limit_reached" || status === "out_of_stock") {
          var outOfStock = status === "out_of_stock";
          var title;
          if (outOfStock) {
            title = "Sản phẩm tạm hết hàng";
          } else if (stockLimited) {
            title = "Kho không đủ hàng";
          } else {
            title = "Đã đạt số lượng tối đa";
          }
          if (typeof window.showCartToastWarning === "function") {
            window.showCartToastWarning({
              name: product.name || "Sản phẩm",
              img: product.img,
              price: product.price,
              title: title,
              note: data.message || (outOfStock ? "Vui lòng chọn sản phẩm khác." : null),
              cartUrl: data.cartUrl,
              hideFooter: outOfStock
            });
          }
          return false;
        }
        // Lỗi chung
        if (typeof window.showCartToastError === "function") {
          window.showCartToastError(data.message || "Có lỗi xảy ra khi thêm vào giỏ hàng.");
        }
        return false;
      }

      // --- Thành công một phần: capped ---
      if (status === "capped") {
        if (typeof window.showCartToastWarning === "function") {
          window.showCartToastWarning({
            title: stockLimited ? "Kho không đủ — đã thêm tối đa" : "Đã thêm — nhưng bị giới hạn",
            name: product.name,
            img: product.img,
            price: product.price,
            quantity: data.addedQuantity,
            note: data.message,
            cartUrl: data.cartUrl
          });
        }
        return true;
      }

      // --- Thành công thông thường ---
      if (typeof window.showAddToCartToast === "function") {
        window.showAddToCartToast({
          name: product.name,
          img: product.img,
          price: product.price,
          quantity: data.addedQuantity || safeQty,
          totalQty: data.totalQuantity,
          cartUrl: data.cartUrl
        });
      }
      return true;
    })
    .catch(function (err) {
      if (typeof window.showCartToastError === "function") {
        window.showCartToastError("Không kết nối được máy chủ. Vui lòng thử lại!");
      }
      if (window.console && console.error) console.error("addToCart error:", err);
      return false;
    });
}

if (typeof window !== "undefined") {
  window.addToCart = addToCart;
}
