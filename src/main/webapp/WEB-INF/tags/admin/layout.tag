<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="Layout khung giao diện v2 cho mọi trang admin" %>
<%@ attribute name="title" required="true" description="Tiêu đề trang" %>
<%@ attribute name="active" required="false" description="Mục menu đang chọn: dashboard | products | transactions | statistics | customers | admins" %>
<%@ attribute name="section" required="false" description="Tên nhóm trên breadcrumb (vd: Quản lý, Tài khoản)" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}" /> · Quản trị Ông Duy bếu</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/img/favicon.svg">
    <%-- Áp theme trước khi vẽ trang để không bị nháy trắng khi đang chọn chế độ tối --%>
    <script>
        (function(){try{var t=localStorage.getItem('odb_admin_theme');if(!t&&window.matchMedia&&window.matchMedia('(prefers-color-scheme: dark)').matches){t='dark';}if(t==='dark'){document.documentElement.setAttribute('data-theme','dark');}}catch(e){}})();
    </script>
    <link rel="stylesheet" href="${ctx}/assets/css/admin.css">
</head>
<body class="admin-body" data-ctx="${fn:escapeXml(ctx)}">
<a class="skip-link" href="#main-content">Bỏ qua, tới nội dung chính</a>

<div class="app-shell" id="app-shell">
    <div class="sidebar-backdrop" id="sidebar-backdrop" aria-hidden="true"></div>

    <aside class="sidebar" id="admin-sidebar" aria-label="Điều hướng quản trị">
        <div class="sidebar__header">
            <a class="brand" href="${ctx}/admin" title="Ông Duy bếu · Quản trị">
                <img class="brand__logo" src="${ctx}/assets/img/favicon.svg" alt="" width="32" height="32">
                <span class="brand__info">
                    <span class="brand__name">Ông Duy bếu</span>
                    <span class="brand__sub">Bảng quản trị</span>
                </span>
            </a>
        </div>

        <nav class="sidebar__nav" aria-label="Menu quản trị chính">
            <a class="nav-link ${active == 'dashboard' ? 'is-active' : ''}" href="${ctx}/admin" title="Tổng quan"
               <c:if test="${active == 'dashboard'}">aria-current="page"</c:if>>
                <adm:icon name="layout-dashboard" size="18" />
                <span class="nav-link__label">Tổng quan</span>
            </a>

            <div class="nav-section">Quản lý</div>
            <a class="nav-link ${active == 'products' ? 'is-active' : ''}" href="${ctx}/admin/products" title="Món ăn"
               <c:if test="${active == 'products'}">aria-current="page"</c:if>>
                <adm:icon name="utensils" size="18" />
                <span class="nav-link__label">Món ăn</span>
            </a>
            <a class="nav-link ${active == 'transactions' ? 'is-active' : ''}" href="${ctx}/admin/transactions" title="Giao dịch"
               <c:if test="${active == 'transactions'}">aria-current="page"</c:if>>
                <adm:icon name="receipt" size="18" />
                <span class="nav-link__label">Giao dịch</span>
            </a>
            <a class="nav-link ${active == 'statistics' ? 'is-active' : ''}" href="${ctx}/admin/statistics" title="Thống kê"
               <c:if test="${active == 'statistics'}">aria-current="page"</c:if>>
                <adm:icon name="bar-chart-2" size="18" />
                <span class="nav-link__label">Thống kê</span>
            </a>

            <div class="nav-section">Tài khoản</div>
            <a class="nav-link ${active == 'customers' ? 'is-active' : ''}" href="${ctx}/admin/customers" title="Khách hàng"
               <c:if test="${active == 'customers'}">aria-current="page"</c:if>>
                <adm:icon name="users" size="18" />
                <span class="nav-link__label">Khách hàng</span>
            </a>
            <a class="nav-link ${active == 'admins' ? 'is-active' : ''}" href="${ctx}/admin/admins" title="Quản trị viên"
               <c:if test="${active == 'admins'}">aria-current="page"</c:if>>
                <adm:icon name="shield" size="18" />
                <span class="nav-link__label">Quản trị viên</span>
            </a>
        </nav>

        <div class="sidebar__footer">
            <span>Ông Duy bếu · Admin v2</span>
        </div>
    </aside>

    <div class="app-main">
        <header class="topbar">
            <div class="topbar__left">
                <button type="button" class="icon-btn icon-btn--bordered" id="sidebar-toggle"
                        aria-controls="admin-sidebar" aria-expanded="true" aria-label="Thu gọn hoặc mở rộng menu">
                    <adm:icon name="panel-left" size="18" />
                </button>
                <nav class="topbar-crumb" aria-label="Đường dẫn">
                    <a href="${ctx}/admin">Quản trị</a>
                    <c:if test="${not empty section}">
                        <span class="topbar-crumb__sep" aria-hidden="true">/</span>
                        <span><c:out value="${section}" /></span>
                    </c:if>
                    <span class="topbar-crumb__sep" aria-hidden="true">/</span>
                    <span class="topbar-crumb__current"><c:out value="${title}" /></span>
                </nav>
            </div>

            <div class="topbar__right">
                <button type="button" class="cmdk-trigger" id="cmdk-trigger" aria-label="Tìm nhanh (Ctrl+K)">
                    <adm:icon name="search" size="15" />
                    <span class="cmdk-trigger__text">Tìm nhanh...</span>
                    <kbd class="kbd">Ctrl K</kbd>
                </button>

                <button type="button" class="icon-btn icon-btn--bordered theme-toggle" id="theme-toggle"
                        aria-label="Chuyển chế độ sáng hoặc tối" aria-pressed="false" title="Chuyển sáng / tối">
                    <adm:icon name="moon" size="17" cssClass="icon-moon" />
                    <adm:icon name="sun" size="17" cssClass="icon-sun" />
                </button>

                <details class="user-menu">
                    <summary aria-label="Tài khoản quản trị">
                        <span class="avatar avatar--sm">
                            <c:out value="${not empty sessionScope.user ? sessionScope.user.initials : 'AD'}" />
                        </span>
                        <span class="user-menu__name">
                            <c:out value="${empty sessionScope.user.fullName ? sessionScope.user.username : sessionScope.user.fullName}" />
                        </span>
                        <adm:icon name="chevron-down" size="14" />
                    </summary>
                    <div class="user-menu__panel">
                        <c:if test="${not empty sessionScope.user}">
                            <div class="user-menu__meta">
                                <span class="user-menu__fullname"><c:out value="${sessionScope.user.fullName}" /></span>
                                <span class="user-menu__handle">@<c:out value="${sessionScope.user.username}" /></span>
                            </div>
                        </c:if>
                        <a class="menu-item" href="${ctx}/">
                            <adm:icon name="home" size="15" />
                            <span>Về trang chủ</span>
                        </a>
                        <div class="action-menu__divider"></div>
                        <c:choose>
                            <c:when test="${devLoginEnabled}">
                                <a class="menu-item menu-item--danger" href="${ctx}/dev-logout">
                                    <adm:icon name="log-out" size="15" />
                                    <span>Đăng xuất</span>
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a class="menu-item menu-item--danger" href="${ctx}/logout">
                                    <adm:icon name="log-out" size="15" />
                                    <span>Đăng xuất</span>
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </details>
            </div>
        </header>

        <main class="app-content" id="main-content" tabindex="-1">
            <jsp:doBody />
        </main>
    </div>
</div>

<%-- Toast thông báo (hiện 1 lần rồi xóa khỏi session; hỗ trợ nút Hoàn tác POST + CSRF) --%>
<c:if test="${not empty sessionScope.adminFlash}">
    <c:set var="flash" value="${sessionScope.adminFlash}" />
    <c:set var="toastIcon" value="${flash.type == 'success' ? 'check-circle' : (flash.type == 'error' ? 'alert-circle' : (flash.type == 'warning' ? 'alert-triangle' : 'info'))}" />
    <div class="toast-stack" aria-live="polite">
        <div class="toast toast--${fn:escapeXml(flash.type)}" role="status">
            <span class="toast__icon"><adm:icon name="${toastIcon}" size="18" /></span>
            <span class="toast__text"><c:out value="${flash.message}" /></span>
            <c:if test="${flash.hasUndo}">
                <form method="post" action="${ctx}${fn:escapeXml(flash.undoPath)}" class="inline-form">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                    <c:forEach var="entry" items="${flash.undoParams}">
                        <input type="hidden" name="${fn:escapeXml(entry.key)}" value="${fn:escapeXml(entry.value)}">
                    </c:forEach>
                    <button type="submit" class="toast__undo">
                        <adm:icon name="rotate-ccw" size="13" />
                        <span><c:out value="${flash.undoLabel}" /></span>
                    </button>
                </form>
            </c:if>
            <button type="button" class="toast__close" aria-label="Đóng thông báo">
                <adm:icon name="x" size="16" />
            </button>
        </div>
    </div>
    <c:remove var="adminFlash" scope="session" />
</c:if>

<%-- Hộp tìm kiếm nhanh toàn cục Ctrl+K --%>
<div class="modal-backdrop cmdk-backdrop" id="cmdk-backdrop" hidden>
    <div class="cmdk" role="dialog" aria-modal="true" aria-label="Tìm kiếm nhanh">
        <div class="cmdk__input-wrap">
            <adm:icon name="search" size="18" />
            <input type="search" class="cmdk__input" id="cmdk-input"
                   placeholder="Tìm món ăn, khách hàng, quản trị viên hoặc mã đơn..." autocomplete="off">
            <kbd class="kbd">ESC</kbd>
        </div>
        <div class="cmdk__results" id="cmdk-results"></div>
    </div>
</div>

<script src="${ctx}/assets/js/admin.js" defer></script>
</body>
</html>
