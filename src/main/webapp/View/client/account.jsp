<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<div class="account-grid">
    <section class="panel" aria-label="Thông tin cá nhân">
        <h2 class="auth-panel__title">Thông tin tài khoản</h2>
        <p class="auth-panel__sub">Cập nhật họ tên, email và địa chỉ giao hàng mặc định của bạn.</p>

        <c:if test="${not empty profileErrors}">
            <div class="alert alert--error" role="alert">
                Vui lòng kiểm tra lại các thông tin bên dưới.
            </div>
        </c:if>

        <form class="form-stack" method="post" action="${ctx}/account" novalidate>
            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}" />
            <input type="hidden" name="action" value="updateProfile" />

            <div class="form-group">
                <label class="form-label" for="acc-username">Tên đăng nhập</label>
                <input class="form-control" id="acc-username" type="text"
                       value="${fn:escapeXml(accountUser.username)}" disabled />
            </div>

            <div class="form-group">
                <label class="form-label" for="acc-fullname">Họ và tên</label>
                <input class="form-control ${not empty profileErrors.fullName ? 'is-invalid' : ''}"
                       id="acc-fullname" name="fullName" type="text" maxlength="50"
                       value="${fn:escapeXml(profileDraft.fullName)}" required />
                <c:if test="${not empty profileErrors.fullName}">
                    <span class="field-error"><c:out value="${profileErrors.fullName}" /></span>
                </c:if>
            </div>

            <div class="form-group">
                <label class="form-label" for="acc-email">Email</label>
                <input class="form-control ${not empty profileErrors.email ? 'is-invalid' : ''}"
                       id="acc-email" name="email" type="email" maxlength="50"
                       value="${fn:escapeXml(profileDraft.email)}" required />
                <c:if test="${not empty profileErrors.email}">
                    <span class="field-error"><c:out value="${profileErrors.email}" /></span>
                </c:if>
            </div>

            <div class="form-group">
                <label class="form-label" for="acc-address">Địa chỉ giao hàng</label>
                <input class="form-control ${not empty profileErrors.address ? 'is-invalid' : ''}"
                       id="acc-address" name="address" type="text" maxlength="50"
                       value="${fn:escapeXml(profileDraft.address)}" required />
                <c:if test="${not empty profileErrors.address}">
                    <span class="field-error"><c:out value="${profileErrors.address}" /></span>
                </c:if>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn--primary">Lưu thay đổi</button>
            </div>
        </form>
    </section>

    <div class="account-side">
        <section class="panel" aria-label="Đổi mật khẩu">
            <h2 class="auth-panel__title">Đổi mật khẩu</h2>
            <p class="auth-panel__sub">Mật khẩu mới cần có độ dài từ 6 đến 50 ký tự.</p>

            <form class="form-stack" method="post" action="${ctx}/account" novalidate>
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}" />
                <input type="hidden" name="action" value="changePassword" />

                <div class="form-group">
                    <label class="form-label" for="pw-current">Mật khẩu hiện tại</label>
                    <input class="form-control ${not empty passwordErrors.currentPassword ? 'is-invalid' : ''}"
                           id="pw-current" name="currentPassword" type="password" maxlength="50"
                           autocomplete="current-password" required />
                    <c:if test="${not empty passwordErrors.currentPassword}">
                        <span class="field-error"><c:out value="${passwordErrors.currentPassword}" /></span>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="pw-new">Mật khẩu mới</label>
                    <input class="form-control ${not empty passwordErrors.newPassword ? 'is-invalid' : ''}"
                           id="pw-new" name="newPassword" type="password" maxlength="50"
                           autocomplete="new-password" required />
                    <c:if test="${not empty passwordErrors.newPassword}">
                        <span class="field-error"><c:out value="${passwordErrors.newPassword}" /></span>
                    </c:if>
                </div>

                <div class="form-group">
                    <label class="form-label" for="pw-confirm">Nhập lại mật khẩu mới</label>
                    <input class="form-control ${not empty passwordErrors.confirmPassword ? 'is-invalid' : ''}"
                           id="pw-confirm" name="confirmPassword" type="password" maxlength="50"
                           autocomplete="new-password" required />
                    <c:if test="${not empty passwordErrors.confirmPassword}">
                        <span class="field-error"><c:out value="${passwordErrors.confirmPassword}" /></span>
                    </c:if>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn--primary">Đổi mật khẩu</button>
                </div>
            </form>
        </section>

        <section class="panel panel--danger" aria-label="Xóa tài khoản">
            <h2 class="auth-panel__title" style="color: #991b1b;">Xóa tài khoản</h2>
            <p class="auth-panel__sub">
                Hành động này sẽ xóa vĩnh viễn tài khoản của bạn khỏi hệ thống và không thể hoàn tác.
            </p>

            <c:if test="${not empty deleteError}">
                <div class="alert alert--error" role="alert"><c:out value="${deleteError}" /></div>
            </c:if>

            <c:choose>
                <c:when test="${txCount > 0}">
                    <div class="alert alert--info" style="margin-bottom: 0;">
                        Tài khoản hiện có <strong>${txCount}</strong> đơn hàng nên không thể xóa vĩnh viễn để bảo toàn lịch sử hóa đơn.
                    </div>
                </c:when>
                <c:otherwise>
                    <form class="form-stack" method="post" action="${ctx}/account"
                          onsubmit="return confirm('Bạn có chắc chắn muốn xóa vĩnh viễn tài khoản này?');">
                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}" />
                        <input type="hidden" name="action" value="deleteAccount" />

                        <div class="form-group">
                            <label class="form-label" for="del-password">Mật khẩu hiện tại</label>
                            <input class="form-control" id="del-password" name="currentPassword"
                                   type="password" maxlength="50" autocomplete="current-password" required />
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="del-confirm">
                                Nhập lại tên đăng nhập (<strong><c:out value="${accountUser.username}" /></strong>) để xác nhận
                            </label>
                            <input class="form-control" id="del-confirm" name="confirmUsername"
                                   type="text" maxlength="50" required />
                        </div>

                        <div class="form-actions">
                            <button type="submit" class="btn btn--danger">Xóa tài khoản vĩnh viễn</button>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</div>
