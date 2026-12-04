<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Admin - Dashboard</title>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/dashboard/admin-dashboard.css" />
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
</head>
<body>
<div class="admin-layout">
  <jsp:include page="_sidebar.jsp">
    <jsp:param name="active" value="dashboard" />
  </jsp:include>

  <section class="main dashboard-page">
    <jsp:include page="_topnav.jsp"/>
    <div class="dashboard-container">

      <!-- Topbar -->
      <header class="topbar">
        <div class="topbar-title">
          <h1>Dashboard Overview</h1>
          <p class="topbar-sub">Chào mừng trở lại. Đây là tình hình hôm nay.</p>
        </div>
      </header>

      <!-- Stat Cards -->
      <div class="stat-grid">
        <div class="stat-card">
          <div class="stat-label">
            <i class="fa-solid fa-cart-shopping" style="color:#ef4444"></i> Tổng doanh thu
          </div>
          <div class="stat-value">
            <f:formatNumber value="${totalRevenue}" pattern="#,##0"/>₫
            <span class="badge ${revenueGrowth >= 0 ? 'badge-green' : 'badge-red'}">
              <c:choose>
                <c:when test="${revenueGrowthNew}">Mới</c:when>
                <c:otherwise>
                  <c:if test="${revenueGrowth > 0}">+</c:if><f:formatNumber value="${revenueGrowth}" pattern="0.0"/>%
                </c:otherwise>
              </c:choose>
            </span>
          </div>
          <div class="stat-sub">So với tháng trước</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">
            <i class="fa-solid fa-users" style="color:#3730a3"></i> Khách hàng hoạt động
          </div>
          <div class="stat-value">
            <c:out value="${activeCustomers}"/>
            <span class="badge ${customerGrowth >= 0 ? 'badge-blue' : 'badge-red'}">
              <c:choose>
                <c:when test="${customerGrowthNew}">Mới</c:when>
                <c:otherwise>
                  <c:if test="${customerGrowth > 0}">+</c:if><f:formatNumber value="${customerGrowth}" pattern="0.0"/>%
                </c:otherwise>
              </c:choose>
            </span>
          </div>
          <div class="stat-sub">Đăng ký mới so với tháng trước</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">
            <i class="fa-solid fa-triangle-exclamation" style="color:#d97706"></i> Cảnh báo tồn kho
          </div>
          <div class="stat-value">
            <c:out value="${lowStockCount}"/>
            <span class="badge badge-yellow">Critical</span>
          </div>
          <div class="stat-sub">Sản phẩm sắp hết hàng</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">
            <i class="fa-solid fa-clock" style="color:#6b7280"></i> Đơn chờ xử lý
          </div>
          <div class="stat-value">
            <c:out value="${pendingOrders}"/>
            <span class="badge badge-red">Pending</span>
          </div>
          <div class="stat-sub">Cần xác nhận</div>
        </div>
      </div>

      <!-- Middle Row: Chart + Top Products -->
      <div class="mid-row">

        <!-- Revenue Chart -->
        <div class="panel chart-panel">
          <div class="panel-header">
            <div>
              <div class="panel-title">Doanh thu theo tháng</div>
              <div class="panel-sub">Tăng trưởng hàng tháng — biểu đồ cột</div>
            </div>
            <div class="filter-tabs">
              <c:forEach var="year" items="${revenueYears}" varStatus="status">
                <button type="button"
                        class="tab ${status.first ? 'active' : ''}"
                        data-testid="dashboard-revenue-year-${year}"
                        onclick="setYear('${year}', this)"><c:out value="${year}"/></button>
              </c:forEach>
            </div>
          </div>
          <div class="chart-legend">
            <div class="legend-item"><span class="legend-dot" style="background:#ef4444"></span> Doanh thu</div>
          </div>
          <div class="chart-wrap">
            <canvas id="revenueChart" role="img" aria-label="Biểu đồ cột doanh thu 12 tháng">Doanh thu các tháng trong năm.</canvas>
          </div>
        </div>

        <!-- Top Products -->
        <div class="panel top-products-panel">
          <div class="panel-header">
            <div>
              <div class="panel-title">Sản phẩm bán chạy</div>
              <div class="panel-sub">Top 5 tháng này</div>
            </div>
            <i class="fa-solid fa-trophy" style="font-size:18px;color:#f59e0b"></i>
          </div>
          <div class="prod-list">
            <c:forEach var="p" items="${topProducts}" varStatus="st">
              <div class="prod-item">
                <div class="prod-rank rank-${st.index + 1}"><c:out value="${st.index + 1}"/></div>
                <c:choose>
                  <c:when test="${not empty p.img}">
                    <c:choose>
                      <c:when test="${fn:startsWith(p.img, 'http://') or fn:startsWith(p.img, 'https://') or fn:startsWith(p.img, 'data:')}">
                        <img src="${p.img}" alt="${p.name}" class="prod-img" />
                      </c:when>
                      <c:when test="${fn:startsWith(p.img, '/')}">
                        <img src="${pageContext.request.contextPath}${p.img}" alt="${p.name}" class="prod-img" />
                      </c:when>
                      <c:otherwise>
                        <img src="${pageContext.request.contextPath}/${p.img}" alt="${p.name}" class="prod-img" />
                      </c:otherwise>
                    </c:choose>
                  </c:when>
                  <c:otherwise>
                    <img src="${pageContext.request.contextPath}/images/logo/logo.png" alt="${p.name}" class="prod-img" />
                  </c:otherwise>
                </c:choose>
                <div class="prod-info">
                  <div class="prod-name"><c:out value="${p.name}"/></div>
                  <div class="prod-sub"><c:out value="${p.category}"/></div>
                </div>
                <div class="prod-right">
                  <div class="prod-price"><f:formatNumber value="${p.price}" pattern="#,##0"/>₫</div>
                  <div class="prod-units"><c:out value="${p.soldCount}"/> đơn</div>
                </div>
              </div>
            </c:forEach>
            <c:if test="${empty topProducts}">
              <p style="text-align:center;color:#9ca3af;padding:20px 0;font-size:14px;">Chưa có dữ liệu.</p>
            </c:if>
          </div>
          <a href="${pageContext.request.contextPath}/admin/products" class="view-all-btn">
            <i class="fa-solid fa-list"></i> Xem tất cả sản phẩm
          </a>
        </div>
      </div>

      <!-- Recent Orders -->
      <div class="panel orders-panel">
        <div class="panel-header">
          <div>
            <div class="panel-title">Đơn hàng gần đây</div>
            <div class="panel-sub">Cập nhật mới nhất</div>
          </div>
          <a href="${pageContext.request.contextPath}/admin/orders" class="view-all-link">
            Xem tất cả <i class="fa-solid fa-arrow-right"></i>
          </a>
        </div>
        <div class="table-wrap">
          <table class="orders-table">
            <thead>
            <tr>
              <th>Mã đơn</th>
              <th>Khách hàng</th>
              <th>Sản phẩm</th>
              <th>Số tiền</th>
              <th>Trạng thái</th>
              <th>Ngày</th>
              <th>Thao tác</th>
            </tr>
            </thead>
            <tbody>
            <c:if test="${empty recentOrders}">
              <tr>
                <td colspan="7" style="text-align:center;padding:24px;color:#6b7280;">Chưa có đơn hàng nào.</td>
              </tr>
            </c:if>
            <c:forEach var="o" items="${recentOrders}">
              <tr>
                <td><span class="order-id"><c:out value="${empty o.orderCode ? o.id : o.orderCode}"/></span></td>
                <td>
                  <div class="cust-cell">
                    <div class="avatar" style="background:${o.avatarBg};color:${o.avatarColor}">
                      <c:out value="${o.initials}"/>
                    </div>
                    <span><c:out value="${o.customerName}"/></span>
                  </div>
                </td>
                <td><c:out value="${o.productSummary}"/></td>
                <td class="price-cell"><f:formatNumber value="${o.totalAmount}" pattern="#,##0"/>₫</td>
                <td>
                  <c:choose>
                    <c:when test="${o.status == 'delivered'}">
                      <span class="status-badge status-paid">Đã giao</span>
                    </c:when>
                    <c:when test="${o.status == 'shipping'}">
                      <span class="status-badge status-shipped">Đang giao</span>
                    </c:when>
                    <c:when test="${o.status == 'confirmed'}">
                      <span class="status-badge status-shipped">Đã xác nhận</span>
                    </c:when>
                    <c:when test="${o.status == 'pending'}">
                      <span class="status-badge status-pending">Chờ xử lý</span>
                    </c:when>
                    <c:when test="${o.status == 'cancelled'}">
                      <span class="status-badge status-cancelled">Đã hủy</span>
                    </c:when>
                    <c:otherwise>
                      <span class="status-badge status-pending"><c:out value="${o.status}"/></span>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td class="date-cell"><f:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy"/></td>
                <td>
                  <a href="${pageContext.request.contextPath}/admin/orders?orderId=${o.id}"
                     class="btn-action btn-view"
                     data-testid="dashboard-recent-order-${o.id}">
                    <i class="fa-solid fa-eye"></i>
                  </a>
                </td>
              </tr>
            </c:forEach>
            </tbody>
          </table>
        </div>
      </div>

    </div>
  </section>
</div>

<script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.js"></script>
<script>
  const revenueByYear = ${revenueByYearJson};
  const defaultRevenueYear = String(${defaultRevenueYear});
  const labels = ['T1','T2','T3','T4','T5','T6','T7','T8','T9','T10','T11','T12'];
  let chart;

  function buildChart(data) {
    if (chart) chart.destroy();
    const values = Array.isArray(data) ? data : new Array(12).fill(0);
    const max = Math.max(...values, 0);
    chart = new Chart(document.getElementById('revenueChart'), {
      type: 'bar',
      data: {
        labels,
        datasets: [
          {
            label: 'Doanh thu',
            data: values,
            backgroundColor: values.map(v => max > 0 && v === max ? '#ef4444' : '#fca5a5'),
            borderRadius: 8,
            borderSkipped: false,
            barPercentage: 0.55,
            categoryPercentage: 0.7
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: {
            backgroundColor: '#1f2937',
            titleColor: '#f9fafb',
            bodyColor: '#d1d5db',
            padding: 10,
            cornerRadius: 10,
            callbacks: {
              label: ctx => ' Doanh thu: ' + new Intl.NumberFormat('vi-VN').format(ctx.parsed.y) + ' ₫'
            }
          }
        },
        scales: {
          x: {
            grid: { display: false },
            border: { display: false },
            ticks: { color: '#9ca3af', font: { size: 11, weight: '600' }, autoSkip: false }
          },
          y: {
            grid: { color: '#f3f4f6' },
            border: { display: false },
            ticks: {
              color: '#9ca3af',
              font: { size: 11 },
              callback: v => new Intl.NumberFormat('vi-VN', { notation: 'compact' }).format(v)
            },
            beginAtZero: true
          }
        }
      }
    });
  }

  function setYear(year, el) {
    document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
    el.classList.add('active');
    buildChart(revenueByYear[year]);
  }

  buildChart(revenueByYear[defaultRevenueYear]);
</script>
</body>
</html>
