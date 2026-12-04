<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Đặt hàng thành công</title>
    <jsp:include page="../header-footer/head-assets.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/order/order-success.css"/>
</head>
<body>
<jsp:include page="../header-footer/header.jsp"/>

<main class="wrap">
    <div class="card">
        <div class="hero">
            <div class="check-wrap">
                <i class="fa-solid fa-check"></i>
            </div>
            <h1>Đặt hàng thành công!</h1>
            <p class="sub">Cảm ơn bạn đã mua sắm tại Suabottot. Đơn hàng của bạn đã được tạo.</p>
        </div>

        <div class="bd">
            <c:set var="displayCode" value=""/>
            <c:if test="${not empty orderCode}">
                <c:set var="displayCode" value="${orderCode}"/>
            </c:if>
            <c:if test="${empty orderCode and not empty orderId}">
                <c:set var="displayCode" value="#${orderId}"/>
            </c:if>

            <c:if test="${not empty displayCode}">
                <div class="order-code-box">
                    <div>
                        <div class="label">Mã đơn hàng</div>
                        <div class="code" id="orderCodeText">${displayCode}</div>
                    </div>
                    <button type="button" class="copy-btn" id="copyOrderCodeBtn" data-code="${displayCode}">
                        <i class="fa-regular fa-copy"></i>
                        <span>Sao chép</span>
                    </button>
                </div>
            </c:if>

            <div class="info-note">
                <i class="fa-solid fa-circle-info"></i>
                <div>
                    Chúng tôi sẽ xử lý đơn hàng và liên hệ với bạn sớm nhất. Bạn có thể theo dõi trạng thái đơn hàng
                    trong mục <strong>Lịch sử đơn hàng</strong>.
                </div>
            </div>

            <div class="btns">
                <c:if test="${not empty orderId}">
                    <a class="btn primary" href="${pageContext.request.contextPath}/chi-tiet-don-hang?orderId=${orderId}">
                        <i class="fa-solid fa-file-lines"></i> Xem chi tiết đơn
                    </a>
                </c:if>
                <a class="btn" href="${pageContext.request.contextPath}/ca-nhan/lich-su-don-hang">
                    <i class="fa-solid fa-clock-rotate-left"></i> Lịch sử đơn hàng
                </a>
                <a class="btn" href="${pageContext.request.contextPath}/trang-chu">
                    <i class="fa-solid fa-bag-shopping"></i> Tiếp tục mua sắm
                </a>
            </div>
        </div>
    </div>
</main>

<script>
    (function () {
        var btn = document.getElementById('copyOrderCodeBtn');
        if (!btn) return;
        btn.addEventListener('click', function () {
            var code = btn.getAttribute('data-code') || '';
            var done = function () {
                btn.classList.add('copied');
                var label = btn.querySelector('span');
                var icon = btn.querySelector('i');
                var oldLabel = label ? label.textContent : '';
                var oldIcon = icon ? icon.className : '';
                if (label) label.textContent = 'Đã sao chép';
                if (icon) icon.className = 'fa-solid fa-check';
                setTimeout(function () {
                    btn.classList.remove('copied');
                    if (label) label.textContent = oldLabel;
                    if (icon) icon.className = oldIcon;
                }, 1500);
            };
            if (navigator.clipboard && navigator.clipboard.writeText) {
                navigator.clipboard.writeText(code).then(done).catch(function () {
                    var ta = document.createElement('textarea');
                    ta.value = code; document.body.appendChild(ta); ta.select();
                    try { document.execCommand('copy'); } catch (e) {}
                    document.body.removeChild(ta);
                    done();
                });
            } else {
                var ta = document.createElement('textarea');
                ta.value = code; document.body.appendChild(ta); ta.select();
                try { document.execCommand('copy'); } catch (e) {}
                document.body.removeChild(ta);
                done();
            }
        });
    })();
</script>

<jsp:include page="../header-footer/footer.jsp"/>
</body>
</html>
