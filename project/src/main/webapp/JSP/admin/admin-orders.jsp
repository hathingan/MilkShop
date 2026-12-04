<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
language="java" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin - Quản lý đơn hàng</title>
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/admin/admin-orders.css"
    />
    <link
      rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"
    />
  </head>
  <body>
    <div class="admin-layout">
      <jsp:include page="_sidebar.jsp">
        <jsp:param name="active" value="orders" />
      </jsp:include>

      <section class="main">
        <jsp:include page="_topnav.jsp"/>

        <div class="orders-page">
          <nav class="breadcrumbs" aria-label="Breadcrumb">
            <span>Admin</span>
            <span class="breadcrumbs__sep">&gt;</span>
            <span class="breadcrumbs__current">Quản lý đơn hàng</span>
          </nav>

          <div class="orders-page__head">
            <h1 class="orders-page__title">Quản lý đơn hàng</h1>
          </div>

          <div class="orders-status-toolbar-row">
            <div
              class="order-status-tabs"
              role="tablist"
              aria-label="Lọc theo trạng thái"
            >
              <button
                type="button"
                class="order-tab active"
                role="tab"
                aria-selected="true"
                data-status=""
              >
                Tất cả
              </button>
              <button
                type="button"
                class="order-tab"
                role="tab"
                aria-selected="false"
                data-status="pending"
              >
                Chờ xử lý
              </button>
              <button
                type="button"
                class="order-tab"
                role="tab"
                aria-selected="false"
                data-status="confirmed"
              >
                Đã xác nhận
              </button>
              <button
                type="button"
                class="order-tab"
                role="tab"
                aria-selected="false"
                data-status="shipping"
              >
                Đang giao
              </button>
              <button
                type="button"
                class="order-tab"
                role="tab"
                aria-selected="false"
                data-status="delivered"
              >
                Đã giao
              </button>
              <button
                type="button"
                class="order-tab"
                role="tab"
                aria-selected="false"
                data-status="cancelled"
              >
                Đã hủy
              </button>
            </div>
            <div class="orders-page__toolbar">
              <div class="orders-page__search-wrap">
                <label class="visually-hidden" for="keywordInput"
                  >Tìm mã đơn, khách hàng</label
                >
                <input
                  id="keywordInput"
                  class="orders-page__search-input"
                  type="search"
                  placeholder="Tìm mã đơn, khách hàng..."
                  autocomplete="off"
                />
                <button
                  type="button"
                  id="btnSearchOrders"
                  class="orders-page__search-btn"
                  title="Tìm kiếm"
                  aria-label="Tìm kiếm"
                >
                  <i class="fa-solid fa-magnifying-glass"></i>
                </button>
              </div>
              <button
                type="button"
                id="btnReload"
                class="btn btn-outline btn-reload"
              >
                <i class="fa-solid fa-rotate"></i> Tải lại danh sách
              </button>
            </div>
          </div>

          <div class="order-filters-row">
            <div class="date-range-field">
              <span class="date-range-field__label">Khoảng thời gian</span>
              <div class="date-range-field__inputs">
                <input
                  id="dateFrom"
                  type="date"
                  class="input-control"
                  title="Từ ngày"
                />
                <span class="date-range-field__dash">—</span>
                <input
                  id="dateTo"
                  type="date"
                  class="input-control"
                  title="Đến ngày"
                />
              </div>
            </div>
          </div>

          <div class="panel orders-panel">
            <div id="errorBox" class="alert error hidden"></div>
            <div id="successBox" class="alert success hidden"></div>

            <div class="table-wrap">
              <table class="orders-table">
                <thead>
                  <tr>
                    <th>Mã đơn</th>
                    <th>Khách hàng</th>
                    <th>Ngày đặt</th>
                    <th>Tổng tiền</th>
                    <th>Phương thức TT</th>
                    <th>Trạng thái đơn</th>
                    <th>Trạng thái thanh toán</th>
                    <th class="orders-table__col-actions">Thao tác</th>
                  </tr>
                </thead>
                <tbody id="ordersTbody">
                  <tr>
                    <td colspan="8" class="empty">Đang tải dữ liệu...</td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div class="pagination">
              <div class="pagination__left">
                <label for="pageSizeSelect" class="page-size-label"
                  >Hiển thị</label
                >
                <select id="pageSizeSelect" class="page-size-select">
                  <option value="10" selected>10</option>
                  <option value="20">20</option>
                  <option value="50">50</option>
                </select>
                <span class="page-size-suffix">/ trang</span>
              </div>
              <div class="pagination__center">
                <button
                  id="btnPrevPage"
                  class="page-nav-btn"
                  type="button"
                  title="Trang trước"
                  aria-label="Trang trước"
                >
                  <i class="fa-solid fa-chevron-left"></i>
                </button>
                <div
                  id="pageNumbers"
                  class="page-numbers"
                  role="navigation"
                  aria-label="Chọn trang"
                ></div>
                <button
                  id="btnNextPage"
                  class="page-nav-btn"
                  type="button"
                  title="Trang sau"
                  aria-label="Trang sau"
                >
                  <i class="fa-solid fa-chevron-right"></i>
                </button>
              </div>
              <div class="pagination__right">
                <span id="pageInfo" class="page-info">Trang 1 / 1</span>
                <div class="page-go">
                  <input
                    id="pageInput"
                    type="number"
                    min="1"
                    value="1"
                    class="page-input"
                    title="Số trang"
                  />
                  <button id="btnGoPage" class="page-go-btn" type="button">
                    Đi
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>

    <div id="editModal" class="modal hidden">
      <div class="modal-box">
        <div class="modal-header">
          <h3>Cập nhật đơn hàng</h3>
          <button id="btnCloseModal" class="icon-btn" type="button">
            &times;
          </button>
        </div>
        <form id="editForm" class="modal-body modal-form">
          <input id="orderId" type="hidden" />

          <section class="modal-section">
            <h4 class="modal-section-title">Thông tin đơn</h4>
            <div class="modal-two-col">
              <div class="field">
                <label for="orderCode">Mã đơn</label>
                <input
                  id="orderCode"
                  type="text"
                  disabled
                  class="input-muted"
                />
              </div>
              <div class="field field--status-flow">
                <label>Trạng thái đơn</label>
                <input id="status" type="hidden" value="pending" />
                <div class="order-status-flow" data-testid="order-status-flow">
                  <span id="currentStatusLabel" class="order-status-flow__badge pending">Chờ xử lý</span>
                </div>
              </div>
            </div>
          </section>

          <section class="modal-section">
            <h4 class="modal-section-title">Giao hàng &amp; thanh toán</h4>
            <p class="modal-section-hint">Chỉ hiển thị — cập nhật qua luồng đặt hàng / thanh toán của khách.</p>
            <div class="modal-readonly-grid">
              <div id="displayReceiveTypeRow" class="modal-readonly-row">
                <span class="modal-readonly-label">Lựa chọn giao hàng</span>
                <strong id="displayReceiveType" class="modal-readonly-value">—</strong>
              </div>
              <div class="modal-readonly-row">
                <span class="modal-readonly-label">Phương thức giao hàng</span>
                <strong id="displayDeliveryMethod" class="modal-readonly-value">—</strong>
              </div>
              <div class="modal-readonly-row">
                <span class="modal-readonly-label">Phương thức thanh toán</span>
                <strong id="displayPaymentMethod" class="modal-readonly-value">—</strong>
              </div>
            </div>
          </section>

          <section class="modal-section modal-section--totals modal-section--shipment hidden" data-testid="admin-shipment-section">
            <div class="modal-section-head">
              <h4 class="modal-section-title">Theo dõi vận chuyển</h4>
              <button type="button" id="btnSyncGhn" class="btn btn-outline hidden" data-testid="sync-ghn-button">
                Đồng bộ GHN
              </button>
            </div>
            <p class="modal-section-hint">
              Chọn thông tin vận chuyển tại đây, hệ thống sẽ lưu khi bấm Lưu thay đổi đơn hàng.
            </p>
            <div id="shipmentError" class="shipment-alert hidden" data-testid="shipment-error-message"></div>
            <div class="modal-two-col shipment-carrier-row">
              <div class="field">
                <label for="carrierCode">Đối tác vận chuyển</label>
                <select id="carrierCode" data-testid="shipment-carrier-select">
                  <option value="">-- Chọn đối tác --</option>
                  <option value="GHN">GHN</option>
                  <option value="SPX_DEMO">SPX Demo</option>
                  <option value="GHTK_DEMO">GHTK Demo</option>
                  <option value="INTERNAL">Giao hàng nội bộ</option>
                  <option value="PICKUP">Nhận tại siêu thị</option>
                </select>
              </div>
              <div class="field">
                <label for="shipmentEventStatus">Mốc vận chuyển mới</label>
                <select id="shipmentEventStatus" data-testid="shipment-event-status-select">
                  <option value="SHIPPING">Đơn hàng đang được chuẩn bị giao</option>
                  <option value="CARRIER_RECEIVED">Đối tác đã nhận đơn</option>
                  <option value="DELIVERING">Đang giao</option>
                  <option value="DELIVERED">Đã giao</option>
                  <option value="READY_FOR_PICKUP">Sẵn sàng nhận tại siêu thị</option>
                  <option value="PICKED_UP_BY_CUSTOMER">Khách đã nhận hàng</option>
                </select>
              </div>
            </div>
            <div id="shipmentTrackingPanel" class="shipment-panel" data-testid="shipment-tracking-panel">
              <div class="shipment-summary">
                <span id="shipmentCurrentStatus">Chưa có thông tin vận chuyển</span>
                <strong id="shipmentTrackingCode">—</strong>
              </div>
              <ol id="shipmentTimelineList" class="shipment-timeline" data-testid="shipment-timeline-list"></ol>
            </div>
            <div class="shipment-event-form" data-testid="shipment-event-form">
              <div class="field">
                <label for="shipmentEventMessage">Nội dung cập nhật</label>
                <input id="shipmentEventMessage" type="text" placeholder="Ví dụ: Đơn hàng đang được giao" data-testid="shipment-event-message-input" />
              </div>
              <div class="modal-two-col">
                <div class="field">
                  <label for="shipmentEventLocation">Vị trí</label>
                  <input id="shipmentEventLocation" type="text" placeholder="Ví dụ: TP. Hồ Chí Minh" data-testid="shipment-event-location-input" />
                </div>
                <div class="field">
                  <label for="shipmentEventTime">Thời gian</label>
                  <div class="shipment-time-picker" data-testid="shipment-event-time-input">
                    <input
                      id="shipmentEventDate"
                      type="date"
                      aria-label="Ngày cập nhật vận chuyển"
                    />
                    <select id="shipmentEventHour" aria-label="Giờ cập nhật vận chuyển">
                      <option value="">Giờ</option>
                    </select>
                    <span class="shipment-time-picker__sep">:</span>
                    <select id="shipmentEventMinute" aria-label="Phút cập nhật vận chuyển">
                      <option value="">Phút</option>
                    </select>
                  </div>
                  <input id="shipmentEventTime" type="hidden" />
                </div>
              </div>
            </div>
          </section>

          <section class="modal-section">
            <h4 class="modal-section-title">Ghi chú đơn</h4>
            <p class="modal-section-hint">
              Ghi chú nội bộ (khác với SĐT / địa chỉ giao bên dưới).
            </p>
            <div class="field field--flush">
              <textarea
                id="notes"
                rows="3"
                placeholder="Ví dụ: giao buổi sáng, hàng dễ vỡ…"
              ></textarea>
            </div>
          </section>

          <section class="modal-section modal-section--card">
            <div class="modal-section-head">
              <h4 class="modal-section-title">Sản phẩm trong đơn</h4>
              <button type="button" id="btnAddOrderItem" class="btn-add-line">
                + Thêm sản phẩm
              </button>
            </div>
            <p class="modal-section-hint">
              Giá theo bảng giá hiện tại; đổi SP hoặc SL sẽ cập nhật tạm tính.
            </p>
            <div id="orderItemsEditor" class="order-items-editor"></div>
          </section>

          <section class="modal-section">
            <h4 class="modal-section-title">Người nhận &amp; giao hàng</h4>
            <div class="field">
              <label for="customerPhone">Số điện thoại</label>
              <input
                id="customerPhone"
                type="text"
                placeholder="Số điện thoại người nhận"
                inputmode="tel"
              />
            </div>
            <div class="field">
              <label for="customerAddress">Địa chỉ giao hàng</label>
              <textarea
                id="customerAddress"
                rows="3"
                placeholder="Số nhà, đường, phường/xã, quận/huyện…"
              ></textarea>
            </div>
          </section>

          <section class="modal-section modal-section--totals">
            <h4 class="modal-section-title">Thanh toán</h4>
            <div class="totals-grid">
              <div class="field">
                <label for="totalAmount">Tạm tính</label>
                <input
                  id="totalAmount"
                  type="text"
                  inputmode="decimal"
                  readonly
                  title="Tự tính theo sản phẩm"
                  class="input-readonly"
                />
              </div>
              <div class="field">
                <label for="shippingFee">Phí giao hàng</label>
                <input id="shippingFee" type="text" inputmode="decimal" />
              </div>
              <div class="field">
                <label for="discountAmount">Giảm giá</label>
                <input id="discountAmount" type="text" inputmode="decimal" />
              </div>
              <div class="field field-final">
                <label for="finalAmount">Tổng thanh toán</label>
                <input
                  id="finalAmount"
                  type="text"
                  inputmode="decimal"
                  readonly
                  title="Tạm tính + phí ship − giảm giá"
                  class="input-readonly input-final"
                />
              </div>
            </div>
          </section>

          <section class="modal-section modal-section--payment">
            <h4 class="modal-section-title">Trạng thái thanh toán</h4>
            <div class="payment-box" id="paymentBox">
              <div class="payment-box__row">
                <span class="payment-box__label">Trạng thái thanh toán</span>
                <span id="paymentStatusBadge" class="payment-status-badge pending">—</span>
              </div>
              <div class="payment-box__row">
                <span class="payment-box__label">Mã giao dịch</span>
                <strong id="paymentTxnId">—</strong>
              </div>
              <div class="payment-box__row">
                <span class="payment-box__label">Thời điểm thanh toán</span>
                <strong id="paymentPaidAt">—</strong>
              </div>
            </div>
          </section>

          <div class="modal-actions">
            <button type="button" id="btnCancel" class="btn btn-outline">
              Hủy
            </button>
            <button type="submit" class="btn btn-primary">Lưu thay đổi đơn hàng</button>
          </div>
        </form>
      </div>
    </div>

    <script>
      window.adminOrdersContextPath = "${pageContext.request.contextPath}";
    </script>
    <script src="${pageContext.request.contextPath}/UTIL/admin-orders.js?v=20260602-pickup-carrier"></script>
  </body>
</html>
