<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- CSS dùng chung — load trong <head> của từng trang (không đặt trong header.jsp fragment) --%>
<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/header-footer/header.css"/>
<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/header-footer/footer.css"/>
<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/cart/cart-toast.css"/>
<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/components/loading.css"/>
<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/components/confirm-modal.css"/>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"/>
<script>window.APP_CTX = "${pageContext.request.contextPath}";</script>
<script defer src="${pageContext.request.contextPath}/UTIL/cart-toast.js"></script>
<script defer src="${pageContext.request.contextPath}/UTIL/cart-utils.js"></script>
<script defer src="${pageContext.request.contextPath}/UTIL/confirm-modal.js"></script>
