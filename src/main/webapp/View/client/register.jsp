<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<section class="panel auth-panel" aria-label="Đăng ký">
    <h2 class="auth-panel__title">Đăng ký tài khoản</h2>
    <p class="auth-panel__sub">Tạo tài khoản khách hàng để đặt món nhanh chóng tại Ông Duy bếu.</p>

    <c:if test="${not empty errors}">
        <div class="alert alert--error" role="alert">
            Vui lòng kiểm tra lại các thông tin bên dưới.
        </div>
    </c:if>

    <form class="form-stack" method="post" action="${ctx}/register" novalidate>
        <div class="form-group">
            <label class="form-label" for="reg-username">Tên đăng nhập</label>
            <input class="form-control ${not empty errors.username ? 'is-invalid' : ''}"
                   id="reg-username" name="username" type="text" maxlength="50"
                   value="${fn:escapeXml(draft.username)}" autocomplete="username" required />
            <c:if test="${not empty errors.username}">
                <span class="field-error"><c:out value="${errors.username}" /></span>
            </c:if>
        </div>

        <div class="form-group">
            <label class="form-label" for="reg-fullname">Họ và tên</label>
            <input class="form-control ${not empty errors.fullName ? 'is-invalid' : ''}"
                   id="reg-fullname" name="fullName" type="text" maxlength="50"
                   value="${fn:escapeXml(draft.fullName)}" autocomplete="name" required />
            <c:if test="${not empty errors.fullName}">
                <span class="field-error"><c:out value="${errors.fullName}" /></span>
            </c:if>
        </div>

        <div class="form-group">
            <label class="form-label" for="reg-email">Email</label>
            <input class="form-control ${not empty errors.email ? 'is-invalid' : ''}"
                   id="reg-email" name="email" type="email" maxlength="50"
                   value="${fn:escapeXml(draft.email)}" autocomplete="email" required />
            <c:if test="${not empty errors.email}">
                <span class="field-error"><c:out value="${errors.email}" /></span>
            </c:if>
        </div>

        <div class="form-group">
            <label class="form-label" for="reg-address">Địa chỉ giao hàng</label>
            <input class="form-control ${not empty errors.address ? 'is-invalid' : ''}"
                   id="reg-address" name="address" type="text" maxlength="50"
                   value="${fn:escapeXml(draft.address)}" autocomplete="street-address" required />
            <c:if test="${not empty errors.address}">
                <span class="field-error"><c:out value="${errors.address}" /></span>
            </c:if>
        </div>

        <div class="form-group">
            <label class="form-label" for="reg-password">Mật khẩu</label>
            <input class="form-control ${not empty errors.password ? 'is-invalid' : ''}"
                   id="reg-password" name="password" type="password" maxlength="50"
                   autocomplete="new-password" required />
            <c:if test="${not empty errors.password}">
                <span class="field-error"><c:out value="${errors.password}" /></span>
            </c:if>
        </div>

        <div class="form-group">
            <label class="form-label" for="reg-confirm">Nhập lại mật khẩu</label>
            <input class="form-control ${not empty errors.confirmPassword ? 'is-invalid' : ''}"
                   id="reg-confirm" name="confirmPassword" type="password" maxlength="50"
                   autocomplete="new-password" required />
            <c:if test="${not empty errors.confirmPassword}">
                <span class="field-error"><c:out value="${errors.confirmPassword}" /></span>
            </c:if>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn--primary" style="width: 100%;">Đăng ký</button>
        </div>
    </form>

    <div class="auth-switch">
        Đã có tài khoản? <a href="${ctx}/login">Đăng nhập</a>
    </div>
</section>
