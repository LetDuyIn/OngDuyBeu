<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<adm:layout title="Chi tiết giao dịch" active="transactions" section="Quản lý">
    <div class="page-head">
        <div>
            <h1 class="page-head__title">Chi tiết đơn hàng <span class="mono">#<c:out value="${transaction.id}" /></span></h1>
            <p class="page-head__sub">Hóa đơn giao dịch và danh sách món theo đơn giá tại thời điểm đặt.</p>
        </div>
        <div class="page-head__actions">
            <a class="btn btn--secondary" href="${ctx}/admin/transactions">
                <adm:icon name="arrow-left" size="16" />
                <span>Quay lại danh sách</span>
            </a>
        </div>
    </div>

    <c:if test="${not transaction.totalMatched}">
        <div class="alert alert--warning" role="alert">
            <adm:icon name="alert-triangle" size="18" />
            <div class="alert__body">
                <strong>Cảnh báo chênh lệch tổng tiền:</strong>
                Tổng thành tiền các dòng món là <adm:money value="${transaction.computedTotal}" />,
                khác với tổng tiền lưu trên đơn hàng là <adm:money value="${transaction.totalAmount}" />
                (chênh lệch <adm:money value="${transaction.absTotalDifference}" />).
            </div>
        </div>
    </c:if>

    <div class="invoice">
        <div class="invoice__head">
            <div class="invoice__brand">
                <img class="brand__logo" src="${ctx}/assets/img/favicon.svg" alt="" width="36" height="36">
                <div>
                    <h2 class="card__title">Hóa đơn đơn hàng</h2>
                    <p class="card__sub">Ông Duy bếu · Lưu trữ lịch sử giao dịch (chỉ đọc)</p>
                </div>
            </div>
            <div>
                <span class="meta-item__label">Mã đơn hàng</span>
                <div class="invoice__id">#<c:out value="${transaction.id}" /></div>
            </div>
        </div>

        <div class="invoice__meta">
            <div class="meta-item">
                <span class="meta-item__label">Người đặt</span>
                <div class="meta-item__value">
                    <c:choose>
                        <c:when test="${transaction.userExists}">
                            <c:out value="${transaction.userFullName}" />
                        </c:when>
                        <c:otherwise>
                            <span class="mono"><c:out value="${transaction.idUser}" /></span>
                            <span class="badge badge--danger">Tài khoản không còn tồn tại</span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <c:url var="userOrdersUrl" value="/admin/transactions">
                    <c:param name="userId" value="${transaction.idUser}" />
                </c:url>
                <a class="cell-media__sub" href="${fn:escapeXml(userOrdersUrl)}">Lọc các đơn của người dùng này</a>
            </div>

            <div class="meta-item">
                <span class="meta-item__label">Ngày đặt</span>
                <div class="meta-item__value"><adm:date value="${transaction.createdAt}" /></div>
            </div>

            <div class="meta-item">
                <span class="meta-item__label">Địa chỉ giao</span>
                <div class="meta-item__value"><c:out value="${transaction.address}" /></div>
            </div>

            <div class="meta-item">
                <span class="meta-item__label">Tổng tiền đơn hàng</span>
                <div class="meta-item__value"><adm:money value="${transaction.totalAmount}" /></div>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty transaction.items}">
                <div class="card__body">
                    <div class="empty-state">
                        <div class="empty-state__icon"><adm:icon name="utensils" size="22" /></div>
                        <h3 class="empty-state__title">Không có món nào</h3>
                        <p class="empty-state__text mb-0">Đơn hàng này chưa có dữ liệu chi tiết món trong hệ thống.</p>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                        <tr>
                            <th class="cell-center">STT</th>
                            <th>Mã món</th>
                            <th>Tên món</th>
                            <th class="cell-num">Số lượng</th>
                            <th class="cell-num">Đơn giá lúc đặt</th>
                            <th class="cell-num">Thành tiền</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${transaction.items}" varStatus="status">
                            <tr class="${item.productExists and not item.productAvailable ? 'is-muted' : ''}">
                                <td class="cell-center"><c:out value="${status.count}" /></td>
                                <td><span class="mono"><c:out value="${item.idProducts}" /></span></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${item.productExists}">
                                            <strong><c:out value="${item.productName}" /></strong>
                                            <c:if test="${not item.productAvailable}">
                                                <span class="badge badge--muted">Đã ẩn</span>
                                            </c:if>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="mono"><c:out value="${item.idProducts}" /></span>
                                            <span class="badge badge--danger">Món không còn tồn tại</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="cell-num"><c:out value="${item.quantity}" /></td>
                                <td class="cell-num"><adm:money value="${item.unitPriceAtTime}" /></td>
                                <td class="cell-num"><strong><adm:money value="${item.lineTotal}" /></strong></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                        <tfoot>
                        <tr>
                            <td colspan="5" class="text-right">Tổng cộng các món (<c:out value="${fn:length(transaction.items)}" /> dòng)</td>
                            <td class="cell-num"><adm:money value="${transaction.computedTotal}" /></td>
                        </tr>
                        </tfoot>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</adm:layout>
