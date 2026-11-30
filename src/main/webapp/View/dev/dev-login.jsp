<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<%-- TRANG ĐĂNG NHẬP GIẢ LẬP - CHỈ ĐỂ TEST. TODO: XÓA khi tích hợp đăng nhập thật --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng nhập thử (DEV) · Ông Duy bếu</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/img/favicon.svg">
    <script>(function(){try{var t=localStorage.getItem('odb_admin_theme');if(!t&&window.matchMedia&&window.matchMedia('(prefers-color-scheme: dark)').matches){t='dark';}if(t==='dark'){document.documentElement.setAttribute('data-theme','dark');}}catch(e){}})();</script>
    <link rel="stylesheet" href="${ctx}/assets/css/admin.css">
</head>
<body class="admin-body error-body">
<main class="error-page">
    <img class="error-page__logo" src="${ctx}/assets/img/favicon.svg" alt="Ông Duy bếu" width="52" height="52">
    <p class="badge badge--warning badge--plain">CHẾ ĐỘ DEV</p>
    <h1 class="error-page__title">Đăng nhập thử khu vực quản trị</h1>
    <p class="error-page__text">Trang này chỉ phục vụ kiểm thử độc lập và sẽ bị gỡ bỏ khi tích hợp đăng nhập thật.</p>
    <c:if test="${not empty error}">
        <div class="alert alert--error text-left" role="alert">
            <adm:icon name="alert-circle" size="18" />
            <div class="alert__body"><c:out value="${error}" /></div>
        </div>
    </c:if>
    <div class="error-page__actions">
        <c:url var="asAdmin" value="/dev-login"><c:param name="as" value="admin" /><c:if test="${not empty next}"><c:param name="next" value="${next}" /></c:if></c:url>
        <c:url var="asUser" value="/dev-login"><c:param name="as" value="user" /><c:if test="${not empty next}"><c:param name="next" value="${next}" /></c:if></c:url>
        <a class="btn btn--primary" href="<c:out value='${asAdmin}'/>">
            <adm:icon name="shield" size="16" /><span>Vào với vai trò Quản trị viên</span>
        </a>
        <a class="btn btn--secondary" href="<c:out value='${asUser}'/>">
            <adm:icon name="users" size="16" /><span>Vào với vai trò Khách hàng</span>
        </a>
    </div>
</main>
</body>
</html>
