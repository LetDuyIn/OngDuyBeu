<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<adm:layout title="Giao dịch" active="transactions" section="Quản lý">
    <c:url var="exportUrl" value="/admin/transactions">
        <c:param name="action" value="export" />
        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
        <c:if test="${not empty fromDate}"><c:param name="fromDate" value="${fromDate}" /></c:if>
        <c:if test="${not empty toDate}"><c:param name="toDate" value="${toDate}" /></c:if>
        <c:if test="${not empty userId}"><c:param name="userId" value="${userId}" /></c:if>
    </c:url>

    <div class="page-head">
        <div>
            <h1 class="page-head__title">Lịch sử giao dịch</h1>
            <p class="page-head__sub">Tra cứu danh sách đơn hàng đã đặt theo thời gian, từ khóa hoặc khách hàng (chỉ đọc).</p>
        </div>
        <div class="page-head__actions">
            <a class="btn btn--secondary" href="${fn:escapeXml(exportUrl)}">
                <adm:icon name="download" size="16" />
                <span>Xuất CSV</span>
            </a>
        </div>
    </div>

    <c:if test="${not empty filterError}">
        <div class="alert alert--error" role="alert">
            <adm:icon name="alert-circle" size="18" />
            <div class="alert__body"><c:out value="${filterError}" /></div>
            <button type="button" class="toast__close alert__close" aria-label="Đóng thông báo">
                <adm:icon name="x" size="16" />
            </button>
        </div>
    </c:if>

    <c:if test="${not empty userId}">
        <c:url var="clearUserUrl" value="/admin/transactions">
            <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
            <c:if test="${not empty fromDate}"><c:param name="fromDate" value="${fromDate}" /></c:if>
            <c:if test="${not empty toDate}"><c:param name="toDate" value="${toDate}" /></c:if>
        </c:url>
        <div class="alert alert--info" role="status">
            <adm:icon name="info" size="18" />
            <div class="alert__body">
                Đang lọc giao dịch của người dùng:
                <c:choose>
                    <c:when test="${not empty filterUser}">
                        <strong><c:out value="${filterUser.fullName}" /></strong>
                        (<span class="mono">@<c:out value="${filterUser.username}" /></span> · Mã: <span class="mono"><c:out value="${userId}" /></span>)
                    </c:when>
                    <c:otherwise>
                        Mã <strong class="mono"><c:out value="${userId}" /></strong>
                        <span class="badge badge--danger">Tài khoản không còn tồn tại</span>
                    </c:otherwise>
                </c:choose>
            </div>
            <a class="btn btn--secondary btn--sm" href="${fn:escapeXml(clearUserUrl)}">Bỏ lọc người dùng</a>
        </div>
    </c:if>

    <c:url var="todayPresetUrl" value="/admin/transactions">
        <c:param name="fromDate" value="${presetToday}" />
        <c:param name="toDate" value="${presetToday}" />
        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
        <c:if test="${not empty userId}"><c:param name="userId" value="${userId}" /></c:if>
    </c:url>
    <c:url var="weekPresetUrl" value="/admin/transactions">
        <c:param name="fromDate" value="${presetWeekFrom}" />
        <c:param name="toDate" value="${presetToday}" />
        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
        <c:if test="${not empty userId}"><c:param name="userId" value="${userId}" /></c:if>
    </c:url>
    <c:url var="monthPresetUrl" value="/admin/transactions">
        <c:param name="fromDate" value="${presetMonthFrom}" />
        <c:param name="toDate" value="${presetToday}" />
        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
        <c:if test="${not empty userId}"><c:param name="userId" value="${userId}" /></c:if>
    </c:url>

    <div class="card">
        <div class="card__head">
            <h2 class="card__title">Danh sách đơn hàng</h2>
            <span class="text-muted">Tổng: <strong><c:out value="${pageResult.totalItems}" /></strong> đơn</span>
        </div>

        <form class="toolbar" method="get" action="${ctx}/admin/transactions">
            <c:if test="${not empty userId}">
                <input type="hidden" name="userId" value="${fn:escapeXml(userId)}">
            </c:if>
            <div class="toolbar__filters">
                <div class="preset-group" role="group" aria-label="Chọn nhanh khoảng ngày">
                    <a class="preset-link ${fromDate == presetToday && toDate == presetToday ? 'is-active' : ''}"
                       href="${fn:escapeXml(todayPresetUrl)}">Hôm nay</a>
                    <a class="preset-link ${fromDate == presetWeekFrom && toDate == presetToday ? 'is-active' : ''}"
                       href="${fn:escapeXml(weekPresetUrl)}">7 ngày</a>
                    <a class="preset-link ${fromDate == presetMonthFrom && toDate == presetToday ? 'is-active' : ''}"
                       href="${fn:escapeXml(monthPresetUrl)}">Tháng này</a>
                </div>

                <div class="search-box">
                    <span class="search-box__icon"><adm:icon name="search" size="16" /></span>
                    <label class="visually-hidden" for="filter-q">Tìm kiếm giao dịch</label>
                    <input id="filter-q" class="form-control" type="search" name="q"
                           value="${fn:escapeXml(q)}" placeholder="Mã đơn, họ tên hoặc username...">
                </div>

                <label class="visually-hidden" for="filter-from">Từ ngày</label>
                <input id="filter-from" class="form-control form-control--auto ${fromDateInvalid ? 'is-invalid' : ''}"
                       type="date" name="fromDate" value="${fn:escapeXml(fromDate)}" title="Từ ngày">

                <label class="visually-hidden" for="filter-to">Đến ngày</label>
                <input id="filter-to" class="form-control form-control--auto ${toDateInvalid ? 'is-invalid' : ''}"
                       type="date" name="toDate" value="${fn:escapeXml(toDate)}" title="Đến ngày">

                <button type="submit" class="btn btn--primary btn--sm">Lọc</button>
                <c:if test="${not empty q or not empty fromDate or not empty toDate or not empty userId}">
                    <a class="btn btn--ghost btn--sm" href="${ctx}/admin/transactions">Đặt lại</a>
                </c:if>
            </div>
        </form>

        <c:choose>
            <c:when test="${empty pageResult.items}">
                <div class="card__body">
                    <div class="empty-state">
                        <div class="empty-state__icon"><adm:icon name="receipt" size="22" /></div>
                        <h3 class="empty-state__title">Không có giao dịch nào</h3>
                        <p class="empty-state__text">
                            <c:choose>
                                <c:when test="${not empty filterError}">Vui lòng kiểm tra lại khoảng ngày lọc và thử lại.</c:when>
                                <c:otherwise>Chưa có đơn hàng nào khớp với điều kiện tìm kiếm hiện tại.</c:otherwise>
                            </c:choose>
                        </p>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="card__body card__body--flush">
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th>Mã đơn</th>
                                <th>Người đặt</th>
                                <th>Ngày đặt</th>
                                <th>Địa chỉ giao</th>
                                <th class="cell-num">Tổng tiền</th>
                                <th class="cell-actions">Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="tx" items="${pageResult.items}">
                                <tr>
                                    <td><span class="mono"><strong><c:out value="${tx.id}" /></strong></span></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${tx.userExists}">
                                                <div class="cell-media__info">
                                                    <span class="cell-media__title"><c:out value="${tx.userFullName}" /></span>
                                                    <span class="cell-media__sub mono">@<c:out value="${tx.username}" /></span>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="cell-media__info">
                                                    <span class="mono"><c:out value="${tx.idUser}" /></span>
                                                    <span class="cell-media__sub"><span class="badge badge--danger">Tài khoản không còn tồn tại</span></span>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="nowrap"><adm:date value="${tx.createdAt}" /></td>
                                    <td><c:out value="${tx.address}" /></td>
                                    <td class="cell-num"><strong><adm:money value="${tx.totalAmount}" /></strong></td>
                                    <td class="cell-actions">
                                        <c:url var="detailUrl" value="/admin/transactions">
                                            <c:param name="action" value="detail" />
                                            <c:param name="id" value="${tx.id}" />
                                        </c:url>
                                        <a class="btn btn--secondary btn--sm" href="${fn:escapeXml(detailUrl)}">
                                            <adm:icon name="eye" size="15" />
                                            <span>Chi tiết</span>
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
                <c:if test="${pageResult.totalItems > 0}">
                    <div class="card__footer">
                        <adm:pagination result="${pageResult}" />
                    </div>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>
</adm:layout>
