<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<adm:layout title="Tổng quan" active="dashboard">
    <div class="page-head">
        <div>
            <h2 class="page-head__title">Tổng quan quán ăn</h2>
            <p class="page-head__sub">Theo dõi nhanh thực đơn, người dùng, doanh thu và tình hình đơn hàng của Ông Duy bếu.</p>
        </div>
        <div class="page-head__actions">
            <a class="btn btn--secondary" href="${ctx}/admin/statistics">
                <adm:icon name="bar-chart-2" size="16" />
                <span>Xem thống kê</span>
            </a>
            <a class="btn btn--primary" href="${ctx}/admin/products?action=create">
                <adm:icon name="plus" size="16" />
                <span>Thêm món mới</span>
            </a>
        </div>
    </div>

    <%-- 6 thẻ KPI gọn (không viền màu trái, dùng SVG icon đồng bộ) --%>
    <section aria-label="Chỉ số thống kê nhanh">
        <div class="kpi-grid">
            <a class="kpi-card" href="${ctx}/admin/products?status=available">
                <div class="kpi-card__top">
                    <span class="kpi-card__label">Món đang bán</span>
                    <span class="kpi-card__icon"><adm:icon name="utensils" size="16" /></span>
                </div>
                <div class="kpi-card__value"><c:out value="${stats.availableProducts}" /></div>
                <div class="kpi-card__foot">Đang hiển thị trên thực đơn</div>
            </a>

            <a class="kpi-card" href="${ctx}/admin/products?status=hidden">
                <div class="kpi-card__top">
                    <span class="kpi-card__label">Món đã ẩn</span>
                    <span class="kpi-card__icon"><adm:icon name="eye-off" size="16" /></span>
                </div>
                <div class="kpi-card__value"><c:out value="${stats.hiddenProducts}" /></div>
                <div class="kpi-card__foot">Tạm ngưng phục vụ</div>
            </a>

            <a class="kpi-card" href="${ctx}/admin/customers">
                <div class="kpi-card__top">
                    <span class="kpi-card__label">Khách hàng</span>
                    <span class="kpi-card__icon"><adm:icon name="users" size="16" /></span>
                </div>
                <div class="kpi-card__value"><c:out value="${stats.customerCount}" /></div>
                <div class="kpi-card__foot">Tài khoản thành viên</div>
            </a>

            <a class="kpi-card" href="${ctx}/admin/admins">
                <div class="kpi-card__top">
                    <span class="kpi-card__label">Quản trị viên</span>
                    <span class="kpi-card__icon"><adm:icon name="shield" size="16" /></span>
                </div>
                <div class="kpi-card__value"><c:out value="${stats.adminCount}" /></div>
                <div class="kpi-card__foot">Tài khoản điều hành</div>
            </a>

            <a class="kpi-card" href="${ctx}/admin/transactions">
                <div class="kpi-card__top">
                    <span class="kpi-card__label">Tổng đơn hàng</span>
                    <span class="kpi-card__icon"><adm:icon name="receipt" size="16" /></span>
                </div>
                <div class="kpi-card__value"><c:out value="${stats.transactionCount}" /></div>
                <div class="kpi-card__foot">
                    <span class="delta delta--${fn:escapeXml(stats.ordersDeltaDirection)}"><c:out value="${stats.ordersDeltaLabel}" /></span>
                    <span><c:out value="${stats.currentPeriodOrders}" /> đơn / <c:out value="${range}" /> ngày</span>
                </div>
            </a>

            <a class="kpi-card" href="${ctx}/admin/transactions">
                <div class="kpi-card__top">
                    <span class="kpi-card__label">Tổng doanh thu</span>
                    <span class="kpi-card__icon"><adm:icon name="wallet" size="16" /></span>
                </div>
                <div class="kpi-card__value"><adm:money value="${stats.totalRevenue}" /></div>
                <div class="kpi-card__foot">
                    <span class="delta delta--${fn:escapeXml(stats.revenueDeltaDirection)}"><c:out value="${stats.revenueDeltaLabel}" /></span>
                    <span><adm:money value="${stats.currentPeriodRevenue}" /> / <c:out value="${range}" /> ngày</span>
                </div>
            </a>
        </div>
    </section>

    <%-- Biểu đồ doanh thu theo ngày vẽ bằng SVG sinh phía server --%>
    <section class="card" aria-labelledby="revenue-chart-title">
        <div class="card__head">
            <div>
                <h3 class="card__title" id="revenue-chart-title">Doanh thu <c:out value="${range}" /> ngày gần đây</h3>
                <p class="card__sub">
                    <c:out value="${stats.periodStartLabel}" /> – <c:out value="${stats.periodEndLabel}" />
                    · <c:out value="${stats.currentPeriodOrders}" /> đơn
                    · <adm:money value="${stats.currentPeriodRevenue}" />
                </p>
            </div>
            <div class="preset-group" role="group" aria-label="Chọn khoảng thời gian biểu đồ">
                <a class="preset-link ${range == 7 ? 'is-active' : ''}" href="${ctx}/admin?range=7">7 ngày</a>
                <a class="preset-link ${range == 30 ? 'is-active' : ''}" href="${ctx}/admin?range=30">30 ngày</a>
            </div>
        </div>
        <div class="card__body">
            <div class="chart-svg-wrap">
                <svg class="chart-svg" viewBox="0 0 760 220" role="img"
                     aria-label="Biểu đồ doanh thu theo ngày trong ${fn:escapeXml(range)} ngày qua">
                    <c:forEach var="tick" items="${stats.chartTicks}">
                        <line class="chart-grid-line" x1="58" y1="${fn:escapeXml(tick.axisY)}" x2="742" y2="${fn:escapeXml(tick.axisY)}" />
                        <text class="chart-axis-text" x="50" y="${fn:escapeXml(tick.axisY)}" dy="0.32em" text-anchor="end"><c:out value="${tick.label}" /></text>
                    </c:forEach>

                    <c:if test="${not empty stats.chartAreaPoints}">
                        <polygon class="chart-area" points="${fn:escapeXml(stats.chartAreaPoints)}" />
                        <polyline class="chart-line" points="${fn:escapeXml(stats.chartLinePoints)}" />
                    </c:if>

                    <c:forEach var="pt" items="${revenueSeries}">
                        <g>
                            <rect x="${fn:escapeXml(pt.slotX)}" y="16" width="${fn:escapeXml(pt.slotWidth)}" height="172" fill="transparent">
                                <title><c:out value="${pt.tooltipText}" /></title>
                            </rect>
                            <circle class="chart-dot" cx="${fn:escapeXml(pt.pointX)}" cy="${fn:escapeXml(pt.pointY)}" r="${range == 30 ? '3.5' : '4.5'}">
                                <title><c:out value="${pt.tooltipText}" /></title>
                            </circle>
                        </g>
                        <c:if test="${pt.showAxisLabel}">
                            <text class="chart-axis-text" x="${fn:escapeXml(pt.pointX)}" y="206" text-anchor="middle"><c:out value="${pt.shortDateLabel}" /></text>
                        </c:if>
                    </c:forEach>
                </svg>
            </div>
        </div>
    </section>

    <%-- Hàng dưới: Top 5 món bán chạy & 5 đơn hàng gần nhất --%>
    <div class="grid-2">
        <section class="card" aria-labelledby="top-products-title">
            <div class="card__head">
                <div>
                    <h3 class="card__title" id="top-products-title">Top 5 món bán chạy</h3>
                    <p class="card__sub">Xếp hạng theo tổng số lượng đã bán</p>
                </div>
                <a class="btn btn--secondary btn--sm" href="${ctx}/admin/statistics">Xem thống kê</a>
            </div>
            <div class="card__body">
                <c:choose>
                    <c:when test="${empty topProducts}">
                        <div class="empty-state">
                            <div class="empty-state__icon"><adm:icon name="inbox" size="22" /></div>
                            <h4 class="empty-state__title">Chưa có dữ liệu bán hàng</h4>
                            <p class="empty-state__text mb-0">Món ăn bán chạy sẽ hiển thị tại đây khi phát sinh đơn hàng.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="bar-chart">
                            <c:forEach var="item" items="${topProducts}">
                                <div class="bar-chart__row">
                                    <div class="bar-chart__label" title="${fn:escapeXml(item.displayName)}">
                                        <c:out value="${item.displayName}" />
                                        <c:if test="${item.productExists and not item.available}">
                                            <span class="badge badge--muted badge--plain">Đã ẩn</span>
                                        </c:if>
                                    </div>
                                    <div class="bar-chart__track">
                                        <div class="bar-chart__fill" style="width: ${item.barPercent}%;"></div>
                                    </div>
                                    <div class="bar-chart__val">
                                        <c:out value="${item.totalQuantity}" /> phần · <adm:money value="${item.totalRevenue}" />
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>

        <section class="card" aria-labelledby="recent-orders-title">
            <div class="card__head">
                <div>
                    <h3 class="card__title" id="recent-orders-title">Đơn hàng gần nhất</h3>
                    <p class="card__sub">5 giao dịch mới nhất trong hệ thống</p>
                </div>
                <a class="btn btn--secondary btn--sm" href="${ctx}/admin/transactions">Xem tất cả</a>
            </div>
            <div class="card__body card__body--flush">
                <c:choose>
                    <c:when test="${empty recentTransactions}">
                        <div class="empty-state">
                            <div class="empty-state__icon"><adm:icon name="receipt" size="22" /></div>
                            <h4 class="empty-state__title">Chưa có đơn hàng nào</h4>
                            <p class="empty-state__text mb-0">Các đơn hàng mới nhất của khách sẽ xuất hiện tại đây.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-wrap">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Mã đơn</th>
                                        <th>Khách hàng</th>
                                        <th>Ngày đặt</th>
                                        <th class="cell-num">Tổng tiền</th>
                                        <th class="cell-actions">Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="tx" items="${recentTransactions}">
                                        <c:url var="detailUrl" value="/admin/transactions">
                                            <c:param name="action" value="detail" />
                                            <c:param name="id" value="${tx.id}" />
                                        </c:url>
                                        <tr>
                                            <td class="mono nowrap"><c:out value="${tx.id}" /></td>
                                            <td>
                                                <div><c:out value="${tx.displayCustomerName}" /></div>
                                                <c:if test="${not empty tx.customerUsername}">
                                                    <div class="cell-media__sub">@<c:out value="${tx.customerUsername}" /></div>
                                                </c:if>
                                            </td>
                                            <td class="nowrap"><adm:date value="${tx.createdAt}" /></td>
                                            <td class="cell-num"><adm:money value="${tx.totalAmount}" /></td>
                                            <td class="cell-actions">
                                                <a class="btn btn--secondary btn--sm" href="${fn:escapeXml(detailUrl)}">Chi tiết</a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </div>
</adm:layout>
