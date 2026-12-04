<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<section class="panel auth-panel" aria-label="Đăng nhập">
    <h2 class="auth-panel__title">Đăng nhập</h2>
    <p class="auth-panel__sub">Đăng nhập tài khoản Ông Duy bếu để đặt món hoặc vào khu vực quản trị.</p>

    <c:if test="${not empty loginSuccess}">
        <div class="alert alert--success" role="status"><c:out value="${loginSuccess}" /></div>
    </c:if>
    <c:if test="${not empty loginError}">
        <div class="alert alert--error" role="alert"><c:out value="${loginError}" /></div>
    </c:if>

    <form class="form-stack" method="post" action="${ctx}/login">
        <c:if test="${not empty next}">
            <input type="hidden" name="next" value="${fn:escapeXml(next)}" />
        </c:if>

        <div class="form-group">
            <label class="form-label" for="login-username">Tên đăng nhập</label>
            <input class="form-control" id="login-username" name="username" type="text"
                   value="${fn:escapeXml(username)}" autocomplete="username" required autofocus />
        </div>

        <div class="form-group">
            <label class="form-label" for="login-password">Mật khẩu</label>
            <input class="form-control" id="login-password" name="password" type="password"
                   autocomplete="current-password" required />
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn--primary" style="width: 100%;">Đăng nhập</button>
        </div>
    </form>

    <div class="auth-switch">
        Chưa có tài khoản? <a href="${ctx}/register">Đăng ký ngay</a>
    </div>
</section>
