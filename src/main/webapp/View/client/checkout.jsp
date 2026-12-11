<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<div class="checkout-layout">
    <section class="panel" aria-label="Chi tiết giỏ hàng thanh toán">
        <div class="section-header">
            <h2 style="margin: 0;">Xác nhận đơn hàng</h2>
            <a class="btn btn--secondary" href="${ctx}/home?page=menu">&larr; Thêm món khác</a>
        </div>

        <c:if test="${not empty checkoutError}">
            <div class="alert alert--error" role="alert"><c:out value="${checkoutError}" /></div>
        </c:if>

        <table class="order-table">
            <thead>
            <tr>
                <th>Món ăn</th>
                <th class="text-right">Đơn giá</th>
                <th class="text-center">Số lượng</th>
                <th class="text-right">Thành tiền</th>
                <th class="text-center">Thao tác</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${sessionScope.cart.items}">
                <tr>
                    <td><strong><c:out value="${item.productName}" /></strong></td>
                    <td class="text-right">
                        <fmt:formatNumber value="${item.unitPrice}" pattern="#,##0" />&nbsp;₫
                    </td>
                    <td class="text-center">
                        <div class="qty-inline">
                            <form method="post" action="${ctx}/cart" class="inline-form">
                                <input type="hidden" name="action" value="dec" />
                                <input type="hidden" name="productId" value="${fn:escapeXml(item.productId)}" />
                                <input type="hidden" name="returnUrl" value="/checkout" />
                                <button type="submit" class="btn btn--xs" title="Giảm">&minus;</button>
                            </form>
                            <span class="cart-item__qty">${item.quantity}</span>
                            <form method="post" action="${ctx}/cart" class="inline-form">
                                <input type="hidden" name="action" value="inc" />
                                <input type="hidden" name="productId" value="${fn:escapeXml(item.productId)}" />
                                <input type="hidden" name="returnUrl" value="/checkout" />
                                <button type="submit" class="btn btn--xs" title="Tăng">+</button>
                            </form>
                        </div>
                    </td>
                    <td class="text-right">
                        <strong><fmt:formatNumber value="${item.subtotal}" pattern="#,##0" />&nbsp;₫</strong>
                    </td>
                    <td class="text-center">
                        <form method="post" action="${ctx}/cart" class="inline-form">
                            <input type="hidden" name="action" value="remove" />
                            <input type="hidden" name="productId" value="${fn:escapeXml(item.productId)}" />
                            <input type="hidden" name="returnUrl" value="/checkout" />
                            <button type="submit" class="btn btn--xs btn--danger-ghost" title="Xóa món">&times;</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <div class="cart-total" style="font-size: 1.05rem;">
            <span>Tổng thanh toán (${sessionScope.cart.totalQuantity} món):</span>
            <span class="cart-total__amount">
                <fmt:formatNumber value="${sessionScope.cart.totalAmount}" pattern="#,##0" />&nbsp;₫
            </span>
        </div>
    </section>

    <aside class="panel" aria-label="Thông tin giao hàng">
        <h2 class="cart-panel__title">Thông tin giao hàng</h2>
        <form class="form-stack" method="post" action="${ctx}/checkout" novalidate>
            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}" />

            <div class="form-group">
                <label class="form-label">Người nhận</label>
                <input class="form-control" type="text"
                       value="${fn:escapeXml(empty sessionScope.user.fullName ? sessionScope.user.username : sessionScope.user.fullName)}"
                       disabled />
            </div>

            <div class="form-group">
                <label class="form-label" for="checkout-address">Địa chỉ giao hàng</label>
                <input class="form-control ${not empty addressError ? 'is-invalid' : ''}"
                       id="checkout-address" name="address" type="text" maxlength="50"
                       value="${fn:escapeXml(address)}" required />
                <c:if test="${not empty addressError}">
                    <span class="field-error"><c:out value="${addressError}" /></span>
                </c:if>
            </div>

            <div class="alert alert--info" style="margin-bottom: 4px;">
                Hình thức: <strong>Thanh toán khi nhận hàng (COD)</strong>.
            </div>

            <button type="submit" class="btn btn--primary" style="width: 100%;">
                Xác nhận đặt hàng (<fmt:formatNumber value="${sessionScope.cart.totalAmount}" pattern="#,##0" />&nbsp;₫)
            </button>
        </form>
    </aside>
</div>
