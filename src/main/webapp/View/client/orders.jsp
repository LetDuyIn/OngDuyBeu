<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<section class="panel" aria-label="Đơn hàng của tôi">
    <div class="section-header">
        <h2 style="margin: 0;">Đơn hàng của tôi</h2>
        <a class="btn btn--secondary" href="${ctx}/home?page=menu">Tiếp tục đặt món</a>
    </div>

    <c:if test="${param.placed == '1'}">
        <div class="alert alert--success" role="status">
            Đặt hàng thành công!
            <c:if test="${not empty param.orderId}">
                Mã đơn hàng của bạn là <strong>#<c:out value="${param.orderId}" /></strong>.
            </c:if>
        </div>
    </c:if>

    <c:if test="${not empty ordersError}">
        <div class="alert alert--error" role="alert"><c:out value="${ordersError}" /></div>
    </c:if>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="alert alert--info">
                Bạn chưa có đơn hàng nào. Hãy chọn món ở <a href="${ctx}/home?page=menu">Thực đơn</a> để đặt đơn đầu tiên!
            </div>
        </c:when>
        <c:otherwise>
            <div class="orders-list">
                <c:forEach var="order" items="${orders}">
                    <article class="order-card">
                        <header class="order-card__header">
                            <div>
                                <strong class="order-card__id">Đơn #<c:out value="${order.id}" /></strong>
                                <span class="order-card__date">
                                    &middot; Ngày đặt: <fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy" />
                                </span>
                            </div>
                            <div class="order-card__total">
                                Tổng tiền:
                                <strong><fmt:formatNumber value="${order.totalAmount}" pattern="#,##0" />&nbsp;₫</strong>
                            </div>
                        </header>

                        <div class="order-card__address">
                            Địa chỉ giao hàng: <strong><c:out value="${order.address}" /></strong>
                        </div>

                        <table class="order-table">
                            <thead>
                            <tr>
                                <th>Món ăn</th>
                                <th class="text-right">Đơn giá</th>
                                <th class="text-center">SL</th>
                                <th class="text-right">Thành tiền</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="item" items="${order.items}">
                                <tr>
                                    <td>
                                        <c:choose>
                                            <c:when test="${item.productExists}">
                                                <c:out value="${item.productName}" />
                                                <c:if test="${not item.productAvailable}">
                                                    <span class="muted-tag">(Ngừng bán)</span>
                                                </c:if>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="muted-tag">Món #<c:out value="${item.idProducts}" /> (đã xóa)</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-right">
                                        <fmt:formatNumber value="${item.unitPriceAtTime}" pattern="#,##0" />&nbsp;₫
                                    </td>
                                    <td class="text-center">${item.quantity}</td>
                                    <td class="text-right">
                                        <strong><fmt:formatNumber value="${item.lineTotal}" pattern="#,##0" />&nbsp;₫</strong>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>
