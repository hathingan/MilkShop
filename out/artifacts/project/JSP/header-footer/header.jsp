<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- Fragment: chỉ phần header — không bọc <!DOCTYPE>/<html>/<head>/<body> để tránh phá cấu trúc trang cha --%>
<%-- Tính tổng số lượng sản phẩm trong giỏ (session.cart: Map<Integer, CartItem>) --%>
<c:set var="__headerCartTotal" value="0"/>
<c:if test="${not empty sessionScope.cart}">
    <c:forEach var="__ci" items="${sessionScope.cart}">
        <c:if test="${not empty __ci.value}">
            <c:set var="__headerCartTotal" value="${__headerCartTotal + __ci.value.quantity}"/>
        </c:if>
    </c:forEach>
</c:if>
<header>
    <div id="header" class="container">
        <div class="header">
            <div class="header-logo">
                <a href="${pageContext.request.contextPath}/trang-chu"
                ><img src="${pageContext.request.contextPath}/images/logo/logo.png" alt="" /></a>
            </div>
            <div class="header-search">
                <form class="header-search-form" action="${pageContext.request.contextPath}/san-pham" method="get" autocomplete="off">
                    <div class="header-search-field">
                        <input
                                id="headerSearchInput"
                                type="text"
                                class="custom-input"
                                placeholder="Tìm sản phẩm..."
                                name="q"
                                value="${param.q}"
                        />
                        <ul id="headerSearchSuggest" class="header-search-suggest" hidden></ul>
                    </div>
                    <button type="submit" class="search-btn" aria-label="Tìm kiếm">
                        <i class="fa-solid fa-magnifying-glass"></i>
                    </button>
                </form>
            </div>

            <div class="right">
                <ul>

                    <li>
                        <a href="${pageContext.request.contextPath}/trang-chu"><i class="fa-solid fa-house"></i> Trang chủ</a>
                    </li>


                    <li>
                        <a class="header-cart-link" href="${pageContext.request.contextPath}/gio-hang">
                            <i class="fa-solid fa-cart-shopping"></i> Giỏ hàng
                            <span id="cart-count"
                                  class="cart-badge${__headerCartTotal > 0 ? ' is-visible' : ''}"
                                  data-cart-count
                                  aria-label="Số sản phẩm trong giỏ">
                                <c:out value="${__headerCartTotal > 99 ? '99+' : __headerCartTotal}"/>
                            </span>
                        </a>
                    </li>
                    <li>
                        <c:choose>
                            <c:when test="${not empty sessionScope.user or not empty sessionScope.user_google or not empty sessionScope.auth}">
                                <a href="${pageContext.request.contextPath}/ca-nhan/thong-tin-ca-nhan"><i class="fa-solid fa-user"></i> Tài khoản</a>

                                <c:if test="${not empty sessionScope.user}">
                                    <c:if test="${not empty sessionScope.user.phone}">
                                        <span style="display:none">${sessionScope.user.phone}</span>
                                    </c:if>
                                </c:if>

                                <c:if test="${not empty sessionScope.user_google}">
                                    <c:if test="${not empty sessionScope.user_google.email}">
                                        <span style="display:none">${sessionScope.user_google.email}</span>
                                    </c:if>
                                </c:if>

                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/JSP/auth/login.jsp">
                                    <i class="fa-solid fa-user"></i> Đăng nhập
                                </a>
                            </c:otherwise>
                        </c:choose>

                    </li>
                </ul>
            </div>
        </div>
<script>
    window.APP_CTX = "${pageContext.request.contextPath}";

    (function initHeaderSearchSuggest() {
        var form = document.querySelector('.header-search-form');
        var input = document.getElementById('headerSearchInput');
        var suggestBox = document.getElementById('headerSearchSuggest');
        if (!form || !input || !suggestBox) return;

        var debounceTimer = null;
        var latestRequestId = 0;

        function formatPrice(value) {
            var number = Number(value || 0);
            return number.toLocaleString('vi-VN') + '₫';
        }

        function escapeHtml(value) {
            return String(value || '')
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#39;');
        }

        function hideSuggest() {
            suggestBox.hidden = true;
            suggestBox.innerHTML = '';
        }

        function showSuggest(items, keyword) {
            if (!Array.isArray(items) || items.length === 0) {
                suggestBox.innerHTML = '<li class="header-search-empty">Không có sản phẩm phù hợp</li>';
                suggestBox.hidden = false;
                return;
            }

            var html = items.map(function (item) {
                var slug = item.slug ? String(item.slug) : '';
                var name = escapeHtml(item.name ? String(item.name) : '');
                var brand = escapeHtml(item.brand ? String(item.brand) : 'Chưa có thương hiệu');
                var img = escapeHtml(item.img ? String(item.img) : '');
                return '' +
                    '<li>' +
                        '<a class="header-search-item" href="' + window.APP_CTX + '/san-pham-chi-tiet/' + encodeURIComponent(slug) + '">' +
                            '<img src="' + img + '" alt="' + name + '">' +
                            '<span class="header-search-item-main">' +
                                '<span class="header-search-item-name">' + name + '</span>' +
                                '<span class="header-search-item-meta">' + brand + ' • ' + formatPrice(item.price) + '</span>' +
                            '</span>' +
                        '</a>' +
                    '</li>';
            }).join('');

            html += '<li><a class="header-search-view-all" href="' + window.APP_CTX + '/san-pham?q=' + encodeURIComponent(keyword) + '">Xem tất cả kết quả</a></li>';
            suggestBox.innerHTML = html;
            suggestBox.hidden = false;
        }

        function fetchSuggest(keyword) {
            latestRequestId += 1;
            var requestId = latestRequestId;
            fetch(window.APP_CTX + '/goi-y-tim-kiem?q=' + encodeURIComponent(keyword), {
                headers: { 'X-Requested-With': 'XMLHttpRequest' }
            })
                .then(function (res) { return res.ok ? res.json() : []; })
                .then(function (items) {
                    if (requestId !== latestRequestId) return;
                    showSuggest(items, keyword);
                })
                .catch(function () {
                    if (requestId !== latestRequestId) return;
                    hideSuggest();
                });
        }

        input.addEventListener('input', function () {
            var keyword = (input.value || '').trim();
            if (debounceTimer) clearTimeout(debounceTimer);
            if (keyword.length < 2) {
                hideSuggest();
                return;
            }
            debounceTimer = setTimeout(function () {
                fetchSuggest(keyword);
            }, 220);
        });

        input.addEventListener('focus', function () {
            var keyword = (input.value || '').trim();
            if (keyword.length >= 2 && suggestBox.innerHTML.trim()) {
                suggestBox.hidden = false;
            }
        });

        document.addEventListener('click', function (event) {
            if (!form.contains(event.target)) {
                hideSuggest();
            }
        });

        form.addEventListener('submit', function () {
            hideSuggest();
        });
    })();
</script>
    </div>
</header>
