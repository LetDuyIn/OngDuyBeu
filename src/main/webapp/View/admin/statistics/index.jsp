<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<jsp:useBean id="statNowDate" class="java.util.Date" />
<jsp:useBean id="statWeekAgoDate" class="java.util.Date" />
<c:set target="${statWeekAgoDate}" property="time" value="${statNowDate.time - 6 * 86400000}" />
<fmt:timeZone value="Asia/Ho_Chi_Minh">
    <fmt:formatDate value="${statNowDate}" pattern="yyyy-MM-dd" var="statToday" />
    <fmt:formatDate value="${statWeekAgoDate}" pattern="yyyy-MM-dd" var="statWeekFrom" />
    <fmt:formatDate value="${statNowDate}" pattern="yyyy-MM-01" var="statMonthFrom" />
</fmt:timeZone>

<adm:layout title="Thống kê" active="statistics" section="Quản lý">
    <div class="page-head">
        <div>
            <h1 class="page-head__title">Thống kê bán hàng</h1>
            <p class="page-head__sub">Tổng hợp số lượng bán ra và doanh thu theo từng món (tính theo đơn giá tại thời điểm đặt).</p>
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

    <div class="kpi-grid kpi-grid--3">
        <div class="kpi-card">
            <div class="kpi-card__top">
                <span class="kpi-card__label">Số món có phát sinh bán</span>
                <span class="kpi-card__icon"><adm:icon name="utensils" size="16" /></span>
            </div>
            <div class="kpi-card__value"><c:out value="${fn:length(items)}" /></div>
            <div class="kpi-card__foot">Món khác nhau trong khoảng lọc</div>
        </div>

        <div class="kpi-card">
            <div class="kpi-card__top">
                <span class="kpi-card__label">Tổng số phần đã bán</span>
                <span class="kpi-card__icon"><adm:icon name="bar-chart-2" size="16" /></span>
            </div>
            <div class="kpi-card__value"><c:out value="${totalQuantity}" /></div>
            <div class="kpi-card__foot">Tổng số lượng món trong đơn</div>
        </div>

        <div class="kpi-card">
            <div class="kpi-card__top">
                <span class="kpi-card__label">Tổng doanh thu theo món</span>
                <span class="kpi-card__icon"><adm:icon name="wallet" size="16" /></span>
            </div>
            <div class="kpi-card__value"><adm:money value="${totalRevenue}" /></div>
            <div class="kpi-card__foot">Tính theo giá tại thời điểm đặt</div>
        </div>
    </div>

    <c:url var="statTodayUrl" value="/admin/statistics">
        <c:param name="fromDate" value="${statToday}" />
        <c:param name="toDate" value="${statToday}" />
    </c:url>
    <c:url var="statWeekUrl" value="/admin/statistics">
        <c:param name="fromDate" value="${statWeekFrom}" />
        <c:param name="toDate" value="${statToday}" />
    </c:url>
    <c:url var="statMonthUrl" value="/admin/statistics">
        <c:param name="fromDate" value="${statMonthFrom}" />
        <c:param name="toDate" value="${statToday}" />
    </c:url>

    <section class="card" aria-labelledby="chart-title">
        <div class="card__head">
            <div>
                <h2 class="card__title" id="chart-title">Biểu đồ số lượng bán ra theo món</h2>
                <p class="card__sub">Sắp xếp giảm dần theo số lượng đã bán</p>
            </div>
        </div>

        <form class="toolbar" method="get" action="${ctx}/admin/statistics">
            <div class="toolbar__filters">
                <div class="preset-group" role="group" aria-label="Chọn nhanh khoảng ngày">
                    <a class="preset-link ${fromDate == statToday && toDate == statToday ? 'is-active' : ''}"
                       href="${fn:escapeXml(statTodayUrl)}">Hôm nay</a>
                    <a class="preset-link ${fromDate == statWeekFrom && toDate == statToday ? 'is-active' : ''}"
                       href="${fn:escapeXml(statWeekUrl)}">7 ngày</a>
                    <a class="preset-link ${fromDate == statMonthFrom && toDate == statToday ? 'is-active' : ''}"
                       href="${fn:escapeXml(statMonthUrl)}">Tháng này</a>
                </div>

                <label class="visually-hidden" for="stat-from">Từ ngày</label>
                <input id="stat-from" class="form-control form-control--auto ${fromDateInvalid ? 'is-invalid' : ''}"
                       type="date" name="fromDate" value="${fn:escapeXml(fromDate)}" title="Từ ngày">

                <label class="visually-hidden" for="stat-to">Đến ngày</label>
                <input id="stat-to" class="form-control form-control--auto ${toDateInvalid ? 'is-invalid' : ''}"
                       type="date" name="toDate" value="${fn:escapeXml(toDate)}" title="Đến ngày">

                <button type="submit" class="btn btn--primary btn--sm">Lọc thống kê</button>
                <c:if test="${not empty fromDate or not empty toDate}">
                    <a class="btn btn--ghost btn--sm" href="${ctx}/admin/statistics">Đặt lại</a>
                </c:if>
            </div>
        </form>

        <div class="card__body">
            <c:choose>
                <c:when test="${empty items}">
                    <div class="empty-state">
                        <div class="empty-state__icon"><adm:icon name="bar-chart-2" size="22" /></div>
                        <h3 class="empty-state__title">Chưa có dữ liệu thống kê</h3>
                        <p class="empty-state__text mb-0">
                            <c:choose>
                                <c:when test="${not empty filterError}">Vui lòng kiểm tra lại khoảng ngày lọc và thử lại.</c:when>
                                <c:otherwise>Không có món ăn nào được bán trong khoảng thời gian đã chọn.</c:otherwise>
                            </c:choose>
                        </p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="bar-chart" role="list">
                        <c:forEach var="st" items="${items}">
                            <div class="bar-chart__row" role="listitem">
                                <span class="bar-chart__label" title="<c:out value='${st.displayName}' />">
                                    <c:out value="${st.displayName}" />
                                </span>
                                <div class="bar-chart__track" aria-hidden="true">
                                    <div class="bar-chart__fill" style="width: ${st.quantityPercent}%;"></div>
                                </div>
                                <span class="bar-chart__val"><c:out value="${st.totalQuantity}" /> phần</span>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <c:if test="${not empty items}">
        <section class="card" aria-labelledby="stats-table-title">
            <div class="card__head">
                <h2 class="card__title" id="stats-table-title">Bảng chi tiết số lượng &amp; doanh thu</h2>
            </div>
            <div class="card__body card__body--flush">
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                        <tr>
                            <th class="cell-center">#</th>
                            <th>Mã món</th>
                            <th>Tên món</th>
                            <th>Loại</th>
                            <th class="cell-num">Số đơn</th>
                            <th class="cell-num">Số lượng bán</th>
                            <th class="cell-num">Doanh thu</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="st" items="${items}" varStatus="loop">
                            <tr class="${st.productExists and not st.productAvailable ? 'is-muted' : ''}">
                                <td class="cell-center"><c:out value="${loop.count}" /></td>
                                <td class="mono nowrap"><c:out value="${st.productId}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${st.productExists}">
                                            <strong><c:out value="${st.productName}" /></strong>
                                            <c:if test="${not st.productAvailable}">
                                                <span class="badge badge--muted">Đã ẩn</span>
                                            </c:if>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="mono"><c:out value="${st.productId}" /></span>
                                            <span class="badge badge--danger">Món không còn tồn tại</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><c:out value="${empty st.categories ? '—' : st.categories}" /></td>
                                <td class="cell-num"><c:out value="${st.orderCount}" /></td>
                                <td class="cell-num"><strong><c:out value="${st.totalQuantity}" /></strong></td>
                                <td class="cell-num"><adm:money value="${st.totalRevenue}" /></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                        <tfoot>
                        <tr>
                            <td colspan="5" class="text-right">Tổng cộng</td>
                            <td class="cell-num"><c:out value="${totalQuantity}" /></td>
                            <td class="cell-num"><adm:money value="${totalRevenue}" /></td>
                        </tr>
                        </tfoot>
                    </table>
                </div>
            </div>
        </section>
    </c:if>
</adm:layout>
