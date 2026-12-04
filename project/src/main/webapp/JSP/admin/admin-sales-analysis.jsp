<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Admin - Phân tích bán hàng</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/admin/admin-inventory-overview.css" />
  <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
</head>
<body>
<div class="admin-layout">
  <jsp:include page="_sidebar.jsp">
    <jsp:param name="active" value="inventory-analytics" />
  </jsp:include>

  <section class="main inventory-page">
    <jsp:include page="_topnav.jsp"/>
    <div class="inventory-page__header">
      <div>
        <h1>Phân tích bán hàng</h1>
        <p class="header-sub">Năm ${salesYear} · Dữ liệu thời gian thực</p>
      </div>
      <a href="${pageContext.request.contextPath}/admin/inventory-overview" class="btn btn-light">
        <i class="fa-solid fa-warehouse"></i> Quay về tồn kho
      </a>
    </div>

    <div class="kpi-grid">
      <article class="kpi-card">
        <div class="kpi-card__icon icon-primary"><i class="fa-solid fa-coins"></i></div>
        <div class="kpi-card__content">
          <p>Số hộp đã bán</p>
          <strong><f:formatNumber value="${totalSold}" pattern="#,##0"/></strong>
          <p class="kpi-sub">Năm ${salesYear}</p>
        </div>
      </article>

      <article class="kpi-card">
        <div class="kpi-card__icon icon-indigo"><i class="fa-solid fa-box-open"></i></div>
        <div class="kpi-card__content">
          <p>Giá trị trung bình/đơn</p>
          <strong><f:formatNumber value="${avgValuePerUnit}" pattern="#,##0"/> đ</strong>
          <p class="kpi-sub">Giá trị tồn kho / đơn vị</p>
        </div>
      </article>

      <article class="kpi-card">
        <div class="kpi-card__icon icon-emerald"><i class="fa-solid fa-arrow-trend-up"></i></div>
        <div class="kpi-card__content">
          <p>Tỷ lệ luân chuyển TB</p>
          <strong><f:formatNumber value="${turnoverRatePercent}" pattern="#0.0"/>%</strong>
          <p class="kpi-sub">(tổng bán / tổng tồn)</p>
        </div>
      </article>
    </div>

    <div class="inventory-charts">
      <section class="chart-card">
        <header>
          <div>
            <p>Doanh thu theo thời gian</p>
            <h2>Doanh thu & Số hộp đã bán</h2>
          </div>
        </header>
        <div>
          <canvas id="salesLineChart" height="160"></canvas>
        </div>
      </section>

      <section class="chart-card category-card">
        <header>
          <div>
            <p>Phân bố theo danh mục</p>
            <h2>Theo danh mục</h2>
          </div>
        </header>
        <div class="category-bar-list">
          <c:forEach var="c" items="${stockByCategory}">
            <div class="category-bar-row">
              <div class="category-bar__label">${c.category_name}</div>
              <div class="category-bar__track"><span class="category-bar__fill" style="width:${c.barPercent}%"></span></div>
              <div class="category-bar__value"><f:formatNumber value="${c.total_stock}" pattern="#,##0"/> hộp</div>
            </div>
          </c:forEach>
        </div>
      </section>
    </div>

    <div class="inventory-secondary">
      <section class="panel-card">
        <header>
          <h3>Sản phẩm bán chạy</h3>
          <div>
            <a class="tag ${selectedPeriod==30 ? 'active' : ''}" href="?period=30">30 ngày gần nhất</a>
            <a class="tag ${selectedPeriod==60 ? 'active' : ''}" href="?period=60">60 ngày</a>
            <a class="tag ${selectedPeriod==90 ? 'active' : ''}" href="?period=90">90 ngày</a>
          </div>
        </header>
        <div>
          <table class="table-card">
            <thead>
              <tr>
                <th style="width:48px">#</th>
                <th>Sản phẩm</th>
                <th style="width:120px">Đã bán</th>
                <th style="width:120px">Tồn</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="p" items="${topSelling}" varStatus="s">
                <tr>
                  <td style="text-align:center"><strong>${s.index + 1}</strong></td>
                  <td class="product-column">
                    <strong>${p.product_name}</strong>
                    <div class="table-subline">Đã bán <strong>${p.total_sold}</strong></div>
                  </td>
                  <td style="text-align:right"><f:formatNumber value="${p.total_sold}" pattern="#,##0"/></td>
                  <td style="text-align:right"><f:formatNumber value="${p.total_stock}" pattern="#,##0"/></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </section>

      <section class="panel-card">
        <header>
          <h3>Sản phẩm chậm luân chuyển</h3>
          <span class="tag neutral">60 ngày gần nhất</span>
        </header>
        <div>
          <table class="table-card">
            <thead>
              <tr>
                <th>Sản phẩm</th>
                <th>Tồn</th>
                <th>Đã bán</th>
                <th>Chỉ số</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="s" items="${slowMoving}">
                <tr>
                  <td class="product-column">${s.product_name}</td>
                  <td><f:formatNumber value="${s.total_stock}" pattern="#,##0"/></td>
                  <td><f:formatNumber value="${s.total_sold}" pattern="#,##0"/></td>
                  <td><f:formatNumber value="${s.stock_ratio}" pattern="#0.0"/></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </section>
    </div>

  </section>
</div>

<script>
  // Prepare monthly sold data
  const monthly = ${fn:length(monthlySold) > 0 ? '' : '[]'};
  // We'll build arrays using JSP output
  const soldData = [
    <c:forEach var="v" items="${monthlySold}">${v}<c:if test="${!fn:contains(monthlySold, v) and true}">,</c:if></c:forEach>
  ];

  const ctx = document.getElementById('salesLineChart');
  if (ctx && window.Chart) {
    new Chart(ctx, {
      type: 'line',
      data: {
        labels: ['T1','T2','T3','T4','T5','T6','T7','T8','T9','T10','T11','T12'],
        datasets: [{
          label: 'Số hộp đã bán',
          data: soldData,
          borderColor: '#10b981',
          backgroundColor: 'rgba(16,185,129,0.08)',
          tension: 0.3,
          fill: true
        }]
      },
      options: {responsive:true, maintainAspectRatio:false}
    });
  }
</script>
</body>
</html>
