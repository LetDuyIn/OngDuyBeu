<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<div class="menu-layout">
    <section class="panel" aria-label="Thực đơn món ăn">
        <form class="menu-toolbar" method="get" action="${ctx}/home">
            <input type="hidden" name="page" value="menu" />
            <input class="form-control" type="search" name="q" value="${fn:escapeXml(q)}"
                   placeholder="Tìm tên món ăn..." />
            <select class="form-control" name="category">
                <option value="">Tất cả loại món</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${fn:escapeXml(cat)}" ${cat == category ? 'selected' : ''}>
                        <c:out value="${cat}" />
                    </option>
                </c:forEach>
            </select>
            <button type="submit" class="btn btn--primary">Lọc món</button>
            <c:if test="${not empty q or not empty category}">
                <a class="btn btn--secondary" href="${ctx}/home?page=menu">Đặt lại</a>
            </c:if>
        </form>

        <c:if test="${not empty menuError}">
            <div class="alert alert--error"><c:out value="${menuError}" /></div>
        </c:if>

        <c:choose>
            <c:when test="${empty products}">
                <p class="cart-empty">Chưa có món ăn nào đang bán phù hợp bộ lọc.</p>
            </c:when>
            <c:otherwise>
                <div class="menu-grid">
                    <c:forEach var="p" items="${products}">
                        <c:choose>
                            <c:when test="${empty p.imgUrl or fn:contains(p.imgUrl, '..') or fn:startsWith(p.imgUrl, '/') or fn:contains(p.imgUrl, ':') or fn:contains(p.imgUrl, '\\\\')}">
                                <c:set var="imgSrc" value="${ctx}/assets/img/placeholder-food.svg" />
                            </c:when>
                            <c:otherwise>
                                <c:set var="imgSrc" value="${ctx}/assets/img/${fn:escapeXml(p.imgUrl)}" />
                            </c:otherwise>
                        </c:choose>
                        <article class="product-card">
                            <img class="product-card__img" src="${imgSrc}" alt="<c:out value='${p.name}' />"
                                 onerror="this.onerror=null;this.src='${ctx}/assets/img/placeholder-food.svg';" />
                            <div class="product-card__body">
                                <span class="product-card__cat"><c:out value="${p.categories}" /></span>
                                <h3 class="product-card__title"><c:out value="${p.name}" /></h3>
                                <div class="product-card__price">
                                    <fmt:formatNumber value="${p.price}" pattern="#,##0" />&nbsp;₫
                                </div>
                                <form method="post" action="${ctx}/cart" style="margin-top: 6px;">
                                    <input type="hidden" name="action" value="add" />
                                    <input type="hidden" name="productId" value="${fn:escapeXml(p.id)}" />
                                    <input type="hidden" name="q" value="${fn:escapeXml(q)}" />
                                    <input type="hidden" name="category" value="${fn:escapeXml(category)}" />
                                    <button type="submit" class="btn btn--primary" style="width: 100%;">
                                        Thêm vào giỏ
                                    </button>
                                </form>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <aside class="panel cart-panel" id="cart-panel" aria-label="Giỏ hàng">
        <h2 class="cart-panel__title">
            Giỏ hàng
            <c:if test="${not empty sessionScope.cart and not empty sessionScope.cart.items}">
                <span class="cart-badge">${sessionScope.cart.totalQuantity}</span>
            </c:if>
        </h2>

        <c:choose>
            <c:when test="${empty sessionScope.cart or empty sessionScope.cart.items}">
                <p class="cart-empty">Chưa có món nào trong giỏ. Hãy chọn món bên thực đơn!</p>
                <div class="cart-total">
                    <span>Tổng tiền:</span>
                    <span>0&nbsp;₫</span>
                </div>
                <button type="button" class="btn btn--primary" style="width: 100%; margin-top: 12px;" disabled>
                    Thanh toán
                </button>
            </c:when>
            <c:otherwise>
                <ul class="cart-list">
                    <c:forEach var="item" items="${sessionScope.cart.items}">
                        <li class="cart-item">
                            <div class="cart-item__info">
                                <div class="cart-item__name"><c:out value="${item.productName}" /></div>
                                <div class="cart-item__meta">
                                    <fmt:formatNumber value="${item.unitPrice}" pattern="#,##0" />&nbsp;₫ &times; ${item.quantity}
                                    = <strong><fmt:formatNumber value="${item.subtotal}" pattern="#,##0" />&nbsp;₫</strong>
                                </div>
                            </div>
                            <div class="cart-item__actions">
                                <form method="post" action="${ctx}/cart" class="inline-form">
                                    <input type="hidden" name="action" value="dec" />
                                    <input type="hidden" name="productId" value="${fn:escapeXml(item.productId)}" />
                                    <input type="hidden" name="q" value="${fn:escapeXml(q)}" />
                                    <input type="hidden" name="category" value="${fn:escapeXml(category)}" />
                                    <button type="submit" class="btn btn--xs" title="Giảm số lượng">&minus;</button>
                                </form>
                                <span class="cart-item__qty">${item.quantity}</span>
                                <form method="post" action="${ctx}/cart" class="inline-form">
                                    <input type="hidden" name="action" value="inc" />
                                    <input type="hidden" name="productId" value="${fn:escapeXml(item.productId)}" />
                                    <input type="hidden" name="q" value="${fn:escapeXml(q)}" />
                                    <input type="hidden" name="category" value="${fn:escapeXml(category)}" />
                                    <button type="submit" class="btn btn--xs" title="Tăng số lượng">+</button>
                                </form>
                                <form method="post" action="${ctx}/cart" class="inline-form">
                                    <input type="hidden" name="action" value="remove" />
                                    <input type="hidden" name="productId" value="${fn:escapeXml(item.productId)}" />
                                    <input type="hidden" name="q" value="${fn:escapeXml(q)}" />
                                    <input type="hidden" name="category" value="${fn:escapeXml(category)}" />
                                    <button type="submit" class="btn btn--xs btn--danger-ghost" title="Xóa món">&times;</button>
                                </form>
                            </div>
                        </li>
                    </c:forEach>
                </ul>

                <div class="cart-total">
                    <span>Tổng cộng (${sessionScope.cart.totalQuantity} món):</span>
                    <span class="cart-total__amount">
                        <fmt:formatNumber value="${sessionScope.cart.totalAmount}" pattern="#,##0" />&nbsp;₫
                    </span>
                </div>

                <div class="cart-footer-actions">
                    <a class="btn btn--primary" style="flex: 1;" href="${ctx}/checkout">Thanh toán</a>
                    <form method="post" action="${ctx}/cart" class="inline-form">
                        <input type="hidden" name="action" value="clear" />
                        <input type="hidden" name="q" value="${fn:escapeXml(q)}" />
                        <input type="hidden" name="category" value="${fn:escapeXml(category)}" />
                        <button type="submit" class="btn btn--secondary" title="Xóa toàn bộ giỏ hàng">Xóa giỏ</button>
                    </form>
                </div>
            </c:otherwise>
        </c:choose>
    </aside>
</div>
