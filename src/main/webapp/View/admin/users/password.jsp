<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<adm:layout title="Đổi mật khẩu" active="${activeNav}" section="Tài khoản">
    <div class="page-head">
        <div>
            <h1 class="page-head__title">Đổi mật khẩu</h1>
            <p class="page-head__sub">Đặt lại mật khẩu mới cho tài khoản mà không hiển thị mật khẩu cũ.</p>
        </div>
        <div class="page-head__actions">
            <a class="btn btn--secondary" href="${ctx}${fn:escapeXml(basePath)}">
                <adm:icon name="arrow-left" size="15" />
                <span>Quay lại danh sách</span>
            </a>
        </div>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert--error" role="alert">
            <adm:icon name="alert-circle" size="18" />
            <div class="alert__body">Vui lòng kiểm tra lại mật khẩu vừa nhập bên dưới.</div>
        </div>
    </c:if>

    <div class="card">
        <div class="card__head">
            <div class="cell-media">
                <span class="avatar ${isAdminRole ? '' : 'avatar--info'}"><c:out value="${targetUser.initials}" /></span>
                <div class="cell-media__info">
                    <span class="cell-media__title"><c:out value="${targetUser.fullName}" /></span>
                    <span class="cell-media__sub mono">
                        <c:out value="${targetUser.id}" /> · @<c:out value="${targetUser.username}" />
                    </span>
                </div>
            </div>
            <button type="button" class="btn btn--secondary btn--sm" data-gen-password>
                <adm:icon name="refresh-cw" size="15" />
                <span>Tạo mật khẩu ngẫu nhiên</span>
            </button>
        </div>

        <div class="card__body">
            <div id="generated-password-preview" class="alert alert--info" hidden>
                <adm:icon name="info" size="18" />
                <div class="alert__body">
                    Mật khẩu vừa tạo (chỉ hiển thị một lần, hãy sao chép trước khi lưu):
                    <strong class="mono"><code></code></strong>
                </div>
            </div>

            <form class="form" method="post" action="${ctx}${fn:escapeXml(basePath)}" novalidate>
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                <input type="hidden" name="action" value="password">
                <input type="hidden" name="id" value="${fn:escapeXml(targetUser.id)}">

                <div class="form-grid">
                    <div class="form-group">
                        <label class="form-label" for="new-password">
                            Mật khẩu mới <span class="required">*</span>
                        </label>
                        <input class="form-control ${not empty errors.newPassword ? 'is-invalid' : ''}"
                               id="new-password" name="newPassword" type="password" maxlength="50"
                               autocomplete="new-password" required
                               placeholder="Từ 6 đến 50 ký tự">
                        <c:if test="${not empty errors.newPassword}">
                            <span class="form-error"><c:out value="${errors.newPassword}" /></span>
                        </c:if>
                        <span class="form-hint">Độ dài từ 6 đến 50 ký tự.</span>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="confirm-password">
                            Nhập lại mật khẩu mới <span class="required">*</span>
                        </label>
                        <input class="form-control ${not empty errors.confirmPassword ? 'is-invalid' : ''}"
                               id="confirm-password" name="confirmPassword" type="password" maxlength="50"
                               autocomplete="new-password" required
                               placeholder="Nhập lại giống mật khẩu mới">
                        <c:if test="${not empty errors.confirmPassword}">
                            <span class="form-error"><c:out value="${errors.confirmPassword}" /></span>
                        </c:if>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn--primary">
                        <adm:icon name="key" size="15" />
                        <span>Cập nhật mật khẩu</span>
                    </button>
                    <a class="btn btn--secondary" href="${ctx}${fn:escapeXml(basePath)}">Hủy</a>
                </div>
            </form>
        </div>
    </div>
</adm:layout>
