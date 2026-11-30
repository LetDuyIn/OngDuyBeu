<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="target" value="${deleteInfo.user}" />

<adm:layout title="Xóa vĩnh viễn tài khoản" active="${activeNav}" section="Tài khoản">
    <div class="page-head">
        <div>
            <h1 class="page-head__title">Xóa vĩnh viễn tài khoản</h1>
            <p class="page-head__sub">Hành động này sẽ xóa hẳn bản ghi khỏi cơ sở dữ liệu và không thể hoàn tác.</p>
        </div>
        <div class="page-head__actions">
            <a class="btn btn--secondary" href="${ctx}${fn:escapeXml(basePath)}">
                <adm:icon name="arrow-left" size="15" />
                <span>Quay lại danh sách</span>
            </a>
        </div>
    </div>

    <div class="card">
        <div class="card__head">
            <div class="cell-media">
                <span class="avatar ${isAdminRole ? '' : 'avatar--info'}"><c:out value="${target.initials}" /></span>
                <div class="cell-media__info">
                    <span class="cell-media__title"><c:out value="${target.fullName}" /></span>
                    <span class="cell-media__sub mono">
                        <c:out value="${target.id}" /> · @<c:out value="${target.username}" />
                    </span>
                </div>
            </div>
            <span class="badge ${isAdminRole ? 'badge--warning' : 'badge--info'}">
                <c:out value="${isAdminRole ? 'Quản trị viên' : 'Khách hàng'}" />
            </span>
        </div>

        <div class="invoice__meta">
            <div class="meta-item">
                <span class="meta-item__label">Mã tài khoản</span>
                <span class="meta-item__value mono"><c:out value="${target.id}" /></span>
            </div>
            <div class="meta-item">
                <span class="meta-item__label">Tên đăng nhập</span>
                <span class="meta-item__value mono"><c:out value="${target.username}" /></span>
            </div>
            <div class="meta-item">
                <span class="meta-item__label">Email</span>
                <span class="meta-item__value"><c:out value="${empty target.email ? '—' : target.email}" /></span>
            </div>
            <c:if test="${not isAdminRole or deleteInfo.transactionCount > 0}">
                <div class="meta-item">
                    <span class="meta-item__label">Số đơn hàng liên kết</span>
                    <span class="meta-item__value"><c:out value="${deleteInfo.transactionCount}" /></span>
                </div>
            </c:if>
        </div>

        <div class="card__body">
            <c:choose>
                <c:when test="${not deleteInfo.canDelete}">
                    <div class="alert alert--warning mb-4" role="alert">
                        <adm:icon name="alert-triangle" size="18" />
                        <div class="alert__body">
                            <c:out value="${deleteInfo.blockReason}" />
                        </div>
                    </div>

                    <div class="btn-group">
                        <a class="btn btn--secondary" href="${ctx}${fn:escapeXml(basePath)}">
                            <adm:icon name="arrow-left" size="15" />
                            <span>Quay lại danh sách</span>
                        </a>
                        <c:if test="${hasUsersIsActive and target.active and not deleteInfo.self and not deleteInfo.lastActiveAdmin}">
                            <form method="post" action="${ctx}${fn:escapeXml(basePath)}" class="inline-form">
                                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                                <input type="hidden" name="action" value="lock">
                                <input type="hidden" name="id" value="${fn:escapeXml(target.id)}">
                                <button type="submit" class="btn btn--primary">
                                    <adm:icon name="lock" size="15" />
                                    <span>Khóa tài khoản thay thế</span>
                                </button>
                            </form>
                        </c:if>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="alert alert--error mb-4" role="alert">
                        <adm:icon name="alert-triangle" size="18" />
                        <div class="alert__body">
                            Bạn sắp xóa vĩnh viễn tài khoản <strong><c:out value="${target.fullName}" /></strong>
                            (<code class="mono">@<c:out value="${target.username}" /></code>).
                            Dữ liệu sau khi xóa sẽ không thể khôi phục.
                        </div>
                    </div>

                    <form class="form" method="post" action="${ctx}${fn:escapeXml(basePath)}">
                        <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${fn:escapeXml(target.id)}">

                        <div class="form-group">
                            <label class="form-label" for="confirm-username">
                                Nhập chính xác tên đăng nhập
                                <strong class="mono"><c:out value="${target.username}" /></strong>
                                để xác nhận <span class="required">*</span>
                            </label>
                            <input class="form-control mono ${not empty confirmError ? 'is-invalid' : ''}"
                                   id="confirm-username" name="confirmUsername" type="text"
                                   autocomplete="off" required
                                   value="${fn:escapeXml(enteredConfirmUsername)}"
                                   placeholder="${fn:escapeXml(target.username)}">
                            <c:if test="${not empty confirmError}">
                                <span class="form-error"><c:out value="${confirmError}" /></span>
                            </c:if>
                        </div>

                        <div class="form-actions">
                            <button type="submit" class="btn btn--danger">
                                <adm:icon name="trash-2" size="15" />
                                <span>Xóa vĩnh viễn</span>
                            </button>
                            <a class="btn btn--secondary" href="${ctx}${fn:escapeXml(basePath)}">Hủy</a>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</adm:layout>
