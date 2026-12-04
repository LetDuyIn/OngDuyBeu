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
                                <button type="button" class="btn btn--primary" disabled
                                        title="Sẽ nối vào CartController ở bước tiếp theo">
                                    Thêm vào giỏ
                                </button>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <aside class="panel cart-panel" aria-label="Giỏ hàng">
        <h2 class="cart-panel__title">Giỏ hàng</h2>
        <p class="cart-empty">Chưa có món nào trong giỏ. (Sẽ kết nối CartController &amp; Thanh toán ở bước tiếp theo.)</p>
        <div class="cart-total">
            <span>Tổng tiền:</span>
            <span>0&nbsp;₫</span>
        </div>
        <button type="button" class="btn btn--primary" style="width: 100%; margin-top: 12px;" disabled>
            Thanh toán
        </button>
    </aside>
</div>
