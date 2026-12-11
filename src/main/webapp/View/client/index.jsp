<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title><c:out value="${empty pageTitle ? 'Trang chủ' : pageTitle}" /> · Ông Duy bếu</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/img/favicon.svg" />
    <link rel="stylesheet" href="${ctx}/assets/css/client.css" />
</head>
<body>
<div class="column-container">
    <header class="header-container">
        <div class="img-box">
            <a href="${ctx}/home?page=menu" title="Ông Duy bếu">
                <img src="${ctx}/assets/img/logo.png" alt="Logo Ông Duy bếu"
                     onerror="this.onerror=null;this.src='${ctx}/assets/img/favicon.svg';" />
            </a>
        </div>

        <h1>Ông Duy bếu</h1>

        <div class="auth-box">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <span class="user-greeting">
                        Xin chào, <strong><c:out value="${empty sessionScope.user.fullName ? sessionScope.user.username : sessionScope.user.fullName}" /></strong>
                    </span>
                    <c:if test="${sessionScope.user.admin}">
                        <span class="role-badge">Admin</span>
                    </c:if>
                    <a class="btn btn--secondary" href="${ctx}/account">Tài khoản</a>
                    <a class="btn btn--secondary" href="${ctx}/logout">Đăng xuất</a>
                </c:when>
                <c:otherwise>
                    <a class="btn ${page == 'login' ? 'btn--primary' : 'btn--secondary'}"
                       href="${ctx}/login">Đăng nhập</a>
                    <a class="btn ${page == 'register' ? 'btn--primary' : 'btn--secondary'}"
                       href="${ctx}/register">Đăng ký</a>
                </c:otherwise>
            </c:choose>
        </div>
    </header>

    <nav class="nav-bar" aria-label="Điều hướng chính">
        <a class="nav-btn ${page == 'menu' ? 'is-active' : ''}" href="${ctx}/home?page=menu">Thực đơn</a>
        <a class="nav-btn ${page == 'about' ? 'is-active' : ''}" href="${ctx}/home?page=about">Về chúng tôi</a>

        <c:if test="${not empty sessionScope.user}">
            <a class="nav-btn ${page == 'orders' ? 'is-active' : ''}" href="${ctx}/home?page=orders">Đơn hàng của tôi</a>
            <a class="nav-btn ${page == 'account' ? 'is-active' : ''}" href="${ctx}/account">Tài khoản</a>
        </c:if>

        <c:if test="${not empty sessionScope.cart and not empty sessionScope.cart.items}">
            <a class="nav-btn ${page == 'checkout' ? 'is-active' : ''}" href="${ctx}/checkout">
                Giỏ hàng (${sessionScope.cart.totalQuantity})
            </a>
        </c:if>

        <c:if test="${not empty sessionScope.user and sessionScope.user.admin}">
            <a class="nav-btn nav-btn--admin" href="${ctx}/admin">Trang quản trị</a>
        </c:if>
    </nav>

    <main class="main-display">
        <c:if test="${not empty flashSuccess}">
            <div class="alert alert--success" role="status"><c:out value="${flashSuccess}" /></div>
        </c:if>
        <c:if test="${not empty flashError}">
            <div class="alert alert--error" role="alert"><c:out value="${flashError}" /></div>
        </c:if>

        <c:choose>
            <c:when test="${page == 'login'}">
                <jsp:include page="/View/client/login.jsp" />
            </c:when>
            <c:when test="${page == 'register'}">
                <jsp:include page="/View/client/register.jsp" />
            </c:when>
            <c:when test="${page == 'orders'}">
                <jsp:include page="/View/client/orders.jsp" />
            </c:when>
            <c:when test="${page == 'checkout'}">
                <jsp:include page="/View/client/checkout.jsp" />
            </c:when>
            <c:when test="${page == 'account'}">
                <jsp:include page="/View/client/account.jsp" />
            </c:when>
            <c:when test="${page == 'about'}">
                <jsp:include page="/View/client/about.jsp" />
            </c:when>
            <c:otherwise>
                <jsp:include page="/View/client/menu.jsp" />
            </c:otherwise>
        </c:choose>
    </main>
</div>
</body>
</html>
