<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>405 - Phương thức không được hỗ trợ · Ông Duy bếu</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/img/favicon.svg">
    <script>(function(){try{var t=localStorage.getItem('odb_admin_theme');if(!t&&window.matchMedia&&window.matchMedia('(prefers-color-scheme: dark)').matches){t='dark';}if(t==='dark'){document.documentElement.setAttribute('data-theme','dark');}}catch(e){}})();</script>
    <link rel="stylesheet" href="${ctx}/assets/css/admin.css">
</head>
<body class="admin-body error-body">
<main class="error-page">
    <img class="error-page__logo" src="${ctx}/assets/img/favicon.svg" alt="Ông Duy bếu" width="52" height="52">
    <p class="error-page__code">405</p>
    <h1 class="error-page__title">Phương thức yêu cầu không được hỗ trợ</h1>
    <p class="error-page__text">Trang này chỉ cho phép xem dữ liệu và không hỗ trợ thao tác gửi biểu mẫu.</p>
    <div class="error-page__actions">
        <a class="btn btn--primary" href="${ctx}/">Về trang chủ</a>
        <c:if test="${not empty sessionScope.user and sessionScope.user.admin}">
            <a class="btn btn--secondary" href="${ctx}/admin">Về trang quản trị</a>
        </c:if>
    </div>
</main>
</body>
</html>
