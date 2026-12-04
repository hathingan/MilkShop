(function () {
    var contextPath = window.adminOrdersContextPath || "";
    var orders = [];
    var currentPage = 0;
    var maxPage = 0;
    var PAGE_SIZE = 10;
    var productsCache = [];
    var currentStatus = "";
    var keywordDebounceTimer = null;

    var tbody = document.getElementById("ordersTbody");
    var keywordInput = document.getElementById("keywordInput");
    var errorBox = document.getElementById("errorBox");
    var successBox = document.getElementById("successBox");

    var statTotal = document.getElementById("statTotal");
    var statPending = document.getElementById("statPending");
    var statShipping = document.getElementById("statShipping");
    var statDelivered = document.getElementById("statDelivered");
    var dateFrom = document.getElementById("dateFrom");
    var dateTo = document.getElementById("dateTo");
    var btnSearchOrders = document.getElementById("btnSearchOrders");
    var btnPrevPage = document.getElementById("btnPrevPage");
    var btnNextPage = document.getElementById("btnNextPage");
    var pageInfo = document.getElementById("pageInfo");
    var pageInput = document.getElementById("pageInput");
    var btnGoPage = document.getElementById("btnGoPage");
    var pageSizeSelect = document.getElementById("pageSizeSelect");

    var editModal = document.getElementById("editModal");
    var editForm = document.getElementById("editForm");
    var orderId = document.getElementById("orderId");
    var orderCode = document.getElementById("orderCode");
    var status = document.getElementById("status");
    var currentStatusLabel = document.getElementById("currentStatusLabel");
    var notes = document.getElementById("notes");
    var totalAmount = document.getElementById("totalAmount");
    var shippingFee = document.getElementById("shippingFee");
    var discountAmount = document.getElementById("discountAmount");
    var finalAmount = document.getElementById("finalAmount");
    var customerPhone = document.getElementById("customerPhone");
    var customerAddress = document.getElementById("customerAddress");
    var orderItemsEditor = document.getElementById("orderItemsEditor");
    var btnAddOrderItem = document.getElementById("btnAddOrderItem");
    var displayReceiveTypeRow = document.getElementById("displayReceiveTypeRow");
    var displayReceiveType = document.getElementById("displayReceiveType");
    var displayDeliveryMethod = document.getElementById("displayDeliveryMethod");
    var displayPaymentMethod = document.getElementById("displayPaymentMethod");
    var paymentStatusBadgeEl = document.getElementById("paymentStatusBadge");
    var paymentTxnId = document.getElementById("paymentTxnId");
    var paymentPaidAt = document.getElementById("paymentPaidAt");
    var shipmentSection = document.querySelector(".modal-section--shipment");
    var carrierCode = document.getElementById("carrierCode");
    var btnCreateTracking = document.getElementById("btnCreateTracking");
    var btnSyncGhn = document.getElementById("btnSyncGhn");
    var shipmentError = document.getElementById("shipmentError");
    var shipmentTrackingPanel = document.getElementById("shipmentTrackingPanel");
    var shipmentCurrentStatus = document.getElementById("shipmentCurrentStatus");
    var shipmentTrackingCode = document.getElementById("shipmentTrackingCode");
    var shipmentTimelineList = document.getElementById("shipmentTimelineList");
    var shipmentEventStatus = document.getElementById("shipmentEventStatus");
    var shipmentEventMessage = document.getElementById("shipmentEventMessage");
    var shipmentEventLocation = document.getElementById("shipmentEventLocation");
    var shipmentEventTime = document.getElementById("shipmentEventTime");
    var shipmentEventForm = document.querySelector(".shipment-event-form");
    var shipmentEventDate = document.getElementById("shipmentEventDate");
    var shipmentEventHour = document.getElementById("shipmentEventHour");
    var shipmentEventMinute = document.getElementById("shipmentEventMinute");
    var btnAddShipmentEvent = document.getElementById("btnAddShipmentEvent");
    var currentShipmentTimeline = null;
    var currentEditOrder = null;
    var currentEditPayment = null;
    var shipmentEventDirty = false;
    var lastAutoShipmentEventMessage = "";
    var shipmentLoading = false;
    function toMoney(v) {
        var n = Number(v || 0);
        return n.toLocaleString("vi-VN") + "đ";
    }

    function parseMoneyInput(v) {
        if (typeof v === "number") return Number.isFinite(v) ? v : 0;
        var raw = String(v == null ? "" : v).trim();
        if (!raw) return 0;
        raw = raw.replace(/[^\d,.-]/g, "");
        var comma = raw.lastIndexOf(",");
        var dot = raw.lastIndexOf(".");
        if (comma > -1 && dot > -1) {
            raw = comma > dot ? raw.replace(/\./g, "").replace(",", ".") : raw.replace(/,/g, "");
        } else if (comma > -1) {
            raw = raw.replace(/\./g, "").replace(",", ".");
        } else {
            var dotParts = raw.split(".");
            raw = dotParts.length > 2 ? dotParts.join("") : raw.replace(/,/g, "");
        }
        var n = Number(raw);
        return Number.isFinite(n) ? Math.max(0, n) : 0;
    }

    function setMoneyField(el, value) {
        if (!el) return;
        var n = parseMoneyInput(value);
        el.dataset.rawValue = String(n);
        el.value = toMoney(n);
    }

    function getMoneyFieldValue(el) {
        if (!el) return 0;
        return parseMoneyInput(el.dataset.rawValue != null ? el.dataset.rawValue : el.value);
    }

    function prepareEditableMoneyField(el) {
        if (!el) return;
        el.value = String(getMoneyFieldValue(el));
        el.select();
    }

    function escapeHtml(s) {
        return String(s == null ? "" : s)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
    }

    function statusBadge(st) {
        var val = (st || "").toLowerCase();
        if (!val) val = "pending";
        return '<span class="badge ' + escapeHtml(val) + '">' + escapeHtml(statusLabel(val)) + "</span>";
    }

    function statusLabel(st) {
        var val = (st || "").toLowerCase();
        if (val === "pending") return "Chờ xử lý";
        if (val === "awaiting_payment") return "Chờ thanh toán (cũ)";
        if (val === "confirmed") return "Đã xác nhận";
        if (val === "shipping") return "Đang giao";
        if (val === "delivered") return "Đã giao";
        if (val === "cancelled") return "Đã hủy";
        return st || "";
    }

    function statusAllowsShipment(st) {
        var val = (st || "").toLowerCase();
        return val === "confirmed" || val === "shipping" || val === "delivered";
    }

    function orderStatusFromShipmentEvent(eventStatus) {
        if (eventStatus === "DELIVERED" || eventStatus === "PICKED_UP_BY_CUSTOMER") {
            return "delivered";
        }
        if (eventStatus === "DELIVERING" || eventStatus === "READY_FOR_PICKUP") {
            return "shipping";
        }
        return "";
    }

    function applyOrderStatusLocally(orderIdVal, nextStatus) {
        if (!nextStatus) return;
        if (currentEditOrder && Number(currentEditOrder.id) === Number(orderIdVal)) {
            currentEditOrder.status = nextStatus;
        }
        if (orderId && Number(orderId.value) === Number(orderIdVal) && status) {
            status.value = nextStatus;
            syncStatusFlow();
        }
        for (var i = 0; i < orders.length; i++) {
            if (Number(orders[i].id) === Number(orderIdVal)) {
                orders[i].status = nextStatus;
                break;
            }
        }
        renderTable();
    }

    function updateShipmentSectionVisibility() {
        if (!shipmentSection) return;
        var show = (statusAllowsShipment(status ? status.value : "") || hasCurrentShipment())
            && currentOrderCanUseShipmentActions();
        shipmentSection.classList.toggle("hidden", !show);
    }

    function syncStatusFlow() {
        if (!status) return;
        var val = (status.value || "pending").toLowerCase();
        if (currentStatusLabel) {
            currentStatusLabel.className = "order-status-flow__badge " + val;
            currentStatusLabel.textContent = statusLabel(val);
        }
        updateShipmentSectionVisibility();
    }

    function syncTabStyles() {
        var tabs = document.querySelectorAll(".order-tab");
        for (var i = 0; i < tabs.length; i++) {
            var t = tabs[i];
            var st = t.getAttribute("data-status") || "";
            var active = st === currentStatus;
            t.classList.toggle("active", active);
            t.setAttribute("aria-selected", active ? "true" : "false");
        }
    }

    function buildOrdersQueryString(pageIndex) {
        var params = new URLSearchParams();
        params.set("page", String(pageIndex));
        params.set("size", String(PAGE_SIZE));
        var kw = keywordInput ? (keywordInput.value || "").trim() : "";
        if (kw) params.set("q", kw);
        if (currentStatus) params.set("status", currentStatus);
        if (dateFrom && dateFrom.value) params.set("dateFrom", dateFrom.value);
        if (dateTo && dateTo.value) params.set("dateTo", dateTo.value);
        return params.toString();
    }

    function scheduleReloadFirstPage() {
        if (keywordDebounceTimer) clearTimeout(keywordDebounceTimer);
        keywordDebounceTimer = setTimeout(function () {
            keywordDebounceTimer = null;
            loadOrders(0);
        }, 400);
    }

    // Dữ liệu notes cũ có thể bị trộn "SĐT/Địa chỉ/Ghi chú".
    // Hàm này chỉ lấy phần nội dung ghi chú để hiển thị trong textarea.
    function extractPureNote(raw) {
        if (!raw) return "";
        var lines = String(raw).split(/\r?\n/);
        var picked = [];
        for (var i = 0; i < lines.length; i++) {
            var line = lines[i].trim();
            if (!line) continue;
            var lower = line.toLowerCase();
            if (lower.indexOf("sđt:") === 0 || lower.indexOf("sdt:") === 0 || lower.indexOf("địa chỉ:") === 0 || lower.indexOf("dia chi:") === 0) {
                continue;
            }
            if (lower.indexOf("ghi chú:") === 0 || lower.indexOf("ghi chu:") === 0) {
                line = line.substring(line.indexOf(":") + 1).trim();
                if (!line) continue;
            }
            picked.push(line);
        }
        if (!picked.length) return "";
        return picked.join("\n");
    }

    function setMessage(type, msg) {
        if (type === "error") {
            errorBox.textContent = msg;
            errorBox.classList.remove("hidden");
            successBox.classList.add("hidden");
            return;
        }
        successBox.textContent = msg;
        successBox.classList.remove("hidden");
        errorBox.classList.add("hidden");
    }

    function clearMessage() {
        errorBox.classList.add("hidden");
        successBox.classList.add("hidden");
    }

    function apiErrorMessage(res, fallback) {
        if (!res) return fallback;
        return res.detail || res.message || fallback;
    }


    function updateStats(list) {
        if (!statTotal || !statPending || !statShipping || !statDelivered) return;
        var pending = 0;
        var shipping = 0;
        var delivered = 0;
        for (var i = 0; i < list.length; i++) {
            var st = (list[i].status || "").toLowerCase();
            if (st === "pending") pending++;
            if (st === "shipping") shipping++;
            if (st === "delivered") delivered++;
        }
        statTotal.textContent = String(list.length);
        statPending.textContent = String(pending);
        statShipping.textContent = String(shipping);
        statDelivered.textContent = String(delivered);
    }

    function paymentStatusLabel(ps, pm) {
        var pml = (pm || "").toLowerCase();
        if (pml !== "bank" && pml !== "vnpay") return "—";
        var val = (ps || "").toLowerCase();
        if (!val || val === "pending") return "Chưa thanh toán";
        if (val === "completed") return "Đã thanh toán";
        if (val === "failed") return "Thất bại";
        if (val === "expired") return "Hết hạn";
        if (val === "refunded") return "Đã hoàn tiền";
        return ps || "—";
    }

    function isOnlinePaymentMethod(pm) {
        var val = (pm || "").toLowerCase();
        return val === "bank" || val === "vnpay";
    }

    function isPaymentCompleted(ps) {
        return (ps || "").toLowerCase() === "completed";
    }

    function canProceedAfterPayment(pm, ps) {
        return !isOnlinePaymentMethod(pm) || isPaymentCompleted(ps);
    }

    function currentOrderCanUseShipmentActions() {
        if (!currentEditOrder) return true;
        var paymentStatus = currentEditPayment && currentEditPayment.paymentStatus != null
            ? currentEditPayment.paymentStatus
            : currentEditOrder.paymentStatus;
        return canProceedAfterPayment(currentEditOrder.paymentMethod, paymentStatus);
    }

    function showPaymentRequiredForShipment() {
        showShipmentError("Đơn thanh toán online chỉ được tạo/cập nhật vận chuyển sau khi thanh toán hoàn tất.");
    }

    function alertPaymentRequiredForShipment() {
        var msg = "Đơn thanh toán online cần hoàn tất thanh toán trước khi tạo thông tin vận chuyển.";
        alert(msg);
        setMessage("error", msg);
    }

    function formatOrderTablePaymentStatusHtml(o) {
        var pm = (o.paymentMethod || "").toLowerCase();
        var ps = (o.paymentStatus || "").toLowerCase();
        var cls = "pay-st ";
        if (pm !== "bank" && pm !== "vnpay") cls += "pay-st-na";
        else if (!ps || ps === "pending") cls += "pay-st-pending";
        else if (ps === "completed") cls += "pay-st-completed";
        else if (ps === "failed") cls += "pay-st-failed";
        else if (ps === "expired") cls += "pay-st-expired";
        else if (ps === "refunded") cls += "pay-st-refunded";
        else cls += "pay-st-pending";
        return '<span class="' + cls + '">' + escapeHtml(paymentStatusLabel(o.paymentStatus, o.paymentMethod)) + "</span>";
    }

    function nextStatusActionHtml(o) {
        var st = (o.status || "").toLowerCase();
        var carrier = String(o.shipmentCarrierCode || "").toUpperCase();
        if (carrier === "GHN") {
            return '<button type="button" class="row-action-menu__item" data-action="sync-ghn" data-id="' + escapeHtml(o.id) + '">Đồng bộ GHN</button>';
        }
        if (st === "pending") {
            return '<button type="button" class="row-action-menu__item" data-action="transition" data-next-status="confirmed" data-id="' + escapeHtml(o.id) + '">Xác nhận đơn</button>';
        }
        if (st === "confirmed") {
            if (!canProceedAfterPayment(o.paymentMethod, o.paymentStatus)) {
                return '<button type="button" class="row-action-menu__item" data-action="payment-required" data-id="' + escapeHtml(o.id) + '">Tạo thông tin vận chuyển</button>';
            }
            if (o.hasShipment) {
                return '<button type="button" class="row-action-menu__item" data-action="transition" data-next-status="shipping" data-id="' + escapeHtml(o.id) + '">Tiến hành giao hàng</button>';
            }
            return '<button type="button" class="row-action-menu__item" data-action="prepare-shipping" data-id="' + escapeHtml(o.id) + '">Tạo thông tin vận chuyển</button>';
        }
        if (st === "shipping") {
            return '<button type="button" class="row-action-menu__item" data-action="transition" data-next-status="delivered" data-id="' + escapeHtml(o.id) + '">Hoàn tất đơn</button>';
        }
        return "";
    }

    function renderTable() {
        var rows = orders;
        if (!rows.length) {
            tbody.innerHTML = '<tr><td colspan="8" class="empty">Không có dữ liệu phù hợp</td></tr>';
            return;
        }

        tbody.innerHTML = rows.map(function (o) {
            var userDisplay = o.userName || "Chưa có tên";
            var statusAction = nextStatusActionHtml(o);
            return "<tr>"
                + "<td>" + escapeHtml(o.orderCode || "") + "</td>"
                + "<td>" + escapeHtml(userDisplay) + "</td>"
                + "<td>" + escapeHtml(o.createdAt || "") + "</td>"
                + "<td>" + escapeHtml(toMoney(o.finalAmount)) + "</td>"
                + "<td>" + escapeHtml(paymentMethodToLabel(o.paymentMethod)) + "</td>"
                + "<td>" + statusBadge(o.status) + "</td>"
                + "<td>" + formatOrderTablePaymentStatusHtml(o) + "</td>"
                + '<td class="orders-table__col-actions"><div class="table-actions">'
                + '<button class="btn-view" type="button" data-action="edit" data-id="' + escapeHtml(o.id) + '"><i class="fa-solid fa-magnifying-glass"></i> Xem</button>'
                + '<button class="btn-cancel-order" type="button" data-action="delete" data-id="' + escapeHtml(o.id) + '">Hủy đơn</button>'
                + '<div class="table-actions-menu-wrap">'
                + '<button class="row-menu-button" type="button" data-action="toggle-row-menu" data-id="' + escapeHtml(o.id) + '" aria-label="Thao tác khác" aria-expanded="false"><i class="fa-solid fa-ellipsis-vertical" aria-hidden="true"></i></button>'
                + '<div class="row-action-menu hidden" data-menu-for="' + escapeHtml(o.id) + '" role="menu">'
                + (statusAction || '<span class="row-action-menu__item row-action-menu__item--disabled">Không có thao tác</span>')
                + '</div>'
                + '</div>'
                + "</div></td>"
                + "</tr>";
        }).join("");
    }

    function renderPagination() {
        pageInfo.textContent = "Trang " + (currentPage + 1) + " / " + (maxPage + 1);
        pageInput.value = String(currentPage + 1);
        btnPrevPage.disabled = currentPage <= 0;
        btnNextPage.disabled = currentPage >= maxPage;

        var pageNumbersEl = document.getElementById("pageNumbers");
        if (!pageNumbersEl) return;
        var html = "";
        for (var i = 0; i <= maxPage; i++) {
            html += '<button type="button" class="page-num' + (i === currentPage ? " active" : "") + '" data-page="' + i + '">' + (i + 1) + "</button>";
        }
        pageNumbersEl.innerHTML = html;
    }

    function goToPageFromInput() {
        var pageNumber = Number(pageInput.value || 1);
        if (!Number.isFinite(pageNumber)) pageNumber = 1;
        var target = pageNumber - 1;
        if (target < 0) target = 0;
        if (target > maxPage) target = maxPage;
        loadOrders(target);
    }

    function loadProducts() {
        return fetch(contextPath + "/api/admin/products", { method: "GET" })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) throw new Error(res.message || "Không tải danh sách sản phẩm");
                productsCache = res.data || [];
            });
    }

    function ensureProductsLoaded() {
        if (productsCache.length) return Promise.resolve();
        return loadProducts();
    }

    function getPriceForProduct(pid) {
        var p = productsCache.find(function (x) { return Number(x.id) === Number(pid); });
        return p ? Number(p.price) : 0;
    }

    function buildProductOptionsHtml(selectedId) {
        var h = '<option value="">-- Chọn sản phẩm --</option>';
        for (var i = 0; i < productsCache.length; i++) {
            var p = productsCache[i];
            var sel = Number(p.id) === Number(selectedId) ? " selected" : "";
            h += '<option value="' + escapeHtml(p.id) + '"' + sel + ">"
                + escapeHtml(p.name) + " - " + escapeHtml(toMoney(p.price)) + "</option>";
        }
        return h;
    }

    function collectItemsFromEditor() {
        var rows = orderItemsEditor.querySelectorAll(".order-item-row");
        var out = [];
        for (var i = 0; i < rows.length; i++) {
            var sel = rows[i].querySelector(".order-item-product");
            var q = rows[i].querySelector(".order-item-qty");
            var pid = Number(sel.value);
            var qty = Number(q.value || 0);
            if (!pid || qty < 1) continue;
            out.push({ productId: pid, quantity: qty });
        }
        return out;
    }

    function recalcTotalsFromLines() {
        var items = collectItemsFromEditor();
        var sub = 0;
        for (var i = 0; i < items.length; i++) {
            sub += getPriceForProduct(items[i].productId) * items[i].quantity;
        }
        setMoneyField(totalAmount, sub);
        var ship = getMoneyFieldValue(shippingFee);
        var disc = getMoneyFieldValue(discountAmount);
        var fin = Math.max(0, sub + ship - disc);
        setMoneyField(finalAmount, fin);
    }

    function addOrderItemRow(productId, qty) {
        var row = document.createElement("div");
        row.className = "order-item-row";
        var sel = document.createElement("select");
        sel.className = "order-item-product";
        sel.innerHTML = buildProductOptionsHtml(productId);
        var q = document.createElement("input");
        q.type = "number";
        q.className = "order-item-qty";
        q.min = "1";
        q.value = String(qty || 1);
        var rm = document.createElement("button");
        rm.type = "button";
        rm.className = "btn-remove-line";
        rm.setAttribute("aria-label", "Gỡ dòng");
        rm.textContent = "Gỡ";
        rm.addEventListener("click", function () {
            row.remove();
            recalcTotalsFromLines();
        });
        sel.addEventListener("change", recalcTotalsFromLines);
        q.addEventListener("input", recalcTotalsFromLines);
        row.appendChild(sel);
        row.appendChild(q);
        row.appendChild(rm);
        orderItemsEditor.appendChild(row);
    }

    function renderOrderItems(items) {
        orderItemsEditor.innerHTML = "";
        if (!items || !items.length) {
            addOrderItemRow(productsCache[0] ? productsCache[0].id : null, 1);
            return;
        }
        for (var i = 0; i < items.length; i++) {
            addOrderItemRow(items[i].productId, items[i].quantity);
        }
    }

    function paymentMethodToLabel(m) {
        var v = (m || "").toLowerCase();
        if (v === "cod") return "COD";
        if (v === "bank") return "Chuyển khoản";
        if (v === "vnpay") return "VNPay";
        return m || "—";
    }

    function receiveTypeToLabel(v) {
        var x = (v || "").toLowerCase();
        if (x === "delivery") return "Giao tận nơi";
        if (x === "pickup") return "Nhận tại siêu thị";
        return v || "—";
    }

    function deliveryMethodToLabel(v) {
        var x = (v || "").toLowerCase();
        if (x === "standard") return "Giao tiêu chuẩn";
        if (x === "express") return "Giao nhanh";
        if (x === "pickup") return "Nhận tại siêu thị";
        return v || "—";
    }

    function isPickupOrder() {
        if (!currentEditOrder) return false;
        var receiveType = String(currentEditOrder.receiveType || "").toLowerCase();
        var deliveryMethod = String(currentEditOrder.deliveryMethod || "").toLowerCase();
        return receiveType === "pickup" || deliveryMethod === "pickup";
    }

    function selectedCarrierCode() {
        return carrierCode ? String(carrierCode.value || "").toUpperCase() : "";
    }

    function isPickupCarrierSelected() {
        return selectedCarrierCode() === "PICKUP";
    }

    function isGhnShipment(timeline) {
        var shipment = timeline && timeline.shipment ? timeline.shipment : null;
        return !!(shipment && shipment.carrierCode === "GHN");
    }

    function isGhnMode(timeline) {
        return isGhnShipment(timeline) || selectedCarrierCode() === "GHN";
    }

    function updateGhnModeControls(timeline) {
        var hasGhnShipment = isGhnShipment(timeline);
        var ghnMode = isGhnMode(timeline);
        if (btnSyncGhn) btnSyncGhn.classList.toggle("hidden", !hasGhnShipment);
        if (shipmentEventForm) shipmentEventForm.classList.toggle("hidden", ghnMode);
        if (btnAddShipmentEvent) btnAddShipmentEvent.disabled = shipmentLoading || !hasCurrentShipment() || ghnMode;
    }

    function setShipmentEventOptions(options) {
        if (!shipmentEventStatus) return;
        var previous = shipmentEventStatus.value;
        shipmentEventStatus.innerHTML = options.map(function (option) {
            return '<option value="' + escapeHtml(option.value) + '">' + escapeHtml(option.label) + "</option>";
        }).join("");
        var hasPrevious = options.some(function (option) { return option.value === previous; });
        shipmentEventStatus.value = hasPrevious ? previous : (options[0] ? options[0].value : "");
    }

    function syncShipmentEventOptions() {
        if (isPickupCarrierSelected()) {
            setShipmentEventOptions([
                { value: "PICKUP_PREPARING", label: "Đơn hàng đang được chuẩn bị" },
                { value: "READY_FOR_PICKUP", label: "Sẵn sàng nhận tại siêu thị" },
                { value: "PICKED_UP_BY_CUSTOMER", label: "Khách đã nhận hàng" }
            ]);
            return;
        }
        setShipmentEventOptions([
            { value: "SHIPPING", label: "Đơn hàng đang được chuẩn bị giao" },
            { value: "CARRIER_RECEIVED", label: "Đối tác đã nhận đơn" },
            { value: "DELIVERING", label: "Đang giao" },
            { value: "DELIVERED", label: "Đã giao" }
        ]);
    }

    function syncCarrierOptionsForReceiveType() {
        if (!carrierCode) return;
        var pickupOption = carrierCode.querySelector('option[value="PICKUP"]');
        if (isPickupOrder()) {
            carrierCode.value = "PICKUP";
            carrierCode.disabled = true;
            if (pickupOption) {
                pickupOption.hidden = false;
                pickupOption.disabled = false;
            }
        } else {
            if (pickupOption) {
                pickupOption.hidden = true;
                pickupOption.disabled = true;
            }
            if (carrierCode.value === "PICKUP") {
                carrierCode.value = "";
            }
        }
        syncShipmentEventOptions();
    }

    function renderPaymentBox(order, payment) {
        var pmRaw = order && order.paymentMethod ? order.paymentMethod : "";
        var stRaw = payment && payment.paymentStatus != null ? payment.paymentStatus : "pending";
        var st = (stRaw || "").toString().toLowerCase() || "pending";
        paymentStatusBadgeEl.textContent = paymentStatusLabel(stRaw, pmRaw);
        paymentStatusBadgeEl.className = "payment-status-badge " + escapeHtml(st);
        paymentTxnId.textContent = (payment && payment.transactionId) ? payment.transactionId : "—";
        paymentPaidAt.textContent = (payment && payment.paidAt) ? payment.paidAt : "—";
    }

    function loadPaymentInfo(orderIdVal) {
        return fetch(contextPath + "/api/admin/payments/" + encodeURIComponent(orderIdVal), { method: "GET" })
            .then(function (r) { return r.json(); })
            .then(function (res) { return res && res.success ? (res.data || null) : null; })
            .catch(function () { return null; });
    }

    function trackingStatusLabel(st) {
        var v = (st || "").toUpperCase();
        if (v === "ORDER_PLACED") return "Đơn giao hàng đã được tạo";
        if (v === "SHOP_CONFIRMED") return "Đơn hàng đã được xác nhận";
        if (v === "ORDER_PAID") return "Đơn hàng đã được thanh toán";
        if (v === "CREATED" || v === "SHIPMENT_CREATED") return "Đã tạo thông tin vận chuyển";
        if (v === "CARRIER_RECEIVED") return "Đối tác đã nhận đơn";
        if (v === "SHIPPING") return "Đang chuẩn bị giao";
        if (v === "DELIVERING") return "Đang giao";
        if (v === "DELIVERED") return "Đã giao";
        if (v === "PICKUP_PREPARING") return "Đơn hàng đang được chuẩn bị";
        if (v === "READY_FOR_PICKUP") return "Sẵn sàng nhận tại siêu thị";
        if (v === "PICKED_UP_BY_CUSTOMER") return "Khách đã nhận hàng";
        if (v === "FAILED") return "Giao thất bại";
        if (v === "CANCELLED") return "Đã hủy";
        return st || "Chưa có thông tin vận chuyển";
    }

    function setShipmentLoading(isLoading) {
        shipmentLoading = !!isLoading;
        if (btnCreateTracking) btnCreateTracking.disabled = shipmentLoading;
        if (btnSyncGhn) btnSyncGhn.disabled = shipmentLoading;
        updateGhnModeControls(currentShipmentTimeline);
    }

    function showShipmentError(message) {
        if (!shipmentError) return;
        if (!message) {
            shipmentError.classList.add("hidden");
            shipmentError.textContent = "";
            return;
        }
        shipmentError.textContent = message;
        shipmentError.classList.remove("hidden");
    }

    function renderShipmentPanel(timeline) {
        currentShipmentTimeline = timeline || null;
        showShipmentError("");
        var shipment = timeline && timeline.shipment ? timeline.shipment : null;
        var events = timeline && timeline.events ? timeline.events : [];
        var hasShipment = !!shipment;

        if (carrierCode && hasShipment && shipment.carrierCode) {
            carrierCode.value = shipment.carrierCode;
        }
        if (carrierCode) {
            carrierCode.disabled = hasShipment || isPickupOrder();
        }
        syncShipmentEventOptions();
        suggestMissingShipmentEventForOrderStatus(timeline);
        if (btnCreateTracking) btnCreateTracking.classList.toggle("hidden", hasShipment);
        updateGhnModeControls(timeline);
        updateShipmentSectionVisibility();

        if (shipmentCurrentStatus) {
            shipmentCurrentStatus.textContent = hasShipment
                ? (timeline.currentDisplayStatus || trackingStatusLabel(shipment.trackingStatus))
                : "Chưa có thông tin vận chuyển";
        }
        if (shipmentTrackingCode) {
            shipmentTrackingCode.textContent = hasShipment
                ? (shipment.trackingCode || shipment.carrierCode || "—")
                : "—";
        }

        if (!shipmentTimelineList) return;
        if (!events.length) {
            shipmentTimelineList.innerHTML = '<li class="shipment-timeline__empty">Chưa có mốc vận chuyển.</li>';
            return;
        }
        shipmentTimelineList.innerHTML = events.map(function (ev) {
            return '<li class="shipment-timeline__item">'
                + '<span class="shipment-timeline__status">' + escapeHtml(trackingStatusLabel(ev.eventStatus)) + '</span>'
                + '<strong>' + escapeHtml(ev.eventMessage || '') + '</strong>'
                + '<small>' + escapeHtml(ev.eventLocation || '—') + ' · ' + escapeHtml(ev.eventTime || '') + '</small>'
                + '</li>';
        }).join("");
    }

    function getShipmentTimelineForOrder(orderIdVal) {
        return fetch(contextPath + "/api/admin/shipments/" + encodeURIComponent(orderIdVal), { method: "GET" })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) throw new Error(apiErrorMessage(res, "Không tải được thông tin vận chuyển"));
                return res.data || null;
            });
    }

    function hasShipmentEvent(timeline, eventStatus) {
        var events = timeline && timeline.events ? timeline.events : [];
        return events.some(function (ev) {
            return ev && ev.eventStatus === eventStatus;
        });
    }

    function isUniqueShipmentEventStatus(eventStatus) {
        return [
            "ORDER_PLACED",
            "SHOP_CONFIRMED",
            "ORDER_PAID",
            "SHIPMENT_CREATED",
            "CARRIER_RECEIVED",
            "SHIPPING",
            "DELIVERING",
            "DELIVERED",
            "PICKUP_PREPARING",
            "READY_FOR_PICKUP",
            "PICKED_UP_BY_CUSTOMER"
        ].indexOf(eventStatus) >= 0;
    }

    function validateShipmentEventFlow(shipment, eventStatus) {
        if (!shipment) return "Cần tạo thông tin vận chuyển trước khi thêm mốc.";
        var timeline = currentShipmentTimeline || {};
        var pickup = shipment.carrierCode === "PICKUP";
        if (!pickup && (!shipment.carrierCode || !shipment.carrierName)) {
            return "Cần chọn đối tác vận chuyển trước khi cập nhật mốc vận chuyển.";
        }
        if (isUniqueShipmentEventStatus(eventStatus) && hasShipmentEvent(timeline, eventStatus)) {
            return "Mốc này đã tồn tại trong timeline.";
        }
        if (pickup) {
            if (eventStatus === "CARRIER_RECEIVED" || eventStatus === "DELIVERING" || eventStatus === "DELIVERED") {
                return "Đơn nhận tại siêu thị không dùng mốc giao hàng qua đối tác.";
            }
            if (eventStatus === "PICKED_UP_BY_CUSTOMER" && !hasShipmentEvent(timeline, "READY_FOR_PICKUP")) {
                return "Cần có mốc Sẵn sàng nhận tại siêu thị trước khi khách nhận hàng.";
            }
            return "";
        }
        if (eventStatus === "PICKUP_PREPARING" || eventStatus === "READY_FOR_PICKUP" || eventStatus === "PICKED_UP_BY_CUSTOMER") {
            return "Đơn giao hàng không dùng mốc nhận tại siêu thị.";
        }
        if (eventStatus === "DELIVERING" && !hasShipmentEvent(timeline, "CARRIER_RECEIVED")) {
            return "Cần lưu mốc Đối tác đã nhận đơn trước khi chuyển sang Đang giao.";
        }
        if (eventStatus === "DELIVERED" && !hasShipmentEvent(timeline, "DELIVERING")) {
            return "Cần lưu mốc Đang giao trước khi chuyển sang Đã giao.";
        }
        return "";
    }

    function ensureCarrierReceivedBeforeShipping(orderIdVal) {
        return getShipmentTimelineForOrder(orderIdVal)
            .then(function (timeline) {
                var shipment = timeline && timeline.shipment ? timeline.shipment : null;
                if (shipment && shipment.carrierCode === "PICKUP") {
                    return true;
                }
                if (hasShipmentEvent(timeline, "CARRIER_RECEIVED")) {
                    return true;
                }
                var message = "Cần lưu mốc Đối tác đã nhận đơn trước khi tiến hành giao hàng.";
                setMessage("error", message);
                alert(message);
                return false;
            })
            .catch(function (e) {
                setMessage("error", "Không thể kiểm tra mốc vận chuyển: " + e.message);
                return false;
            });
    }

    function loadShipment(orderIdVal) {
        renderShipmentPanel(null);
        setShipmentLoading(true);
        return getShipmentTimelineForOrder(orderIdVal)
            .then(function (timeline) {
                renderShipmentPanel(timeline);
            })
            .catch(function (e) {
                showShipmentError("Không tải được thông tin vận chuyển: " + e.message);
            })
            .finally(function () {
                setShipmentLoading(false);
            });
    }

    function selectedCarrierName() {
        if (!carrierCode || !carrierCode.value) return "";
        var opt = carrierCode.options[carrierCode.selectedIndex];
        return opt ? opt.textContent : carrierCode.value;
    }

    function selectedShipmentEventLabel() {
        if (!shipmentEventStatus || !shipmentEventStatus.value) return "Đơn hàng đang được cập nhật";
        var opt = shipmentEventStatus.options[shipmentEventStatus.selectedIndex];
        return opt ? opt.textContent.trim() : trackingStatusLabel(shipmentEventStatus.value);
    }

    function isSystemShipmentEventMessage(message) {
        var value = (message || "").trim();
        if (!value) return true;
        if (lastAutoShipmentEventMessage && value === lastAutoShipmentEventMessage) return true;
        if (!shipmentEventStatus) return false;
        for (var i = 0; i < shipmentEventStatus.options.length; i++) {
            if (value === shipmentEventStatus.options[i].textContent.trim()) {
                return true;
            }
        }
        return false;
    }

    function selectedShipmentEventLocation() {
        var location = shipmentEventLocation ? shipmentEventLocation.value.trim() : "";
        if (location) return location;
        return selectedCarrierName() || "Đối tác vận chuyển";
    }

    function populateShipmentTimeSelects() {
        if (shipmentEventHour && shipmentEventHour.options.length <= 1) {
            for (var h = 0; h < 24; h++) {
                var hour = String(h).padStart(2, "0");
                shipmentEventHour.appendChild(new Option(hour, hour));
            }
        }
        if (shipmentEventMinute && shipmentEventMinute.options.length <= 1) {
            for (var m = 0; m < 60; m++) {
                var minute = String(m).padStart(2, "0");
                shipmentEventMinute.appendChild(new Option(minute, minute));
            }
        }
    }

    function getShipmentEventTimeValue() {
        if (!shipmentEventDate || !shipmentEventDate.value) return "";
        var hour = shipmentEventHour && shipmentEventHour.value ? shipmentEventHour.value : "00";
        var minute = shipmentEventMinute && shipmentEventMinute.value ? shipmentEventMinute.value : "00";
        return shipmentEventDate.value + " " + hour + ":" + minute;
    }

    function clearShipmentEventTimePicker() {
        if (shipmentEventDate) shipmentEventDate.value = "";
        if (shipmentEventHour) shipmentEventHour.value = "";
        if (shipmentEventMinute) shipmentEventMinute.value = "";
        if (shipmentEventTime) shipmentEventTime.value = "";
    }

    function createTracking(orderIdVal) {
        if (!carrierCode || !carrierCode.value) {
            showShipmentError("Cần chọn đối tác vận chuyển trước khi tạo thông tin vận chuyển.");
            return Promise.reject(new Error("Cần chọn đối tác vận chuyển"));
        }
        setShipmentLoading(true);
        showShipmentError("");
        return fetch(contextPath + "/api/admin/shipments/" + encodeURIComponent(orderIdVal) + "/tracking", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                carrierCode: carrierCode.value,
                carrierName: selectedCarrierName()
            })
        })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) throw new Error(apiErrorMessage(res, "Không tạo được thông tin vận chuyển"));
                renderShipmentPanel(res.data || null);
                return res.data || null;
            })
            .catch(function (e) {
                showShipmentError("Không tạo được thông tin vận chuyển: " + e.message);
                throw e;
            })
            .finally(function () {
                setShipmentLoading(false);
            });
    }

    function syncGhnTracking(orderIdVal) {
        if (!orderIdVal) {
            showShipmentError("Không xác định được đơn cần đồng bộ GHN.");
            return Promise.reject(new Error("Thiếu mã đơn"));
        }
        setShipmentLoading(true);
        showShipmentError("");
        return fetch(contextPath + "/api/admin/shipments/" + encodeURIComponent(orderIdVal) + "/sync-ghn", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: "{}"
        })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) throw new Error(apiErrorMessage(res, "Không đồng bộ được GHN"));
                renderShipmentPanel(res.data || null);
                setMessage("success", "Đã đồng bộ trạng thái GHN");
                return getOrderDetail(orderIdVal)
                    .then(function (data) {
                        if (data && data.order) {
                            currentEditOrder = data.order;
                            if (status) {
                                status.value = data.order.status || status.value;
                                syncStatusFlow();
                            }
                        }
                        return loadOrders(currentPage);
                    });
            })
            .catch(function (e) {
                showShipmentError("Không đồng bộ được GHN: " + e.message);
                setMessage("error", "Không đồng bộ được GHN: " + e.message);
                throw e;
            })
            .finally(function () {
                setShipmentLoading(false);
            });
    }

    function postShipmentEvent(shipmentId, eventStatus, eventMessage, eventLocation, eventTime) {
        var payload = {
            eventStatus: eventStatus,
            eventMessage: eventMessage,
            eventLocation: eventLocation || "Đối tác vận chuyển",
            eventTime: eventTime || ""
        };
        return fetch(contextPath + "/api/admin/shipments/" + encodeURIComponent(shipmentId) + "/events", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) throw new Error(apiErrorMessage(res, "Không thêm được mốc vận chuyển"));
                return res;
            });
    }

    function addShipmentEvent(shipmentId) {
        if (!shipmentId) {
            showShipmentError("Cần tạo thông tin vận chuyển trước khi thêm mốc.");
            return Promise.reject(new Error("Chưa có thông tin vận chuyển"));
        }
        var message = shipmentEventMessage ? shipmentEventMessage.value.trim() : "";
        if (!message) {
            message = selectedShipmentEventLabel();
        }
        var eventStatus = shipmentEventStatus ? shipmentEventStatus.value : "SHIPPING";
        var shipment = currentShipmentTimeline && currentShipmentTimeline.shipment
            ? currentShipmentTimeline.shipment
            : null;
        var validationMessage = validateShipmentEventFlow(shipment, eventStatus);
        if (validationMessage) {
            showShipmentError(validationMessage);
            return Promise.reject(new Error(validationMessage));
        }
        setShipmentLoading(true);
        showShipmentError("");
        return postShipmentEvent(shipmentId, eventStatus, message, selectedShipmentEventLocation(), getShipmentEventTimeValue())
            .then(function (res) {
                if (shipmentEventMessage) shipmentEventMessage.value = "";
                if (shipmentEventLocation) shipmentEventLocation.value = "";
                clearShipmentEventTimePicker();
                shipmentEventDirty = false;
                lastAutoShipmentEventMessage = "";
                renderShipmentPanel(res.data || null);
                var nextOrderStatus = orderStatusFromShipmentEvent(eventStatus);
                if (!nextOrderStatus) {
                    return res.data || null;
                }
                return syncOrderStatusAfterShipmentEvent(orderId ? orderId.value : 0, nextOrderStatus)
                    .then(function () {
                        applyOrderStatusLocally(orderId ? orderId.value : 0, nextOrderStatus);
                        return res.data || null;
                    });
            })
            .catch(function (e) {
                showShipmentError("Không thêm được mốc vận chuyển: " + e.message);
                throw e;
            })
            .finally(function () {
                setShipmentLoading(false);
            });
    }

    function syncOrderStatusAfterShipmentEvent(orderIdVal, nextStatus) {
        if (!orderIdVal || !nextStatus) return Promise.resolve();
        return getOrderDetail(orderIdVal)
            .then(function (data) {
                var payload = buildUpdatePayloadFromDetail(data, nextStatus);
                return fetch(contextPath + "/api/admin/orders/" + encodeURIComponent(payload.id), {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(payload.body)
                });
            })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) {
                    throw new Error(apiErrorMessage(res, "Không đồng bộ được trạng thái đơn hàng"));
                }
            });
    }

    function hasCurrentShipment() {
        return !!(currentShipmentTimeline && currentShipmentTimeline.shipment);
    }

    function shouldAutoCreateTrackingAfterOrderSave(orderStatus) {
        return statusAllowsShipment(orderStatus)
            && !hasCurrentShipment()
            && !!(carrierCode && carrierCode.value);
    }

    function shouldSaveShipmentEventAfterOrderSave() {
        if (shipmentEventDirty) return true;
        if (!currentShipmentTimeline || !currentShipmentTimeline.shipment || !shipmentEventStatus || !shipmentEventStatus.value) {
            return false;
        }
        return isUniqueShipmentEventStatus(shipmentEventStatus.value)
            && !hasShipmentEvent(currentShipmentTimeline, shipmentEventStatus.value);
    }

    function saveShipmentChangesAfterOrderSave(orderIdVal, orderStatus) {
        var chain = Promise.resolve(currentShipmentTimeline);
        var willCreateTracking = shouldAutoCreateTrackingAfterOrderSave(orderStatus);
        var willSaveEvent = shouldSaveShipmentEventAfterOrderSave();

        if (!willCreateTracking && !willSaveEvent) {
            return chain;
        }
        if (willCreateTracking) {
            chain = chain.then(function () {
                setMessage("success", "Đã cập nhật đơn #" + orderIdVal + ". Đang tạo thông tin vận chuyển...");
                return createTracking(orderIdVal);
            });
        }
        if (willSaveEvent || willCreateTracking) {
            chain = chain.then(function (timeline) {
                if (!shouldSaveShipmentEventAfterOrderSave()) {
                    return timeline;
                }
                var shipment = timeline && timeline.shipment
                    ? timeline.shipment
                    : (currentShipmentTimeline && currentShipmentTimeline.shipment ? currentShipmentTimeline.shipment : null);
                return addShipmentEvent(shipment ? shipment.id : null);
            });
        }
        return chain;
    }

    function validateShipmentBeforeShipping() {
        if (!currentOrderCanUseShipmentActions()) {
            updateShipmentSectionVisibility();
            showPaymentRequiredForShipment();
            return false;
        }
        if (String(status.value || "").toLowerCase() === "shipping" && !hasCurrentShipment() && (!carrierCode || !carrierCode.value)) {
            updateShipmentSectionVisibility();
            showShipmentError("Cần chọn đối tác vận chuyển trước khi chuyển đơn sang Đang giao.");
            return false;
        }
        if (shouldSaveShipmentEventAfterOrderSave() && !hasCurrentShipment() && (!carrierCode || !carrierCode.value)) {
            updateShipmentSectionVisibility();
            showShipmentError("Cần chọn đối tác vận chuyển trước khi lưu mốc vận chuyển mới.");
            return false;
        }
        return true;
    }

    function openEditOrderFromDetail(data) {
        var o = data.order;
        currentEditOrder = o;
        currentEditPayment = null;
        orderId.value = o.id;
        orderCode.value = o.orderCode || "";
        status.value = o.status || "pending";
        syncStatusFlow();
        notes.value = extractPureNote(o.notes);
        setMoneyField(shippingFee, o.shippingFee != null ? o.shippingFee : 0);
        setMoneyField(discountAmount, o.discountAmount != null ? o.discountAmount : 0);
        customerPhone.value = data.phone != null ? data.phone : "";
        customerAddress.value = data.address != null ? data.address : "";
        if (carrierCode) {
            carrierCode.value = "";
            carrierCode.disabled = false;
        }
        syncCarrierOptionsForReceiveType();
        currentShipmentTimeline = null;
        shipmentEventDirty = false;
        lastAutoShipmentEventMessage = "";
        showShipmentError("");
        updateShipmentSectionVisibility();
        renderOrderItems(data.items || []);
        recalcTotalsFromLines();
        editModal.classList.remove("hidden");

        var pickupOrder = isPickupOrder();
        if (displayReceiveTypeRow) displayReceiveTypeRow.classList.toggle("hidden", pickupOrder);
        if (displayReceiveType) displayReceiveType.textContent = receiveTypeToLabel(o.receiveType);
        if (displayDeliveryMethod) {
            displayDeliveryMethod.textContent = deliveryMethodToLabel(o.deliveryMethod);
        }
        if (displayPaymentMethod) displayPaymentMethod.textContent = paymentMethodToLabel(o.paymentMethod);

        renderPaymentBox(o, null);
        loadPaymentInfo(o.id).then(function (payment) {
            currentEditPayment = payment;
            renderPaymentBox(o, payment);
            updateShipmentSectionVisibility();
        });
        loadShipment(o.id);
    }

    function openEditOrder(id) {
        clearMessage();
        ensureProductsLoaded()
            .then(function () {
                return fetch(contextPath + "/api/admin/orders/" + encodeURIComponent(id), { method: "GET" });
            })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) throw new Error(res.message || "Không tải chi tiết đơn");
                openEditOrderFromDetail(res.data);
            })
            .catch(function (e) {
                setMessage("error", "Lỗi: " + e.message);
            });
    }

    function closeModal() {
        editModal.classList.add("hidden");
    }

    function loadOrders(page) {
        if (typeof page === "number") {
            currentPage = page;
        }
        clearMessage();
        tbody.innerHTML = '<tr><td colspan="8" class="empty">Đang tải dữ liệu...</td></tr>';
        return fetch(contextPath + "/api/admin/orders?" + buildOrdersQueryString(currentPage), { method: "GET" })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) {
                    throw new Error(res.message || "Không tải được danh sách đơn hàng");
                }
                currentPage = Number(res.currentPage || 0);
                maxPage = Number(res.page || 0);
                PAGE_SIZE = Number(res.size || 10);
                pageSizeSelect.value = String(PAGE_SIZE);
                orders = res.data || [];
                updateStats(orders);
                renderTable();
                renderPagination();
            })
            .catch(function (e) {
                tbody.innerHTML = '<tr><td colspan="8" class="empty">Không tải được dữ liệu</td></tr>';
                setMessage("error", "Lỗi tải đơn hàng: " + e.message);
            });
    }

    function deleteOrder(id) {
        if (!confirm("Bạn chắc chắn muốn hủy đơn #" + id + "?")) {
            return;
        }
        clearMessage();
        fetch(contextPath + "/api/admin/orders/" + encodeURIComponent(id), {
            method: "DELETE"
        })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) {
                    throw new Error(res.message || "Hủy đơn thất bại");
                }
                setMessage("success", "Đã hủy đơn hàng #" + id);
                return loadOrders(currentPage);
            })
            .catch(function (e) {
                setMessage("error", "Không thể hủy đơn: " + e.message);
            });
    }

    function getOrderDetail(id) {
        return fetch(contextPath + "/api/admin/orders/" + encodeURIComponent(id), { method: "GET" })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) throw new Error(res.message || "Không tải chi tiết đơn");
                return res.data;
            });
    }

    function buildUpdatePayloadFromDetail(data, nextStatus) {
        var o = data.order || {};
        return {
            id: Number(o.id),
            body: {
                status: nextStatus,
                notes: extractPureNote(o.notes),
                shippingFee: Number(o.shippingFee != null ? o.shippingFee : 0),
                discountAmount: Number(o.discountAmount != null ? o.discountAmount : 0),
                phone: data.phone != null ? String(data.phone).trim() : "",
                address: data.address != null ? String(data.address).trim() : "",
                items: (data.items || []).map(function (it) {
                    return {
                        productId: Number(it.productId != null ? it.productId : it.id),
                        quantity: Number(it.quantity || 1)
                    };
                })
            }
        };
    }

    function shipmentEventForOrderStatus(timeline, nextStatus) {
        var shipment = timeline && timeline.shipment ? timeline.shipment : null;
        if (!shipment) return null;
        var pickup = shipment.carrierCode === "PICKUP";
        var carrier = shipment.carrierName || shipment.carrierCode || "Đối tác vận chuyển";
        var statusValue = (nextStatus || "").toLowerCase();
        if (statusValue === "shipping") {
            return pickup
                ? { status: "READY_FOR_PICKUP", message: "Sẵn sàng nhận tại siêu thị", location: "Milk Shop" }
                : { status: "DELIVERING", message: "Đang giao", location: carrier };
        }
        if (statusValue === "delivered") {
            return pickup
                ? { status: "PICKED_UP_BY_CUSTOMER", message: "Khách đã nhận hàng", location: "Milk Shop" }
                : { status: "DELIVERED", message: "Đã giao", location: carrier };
        }
        return null;
    }

    function suggestMissingShipmentEventForOrderStatus(timeline) {
        if (!status || !shipmentEventStatus || !timeline || !timeline.shipment) return;
        var event = shipmentEventForOrderStatus(timeline, status.value);
        if (!event || hasShipmentEvent(timeline, event.status)) return;
        shipmentEventStatus.value = event.status;
        lastAutoShipmentEventMessage = event.message;
        if (shipmentEventMessage && isSystemShipmentEventMessage(shipmentEventMessage.value)) {
            shipmentEventMessage.value = event.message;
        }
    }

    function syncShipmentEventAfterTableStatus(orderIdVal, nextStatus) {
        if (nextStatus !== "shipping" && nextStatus !== "delivered") {
            return Promise.resolve();
        }
        return getShipmentTimelineForOrder(orderIdVal)
            .then(function (timeline) {
                var event = shipmentEventForOrderStatus(timeline, nextStatus);
                if (!event || !timeline.shipment || hasShipmentEvent(timeline, event.status)) {
                    return timeline;
                }
                return postShipmentEvent(timeline.shipment.id, event.status, event.message, event.location, "")
                    .then(function (res) { return res.data || timeline; });
            });
    }

    function updateOrderStatusFromTable(id, nextStatus) {
        clearMessage();
        return syncShipmentEventAfterTableStatus(id, nextStatus)
            .then(function () {
                return getOrderDetail(id);
            })
            .then(function (data) {
                var payload = buildUpdatePayloadFromDetail(data, nextStatus);
                payload.body.deferShipmentValidation = true;
                payload.body.skipShipmentAutoEvent = true;
                return updateOrder(payload, {
                    skipShipmentChanges: true,
                    skipReload: true
                });
            })
            .then(function () {
                setMessage("success", "Đã cập nhật trạng thái đơn");
                return loadOrders(currentPage);
            })
            .catch(function (e) {
                setMessage("error", "Không thể cập nhật trạng thái đơn: " + e.message);
            });
    }

    function updateOrder(payload, options) {
        options = options || {};
        clearMessage();
        if (!options.skipShipmentChanges && shouldAutoCreateTrackingAfterOrderSave(payload.body.status)) {
            payload.body.deferShipmentValidation = true;
        }
        return fetch(contextPath + "/api/admin/orders/" + encodeURIComponent(payload.id), {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload.body)
        })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (!res.success) {
                    throw new Error(apiErrorMessage(res, "Cập nhật thất bại"));
                }
                if (options.skipShipmentChanges) {
                    setMessage("success", "Đã cập nhật đơn hàng #" + payload.id);
                    if (options.skipReload) {
                        return res.data || null;
                    }
                    return loadOrders(currentPage);
                }
                return saveShipmentChangesAfterOrderSave(payload.id, payload.body.status)
                    .then(function () {
                        setMessage("success", "Đã lưu thay đổi đơn hàng #" + payload.id);
                        closeModal();
                        return loadOrders(currentPage);
                    })
                    .catch(function (e) {
                        setMessage("error", "Đơn đã cập nhật nhưng chưa lưu được theo dõi vận chuyển: " + e.message);
                        return loadOrders(currentPage);
                    });
            })
            .catch(function (e) {
                setMessage("error", "Không thể cập nhật đơn: " + e.message);
            });
    }

    tbody.addEventListener("click", function (e) {
        var target = e.target;
        if (!(target instanceof HTMLElement)) return;
        var btn = target.closest("button[data-action]");
        if (!btn) return;
        var action = btn.getAttribute("data-action");
        var id = Number(btn.getAttribute("data-id"));
        if (!action || !id) return;

        if (action === "toggle-row-menu") {
            var menu = tbody.querySelector('.row-action-menu[data-menu-for="' + id + '"]');
            var willOpen = menu && menu.classList.contains("hidden");
            var menus = tbody.querySelectorAll(".row-action-menu");
            var menuButtons = tbody.querySelectorAll(".row-menu-button");
            for (var mi = 0; mi < menus.length; mi++) menus[mi].classList.add("hidden");
            for (var bi = 0; bi < menuButtons.length; bi++) menuButtons[bi].setAttribute("aria-expanded", "false");
            if (menu && willOpen) {
                menu.classList.remove("hidden");
                btn.setAttribute("aria-expanded", "true");
            }
            return;
        }

        if (action === "delete") {
            deleteOrder(id);
            return;
        }

        if (action === "edit") {
            openEditOrder(id);
            return;
        }

        if (action === "prepare-shipping") {
            openEditOrder(id);
            return;
        }

        if (action === "payment-required") {
            alertPaymentRequiredForShipment();
            return;
        }

        if (action === "sync-ghn") {
            syncGhnTracking(id).catch(function () {});
            return;
        }

        if (action === "transition") {
            var nextStatus = btn.getAttribute("data-next-status");
            if (!nextStatus) return;
            if (nextStatus === "shipping") {
                ensureCarrierReceivedBeforeShipping(id).then(function (ok) {
                    if (ok) updateOrderStatusFromTable(id, nextStatus);
                });
                return;
            }
            updateOrderStatusFromTable(id, nextStatus);
        }
    });

    document.addEventListener("click", function (e) {
        var target = e.target;
        if (!(target instanceof HTMLElement)) return;
        if (target.closest(".admin-topnav__profile-wrap")) return;
        if (target.closest(".table-actions-menu-wrap")) return;
        var menus = tbody.querySelectorAll(".row-action-menu");
        var menuButtons = tbody.querySelectorAll(".row-menu-button");
        for (var mi = 0; mi < menus.length; mi++) menus[mi].classList.add("hidden");
        for (var bi = 0; bi < menuButtons.length; bi++) menuButtons[bi].setAttribute("aria-expanded", "false");
    });

    if (keywordInput) {
        keywordInput.addEventListener("input", scheduleReloadFirstPage);
        keywordInput.addEventListener("keydown", function (e) {
            if (e.key === "Enter") {
                e.preventDefault();
                loadOrders(0);
            }
        });
    }

    if (btnSearchOrders) {
        btnSearchOrders.addEventListener("click", function () {
            loadOrders(0);
        });
    }

    function clearFiltersAndReload() {
        currentStatus = "";
        if (keywordInput) keywordInput.value = "";
        if (dateFrom) dateFrom.value = "";
        if (dateTo) dateTo.value = "";
        syncTabStyles();
        loadOrders(0);
    }

    var orderTabs = document.querySelectorAll(".order-tab");
    for (var ti = 0; ti < orderTabs.length; ti++) {
        orderTabs[ti].addEventListener("click", function () {
            currentStatus = this.getAttribute("data-status") || "";
            syncTabStyles();
            loadOrders(0);
        });
    }

    if (dateFrom) dateFrom.addEventListener("change", function () { loadOrders(0); });
    if (dateTo) dateTo.addEventListener("change", function () { loadOrders(0); });

    if (shipmentEventStatus) {
        shipmentEventStatus.addEventListener("change", function () {
            shipmentEventDirty = true;
            if (shipmentEventMessage && isSystemShipmentEventMessage(shipmentEventMessage.value)) {
                lastAutoShipmentEventMessage = selectedShipmentEventLabel();
                shipmentEventMessage.value = lastAutoShipmentEventMessage;
            }
        });
    }
    if (carrierCode) {
        carrierCode.addEventListener("change", function () {
            syncShipmentEventOptions();
        });
    }
    if (shipmentEventMessage) {
        shipmentEventMessage.addEventListener("input", function () {
            shipmentEventDirty = true;
        });
    }
    if (shipmentEventLocation) {
        shipmentEventLocation.addEventListener("input", function () {
            shipmentEventDirty = true;
        });
    }
    if (shipmentEventDate) {
        shipmentEventDate.addEventListener("change", function () {
            shipmentEventDirty = true;
        });
    }
    if (shipmentEventHour) {
        shipmentEventHour.addEventListener("change", function () {
            shipmentEventDirty = true;
        });
    }
    if (shipmentEventMinute) {
        shipmentEventMinute.addEventListener("change", function () {
            shipmentEventDirty = true;
        });
    }

    var pageNumbersEl = document.getElementById("pageNumbers");
    if (pageNumbersEl) {
        pageNumbersEl.addEventListener("click", function (e) {
            var el = e.target;
            if (!(el instanceof HTMLElement)) return;
            var btn = el.closest(".page-num");
            if (!btn) return;
            var p = Number(btn.getAttribute("data-page"));
            if (Number.isFinite(p)) loadOrders(p);
        });
    }

    document.getElementById("btnReload").addEventListener("click", clearFiltersAndReload);
    btnPrevPage.addEventListener("click", function () {
        if (currentPage > 0) {
            loadOrders(currentPage - 1);
        }
    });
    btnNextPage.addEventListener("click", function () {
        if (currentPage < maxPage) {
            loadOrders(currentPage + 1);
        }
    });
    btnGoPage.addEventListener("click", goToPageFromInput);
    pageSizeSelect.addEventListener("change", function () {
        PAGE_SIZE = Number(pageSizeSelect.value || 10);
        loadOrders(0);
    });
    pageInput.addEventListener("keydown", function (e) {
        if (e.key === "Enter") {
            e.preventDefault();
            goToPageFromInput();
        }
    });
    document.getElementById("btnCloseModal").addEventListener("click", closeModal);
    document.getElementById("btnCancel").addEventListener("click", closeModal);

    shippingFee.addEventListener("focus", function () { prepareEditableMoneyField(shippingFee); });
    discountAmount.addEventListener("focus", function () { prepareEditableMoneyField(discountAmount); });
    shippingFee.addEventListener("input", function () {
        shippingFee.dataset.rawValue = String(parseMoneyInput(shippingFee.value));
        recalcTotalsFromLines();
    });
    discountAmount.addEventListener("input", function () {
        discountAmount.dataset.rawValue = String(parseMoneyInput(discountAmount.value));
        recalcTotalsFromLines();
    });
    shippingFee.addEventListener("blur", function () {
        setMoneyField(shippingFee, getMoneyFieldValue(shippingFee));
        recalcTotalsFromLines();
    });
    discountAmount.addEventListener("blur", function () {
        setMoneyField(discountAmount, getMoneyFieldValue(discountAmount));
        recalcTotalsFromLines();
    });

    btnAddOrderItem.addEventListener("click", function () {
        var defPid = productsCache[0] ? productsCache[0].id : null;
        addOrderItemRow(defPid, 1);
        recalcTotalsFromLines();
    });

    if (btnCreateTracking) {
        btnCreateTracking.addEventListener("click", function () {
            var id = Number(orderId.value);
            if (!id) return;
            if (!currentOrderCanUseShipmentActions()) {
                showPaymentRequiredForShipment();
                return;
            }
            var ok = confirm("Tạo thông tin vận chuyển sẽ lưu ngay, độc lập với nút Lưu thay đổi đơn hàng. Tiếp tục?");
            if (!ok) return;
            createTracking(id).catch(function () {});
        });
    }

    if (btnSyncGhn) {
        btnSyncGhn.addEventListener("click", function () {
            var id = Number(orderId.value);
            if (!id) return;
            syncGhnTracking(id).catch(function () {});
        });
    }

    if (btnAddShipmentEvent) {
        btnAddShipmentEvent.addEventListener("click", function () {
            var shipment = currentShipmentTimeline && currentShipmentTimeline.shipment
                ? currentShipmentTimeline.shipment
                : null;
            if (!currentOrderCanUseShipmentActions()) {
                showPaymentRequiredForShipment();
                return;
            }
            var ok = confirm("Mốc vận chuyển này sẽ được lưu ngay, độc lập với nút Lưu thay đổi đơn hàng. Tiếp tục?");
            if (!ok) return;
            addShipmentEvent(shipment ? shipment.id : null).catch(function () {});
        });
    }

    editForm.addEventListener("submit", function (e) {
        e.preventDefault();
        var items = collectItemsFromEditor();
        if (!items.length) {
            alert("Cần ít nhất một dòng sản phẩm hợp lệ (chọn sản phẩm, số lượng ≥ 1).");
            return;
        }
        if (!validateShipmentBeforeShipping()) {
            return;
        }
        updateOrder({
            id: Number(orderId.value),
            body: {
                status: status.value,
                notes: notes.value,
                shippingFee: getMoneyFieldValue(shippingFee),
                discountAmount: getMoneyFieldValue(discountAmount),
                phone: (customerPhone.value || "").trim(),
                address: (customerAddress.value || "").trim(),
                items: items
            }
        });
    });

    syncTabStyles();
    populateShipmentTimeSelects();
    loadOrders(0);
})();
