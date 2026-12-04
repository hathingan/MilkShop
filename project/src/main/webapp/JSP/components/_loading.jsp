<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
  Reusable loading component.
  Params:
    - id   : (optional) DOM id cho div loading (để JS bật/tắt)
    - text : (optional) nội dung hiển thị, mặc định "Đang tải..."
    - size : (optional) "sm" | "md" | "lg", mặc định "md"
  Ẩn bằng cách thêm class "is-hidden" vào thẻ cha (div#id này).
--%>
<c:set var="__loadingText" value="${empty param.text ? 'Đang tải...' : param.text}"/>
<c:set var="__loadingSize" value="${empty param.size ? 'md' : param.size}"/>
<div <c:if test="${not empty param.id}">id="${param.id}"</c:if>
     class="app-loading app-loading--${__loadingSize}">
    <span class="app-loading__spinner" aria-hidden="true"></span>
    <span class="app-loading__text">${__loadingText}</span>
</div>
