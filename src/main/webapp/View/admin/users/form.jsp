<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="isEdit" value="${mode == 'edit'}" />
<c:set var="roleDisplay" value="${isAdminRole ? 'Quản trị viên (admin)' : 'Khách hàng (user)'}" />
<c:set var="pageTitle" value="${isEdit ? (isAdminRole ? 'Sửa quản trị viên' : 'Sửa khách hàng') : (isAdminRole ? 'Thêm quản trị viên' : 'Thêm khách hàng')}" />

<adm:layout title="${pageTitle}" active="${activeNav}" section="Tài khoản">
    <div class="page-head">
        <div>
            <h1 class="page-head__title"><c:out value="${pageTitle}" /></h1>
            <p class="page-head__sub">
                <c:choose>
                    <c:when test="${isEdit}">
                        Cập nhật thông tin hồ sơ tài khoản (<c:out value="${roleDisplay}" />). Tên đăng nhập và vai trò không thể thay đổi.
                    </c:when>
                    <c:otherwise>
                        Tạo tài khoản mới với vai trò cố định: <c:out value="${roleDisplay}" />. Mã tài khoản được hệ thống cấp tự động.
                    </c:otherwise>
                </c:choose>
            </p>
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
            <div class="alert__body">Vui lòng kiểm tra lại các trường thông tin được đánh dấu lỗi bên dưới.</div>
        </div>
    </c:if>

    <div class="card">
        <div class="card__head">
            <div>
                <h2 class="card__title">Thông tin tài khoản</h2>
                <p class="card__sub">Các trường có dấu (*) là bắt buộc.</p>
            </div>
        </div>
        <div class="card__body">
            <form class="form" method="post" action="${ctx}${fn:escapeXml(basePath)}" novalidate>
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
                <c:if test="${isEdit}">
                    <input type="hidden" name="id" value="${fn:escapeXml(userBean.id)}">
                </c:if>

                <div class="form-grid">
                    <c:choose>
                        <c:when test="${isEdit}">
                            <div class="form-group">
                                <label class="form-label" for="user-id">Mã tài khoản</label>
                                <input class="form-control mono" id="user-id" type="text"
                                       value="${fn:escapeXml(userBean.id)}" readonly>
                            </div>
                            <div class="form-group">
                                <label class="form-label" for="user-username-ro">Tên đăng nhập</label>
                                <input class="form-control mono" id="user-username-ro" type="text"
                                       value="${fn:escapeXml(userBean.username)}" readonly>
                                <span class="form-hint">Tên đăng nhập là cố định sau khi tạo.</span>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="form-group">
                                <label class="form-label" for="user-username">
                                    Tên đăng nhập <span class="required">*</span>
                                </label>
                                <input class="form-control mono ${not empty errors.username ? 'is-invalid' : ''}"
                                       id="user-username" name="username" type="text" maxlength="50"
                                       autocomplete="off" required
                                       value="${fn:escapeXml(userBean.username)}"
                                       placeholder="Ví dụ: nguyen_van_a">
                                <c:if test="${not empty errors.username}">
                                    <span class="form-error"><c:out value="${errors.username}" /></span>
                                </c:if>
                                <span class="form-hint">3–50 ký tự, chỉ gồm chữ cái, số, dấu gạch dưới (_) hoặc dấu chấm (.).</span>
                            </div>

                            <div class="form-group">
                                <label class="form-label" for="user-role-display">Vai trò</label>
                                <input class="form-control" id="user-role-display" type="text"
                                       value="${fn:escapeXml(roleDisplay)}" readonly>
                                <span class="form-hint">Vai trò được gắn cố định theo mục đang tạo.</span>
                            </div>

                            <div class="form-group">
                                <label class="form-label" for="user-password">
                                    Mật khẩu <span class="required">*</span>
                                </label>
                                <input class="form-control ${not empty errors.password ? 'is-invalid' : ''}"
                                       id="user-password" name="password" type="password" maxlength="50"
                                       autocomplete="new-password" required
                                       placeholder="Từ 6 đến 50 ký tự">
                                <c:if test="${not empty errors.password}">
                                    <span class="form-error"><c:out value="${errors.password}" /></span>
                                </c:if>
                            </div>

                            <div class="form-group">
                                <label class="form-label" for="user-confirm-password">
                                    Nhập lại mật khẩu <span class="required">*</span>
                                </label>
                                <input class="form-control ${not empty errors.confirmPassword ? 'is-invalid' : ''}"
                                       id="user-confirm-password" name="confirmPassword" type="password" maxlength="50"
                                       autocomplete="new-password" required
                                       placeholder="Nhập lại giống mật khẩu trên">
                                <c:if test="${not empty errors.confirmPassword}">
                                    <span class="form-error"><c:out value="${errors.confirmPassword}" /></span>
                                </c:if>
                            </div>
                        </c:otherwise>
                    </c:choose>

                    <div class="form-group">
                        <label class="form-label" for="user-fullname">
                            Họ và tên <span class="required">*</span>
                        </label>
                        <input class="form-control ${not empty errors.fullName ? 'is-invalid' : ''}"
                               id="user-fullname" name="fullName" type="text" maxlength="50" required
                               value="${fn:escapeXml(userBean.fullName)}"
                               placeholder="Ví dụ: Nguyễn Văn An">
                        <c:if test="${not empty errors.fullName}">
                            <span class="form-error"><c:out value="${errors.fullName}" /></span>
                        </c:if>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="user-email">
                            Email <span class="required">*</span>
                        </label>
                        <input class="form-control ${not empty errors.email ? 'is-invalid' : ''}"
                               id="user-email" name="email" type="email" maxlength="50" required
                               value="${fn:escapeXml(userBean.email)}"
                               placeholder="Ví dụ: ten@gmail.com">
                        <c:if test="${not empty errors.email}">
                            <span class="form-error"><c:out value="${errors.email}" /></span>
                        </c:if>
                    </div>

                    <div class="form-group form-group--full">
                        <label class="form-label" for="user-address">
                            Địa chỉ
                            <c:if test="${not isAdminRole}"><span class="required">*</span></c:if>
                        </label>
                        <input class="form-control ${not empty errors.address ? 'is-invalid' : ''}"
                               id="user-address" name="address" type="text" maxlength="50"
                               <c:if test="${not isAdminRole}">required</c:if>
                               value="${fn:escapeXml(userBean.address)}"
                               placeholder="${isAdminRole ? 'Tùy chọn (tối đa 50 ký tự)' : 'Ví dụ: 123 Lê Lợi, Đà Nẵng'}">
                        <c:if test="${not empty errors.address}">
                            <span class="form-error"><c:out value="${errors.address}" /></span>
                        </c:if>
                        <c:if test="${isAdminRole}">
                            <span class="form-hint">Có thể để trống đối với tài khoản quản trị viên (tối đa 50 ký tự).</span>
                        </c:if>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn--primary">
                        <c:out value="${isEdit ? 'Lưu thay đổi' : 'Tạo tài khoản'}" />
                    </button>
                    <a class="btn btn--secondary" href="${ctx}${fn:escapeXml(basePath)}">Hủy</a>
                    <c:if test="${isEdit}">
                        <c:url var="pwdUrl" value="${basePath}">
                            <c:param name="action" value="password" />
                            <c:param name="id" value="${userBean.id}" />
                        </c:url>
                        <a class="btn btn--ghost" href="<c:out value='${pwdUrl}' />">
                            <adm:icon name="key" size="15" />
                            <span>Đổi mật khẩu</span>
                        </a>
                    </c:if>
                </div>
            </form>
        </div>
    </div>
</adm:layout>
