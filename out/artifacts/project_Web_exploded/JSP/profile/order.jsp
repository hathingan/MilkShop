<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Lịch sử đơn hàng</title>

    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
    <link
      href="https://fonts.googleapis.com/css2?family=Baloo+2:wght@600;700&family=Be+Vietnam+Pro:wght@400;500;600;700&display=swap"
      rel="stylesheet"
    />
    <jsp:include page="../header-footer/head-assets.jsp" />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/profile/order.css"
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
          <jsp:param name="active" value="order" />
        </jsp:include>

        <section class="order-content-card">
          <header class="order-card-header">
            <h2 class="order-card-title">Lịch sử đơn hàng</h2>
          </header>

          <div class="order-tabs" role="tablist" aria-label="Order status tabs">
            <button class="tab-item active" type="button" data-status="">Tất cả</button>
            <button class="tab-item" type="button" data-status="pending">Chờ xử lý</button>
            <button class="tab-item" type="button" data-status="confirmed">Đã xác nhận</button>
            <button class="tab-item" type="button" data-status="shipping">Đang giao</button>
            <button class="tab-item" type="button" data-status="delivered">Đã giao</button>
            <button class="tab-item" type="button" data-status="cancelled">Đã hủy</button>
          </div>

          <div id="profileOrderError" class="profile-order-error is-hidden"></div>

          <jsp:include page="../components/_loading.jsp">
            <jsp:param name="id" value="profileOrderLoading"/>
          </jsp:include>

          <div id="profileOrderTableWrap" class="order-table-wrap is-hidden">
            <table>
              <colgroup>
                <col class="col-order-code" />
                <col class="col-order-status" />
                <col class="col-payment" />
                <col class="col-total" />
                <col class="col-created" />
                <col class="col-actions" />
              </colgroup>
              <thead>
                <tr>
                  <th>Mã đơn</th>
                  <th>Trạng thái đơn</th>
                  <th>Thanh toán</th>
                  <th>Tổng tiền</th>
                  <th>Ngày tạo</th>
                  <th>Hành động</th>
                </tr>
              </thead>
              <tbody id="profileOrderTbody"></tbody>
            </table>
          </div>

          <div id="profileOrderEmpty" class="empty-state is-hidden">
            <div class="empty-illustration" aria-hidden="true">
              <div class="screen"></div>
              <div class="mascot"></div>
              <div class="magnifier"></div>
            </div>
            <h3>Danh sách trống</h3>
            <p>
              Hiện tại bạn chưa có đơn hàng nào. Hãy bắt đầu hành trình mua sắm
              cùng chúng tôi
            </p>
          </div>
        </section>
      </div>
    </div>
    <jsp:include page="../header-footer/footer.jsp" />

    <script>
      (function () {
        var userId = "${sessionScope.auth.id}";
        var contextPath = "${pageContext.request.contextPath}";
        var errorBox = document.getElementById("profileOrderError");
        var emptyBox = document.getElementById("profileOrderEmpty");
        var tableWrap = document.getElementById("profileOrderTableWrap");
        var tbody = document.getElementById("profileOrderTbody");
        var loadingBox = document.getElementById("profileOrderLoading");
        var tabs = document.querySelectorAll(".order-tabs .tab-item");

        function hideLoading() {
          if (loadingBox) loadingBox.classList.add("is-hidden");
        }

        var allOrders = [];
        var currentStatus = "";

        function money(v) {
          var n = Number(v || 0);
          return n.toLocaleString("vi-VN") + "₫";
        }

        function escapeHtml(v) {
          return String(v == null ? "" : v)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
        }

        function stringifyPaymentDueAt(o) {
          var v = o.paymentDueAt;
          if (v == null || v === "") return null;
          if (typeof v === "string") return v;
          if (typeof v === "number" && isFinite(v)) {
            var d = new Date(v);
            if (isNaN(d.getTime())) return null;
            function pad(n) { return n < 10 ? "0" + n : String(n); }
            return (
              d.getFullYear() +
              "-" +
              pad(d.getMonth() + 1) +
              "-" +
              pad(d.getDate()) +
              " " +
              pad(d.getHours()) +
              ":" +
              pad(d.getMinutes()) +
              ":" +
              pad(d.getSeconds())
            );
          }
          if (typeof v === "object" && v !== null && typeof v.value === "number") {
            return stringifyPaymentDueAt({ paymentDueAt: v.value });
          }
          return null;
        }

        function paymentWindowOpen(o) {
          var st = (o.status || "").toLowerCase();
          if (st !== "confirmed") return false;
          var pm = (o.paymentMethod || "").toLowerCase();
          if (pm !== "bank" && pm !== "vnpay") return false;
          var ps = (o.paymentStatus || "").toLowerCase();
          if (ps === "completed") return false;
          var d = stringifyPaymentDueAt(o);
          if (!d) return true;
          var t = Date.parse(String(d).replace(" ", "T"));
          if (isNaN(t)) return true;
          return Date.now() <= t;
        }

        function statusClass(s) {
          var x = (s || "").toLowerCase();
          if (x === "pending") return "pending";
          if (x === "awaiting_payment") return "awaiting_payment";
          if (x === "confirmed") return "confirmed";
          if (x === "shipping") return "shipping";
          if (x === "delivered") return "delivered";
          if (x === "cancelled") return "cancelled";
          return "pending";
        }

        function statusLabel(s) {
          var x = (s || "").toLowerCase();
          if (x === "pending") return "Chờ xử lý";
          if (x === "awaiting_payment") return "Chờ thanh toán (cũ)";
          if (x === "confirmed") return "Đã xác nhận";
          if (x === "shipping") return "Đang giao";
          if (x === "delivered") return "Đã giao";
          if (x === "cancelled") return "Đã hủy";
          return s || "";
        }

        function paymentMethodLabel(m) {
          var x = (m || "").toLowerCase();
          if (x === "cod") return "COD";
          if (x === "bank") return "Chuyển khoản";
          if (x === "vnpay") return "VNPay";
          return m || "-";
        }

        function paymentMethodClass(m) {
          var x = (m || "").toLowerCase();
          if (x === "cod") return "pm-cod";
          if (x === "bank") return "pm-bank";
          if (x === "vnpay") return "pm-vnpay";
          return "pm-default";
        }

        function paymentStatusLabel(ps, pm) {
          var pml = (pm || "").toLowerCase();
          if (pml !== "bank" && pml !== "vnpay") return "—";
          var x = (ps || "").toLowerCase();
          if (!x || x === "pending") return "Chưa thanh toán";
          if (x === "completed") return "Đã thanh toán";
          if (x === "failed") return "Thất bại";
          if (x === "expired") return "Hết hạn";
          if (x === "refunded") return "Đã hoàn tiền";
          return ps || "—";
        }

        function paymentStatusClass(ps, pm) {
          var pml = (pm || "").toLowerCase();
          if (pml !== "bank" && pml !== "vnpay") return "pay-st-na";
          var x = (ps || "").toLowerCase();
          if (!x || x === "pending") return "pay-st-pending";
          if (x === "completed") return "pay-st-completed";
          if (x === "failed") return "pay-st-failed";
          if (x === "expired") return "pay-st-expired";
          if (x === "refunded") return "pay-st-refunded";
          return "pay-st-pending";
        }

        function paymentCellHtml(o) {
          var pm = (o.paymentMethod || "").toLowerCase();
          var ps = (o.paymentStatus || "").toLowerCase();
          var method = paymentMethodLabel(o.paymentMethod);
          var status = paymentStatusLabel(o.paymentStatus, o.paymentMethod);
          var statusCls = paymentStatusClass(o.paymentStatus, o.paymentMethod);

          if (pm !== "bank" && pm !== "vnpay") {
            return '<span class="pm-badge ' + paymentMethodClass(o.paymentMethod) + '">' + escapeHtml(method) + "</span>";
          }

          var html =
            '<div class="payment-cell">' +
            '<div class="payment-cell__top">' +
            '<span class="pm-badge ' + paymentMethodClass(o.paymentMethod) + '">' + escapeHtml(method) + "</span>" +
            '<span class="pay-st ' + statusCls + '">' + escapeHtml(status) + "</span>" +
            "</div>";

          if (ps !== "completed" && ps !== "expired" && ps !== "refunded") {
            var st = (o.status || "").toLowerCase();
            if (st === "pending") {
              html += '<div class="payment-cell__due due-hint">Hạn: chờ shop xác nhận</div>';
            } else if (st === "confirmed") {
              var due = stringifyPaymentDueAt(o);
              if (due) html += '<div class="payment-cell__due">Hạn: ' + escapeHtml(due) + "</div>";
            }
          }
          html += "</div>";
          return html;
        }

        function render(rows) {
          errorBox.classList.add("is-hidden");
          if (!rows || !rows.length) {
            tableWrap.classList.add("is-hidden");
            emptyBox.classList.remove("is-hidden");
            return;
          }
          emptyBox.classList.add("is-hidden");
          tableWrap.classList.remove("is-hidden");
          tbody.innerHTML = rows
            .map(function (o) {
              var st = (o.status || "pending").toLowerCase();
              var pm = (o.paymentMethod || "").toLowerCase();
              var ps = (o.paymentStatus || "").toLowerCase();
              var canCancel = st === "pending" || (st === "confirmed" && (pm === "bank" || pm === "vnpay") && ps !== "completed");
              var canPay = paymentWindowOpen(o);
              var payUrl = pm === "vnpay"
                ? contextPath + "/thanh-toan/vi-dien-tu?orderId=" + encodeURIComponent(o.id)
                : contextPath + "/thanh-toan/chuyen-khoan?orderId=" + encodeURIComponent(o.id);
              var actions =
                "<a class=\"btn-detail\" href=\"" + contextPath + "/chi-tiet-don-hang?orderId=" + encodeURIComponent(o.id) + "\">Chi tiết</a>" +
                (canCancel
                  ? "<button type=\"button\" class=\"btn-cancel-order\" data-order-id=\"" + escapeHtml(o.id) + "\">Hủy</button>"
                  : "") +
                (canPay
                  ? "<a class=\"btn-pay-now\" href=\"" + payUrl + "\"><i class=\"fa-solid fa-credit-card\"></i> Thanh toán</a>"
                  : "");
              return (
                "<tr>" +
                "<td>" + escapeHtml(o.orderCode || ("#" + o.id)) + "</td>" +
                "<td><span class=\"badge " + statusClass(st) + "\">" + escapeHtml(statusLabel(st)) + "</span></td>" +
                "<td>" + paymentCellHtml(o) + "</td>" +
                "<td>" + money(o.finalAmount) + "</td>" +
                "<td>" + escapeHtml(o.createdAt || "") + "</td>" +
                "<td><div class=\"order-actions\">" + actions + "</div></td>" +
                "</tr>"
              );
            })
            .join("");
        }

        function doCancelOrder(orderId, btn) {
          btn.disabled = true;
          var oldText = btn.textContent;
          btn.textContent = "Đang hủy...";
          fetch(contextPath + "/api/orders/" + encodeURIComponent(orderId), {
            method: "DELETE",
          })
            .then(function (r) {
              return r.json().then(function (data) {
                return { ok: r.ok, data: data };
              });
            })
            .then(function (res) {
              if (!res.ok || !res.data.success) {
                throw new Error(res.data.message || "Không thể hủy đơn");
              }
              for (var i = 0; i < allOrders.length; i++) {
                if (String(allOrders[i].id) === String(orderId)) {
                  allOrders[i].status = "cancelled";
                  break;
                }
              }
              applyFilter();
              if (window.showCartToast) {
                window.showCartToast("Đã hủy đơn hàng", "success");
              }
            })
            .catch(function (err) {
              btn.disabled = false;
              btn.textContent = oldText;
              if (window.showCartToast) {
                window.showCartToast(err.message || "Hủy đơn thất bại", "error");
              } else {
                alert(err.message || "Hủy đơn thất bại");
              }
            });
        }

        function cancelOrder(orderId, btn) {
          var confirmFn = window.appConfirm
            ? window.appConfirm({
                title: "Hủy đơn hàng?",
                message: "Đơn hàng sau khi hủy sẽ không thể khôi phục. Bạn có chắc muốn hủy không?",
                confirmText: "Hủy đơn",
                cancelText: "Không",
                variant: "danger"
              })
            : Promise.resolve(confirm("Bạn có chắc muốn hủy đơn hàng này không?"));
          confirmFn.then(function (ok) {
            if (ok) doCancelOrder(orderId, btn);
          });
        }

        tbody.addEventListener("click", function (e) {
          var btn = e.target.closest(".btn-cancel-order");
          if (!btn) return;
          e.preventDefault();
          var orderId = btn.getAttribute("data-order-id");
          if (orderId) cancelOrder(orderId, btn);
        });

        function applyFilter() {
          if (!currentStatus) {
            render(allOrders);
            return;
          }
          var filtered = allOrders.filter(function (o) {
            return (o.status || "").toLowerCase() === currentStatus;
          });
          render(filtered);
        }

        tabs.forEach(function (tab) {
          tab.addEventListener("click", function () {
            tabs.forEach(function (t) { t.classList.remove("active"); });
            tab.classList.add("active");
            currentStatus = tab.getAttribute("data-status") || "";
            applyFilter();
          });
        });

        if (!userId) {
          hideLoading();
          errorBox.classList.remove("is-hidden");
          errorBox.textContent = "Bạn chưa đăng nhập.";
          return;
        }

        var placedParams = new URLSearchParams(window.location.search);
        if (placedParams.get("placed") === "1" && window.showCartToast) {
          window.showCartToast(
            "Đặt hàng thành công. Với chuyển khoản / ví: thanh toán sau khi shop đã xác nhận đơn.",
            "success"
          );
        }

        fetch(contextPath + "/api/orders?user_id=" + encodeURIComponent(userId), {
          method: "GET",
        })
          .then(function (r) { return r.json(); })
          .then(function (data) {
            if (!data.success) {
              throw new Error(data.message || "Không thể tải dữ liệu");
            }
            allOrders = data.data || [];
            hideLoading();
            applyFilter();
          })
          .catch(function (err) {
            hideLoading();
            tableWrap.classList.add("is-hidden");
            emptyBox.classList.add("is-hidden");
            errorBox.classList.remove("is-hidden");
            errorBox.textContent = "Lỗi tải đơn hàng: " + err.message;
          });
      })();
    </script>
  </body>
</html>
