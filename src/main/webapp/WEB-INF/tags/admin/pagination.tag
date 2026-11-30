<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="Thanh phân trang gọn v2, tự giữ lại tham số lọc hiện tại" %>
<%@ attribute name="result" required="true" type="Model.BEAN.PageResult" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:if test="${result.totalItems > 0}">
    <c:set var="basePath" value="${requestScope['javax.servlet.forward.servlet_path']}" />
    <c:if test="${empty basePath}"><c:set var="basePath" value="${pageContext.request.servletPath}" /></c:if>
    <c:url var="baseHref" value="${basePath}">
        <c:forEach var="entry" items="${paramValues}">
            <c:if test="${entry.key ne 'page' and entry.key ne 'csrfToken'}">
                <c:forEach var="v" items="${entry.value}">
                    <c:param name="${entry.key}" value="${v}" />
                </c:forEach>
            </c:if>
        </c:forEach>
    </c:url>
    <c:set var="sep" value="${fn:contains(baseHref, '?') ? '&' : '?'}" />
    <c:set var="start" value="${result.page - 2 lt 1 ? 1 : result.page - 2}" />
    <c:set var="end" value="${result.page + 2 gt result.totalPages ? result.totalPages : result.page + 2}" />

    <nav class="pagination" aria-label="Phân trang">
        <span class="pagination__info">
            Hiển thị <strong>${result.fromItem}–${result.toItem}</strong> / <strong>${result.totalItems}</strong> kết quả
        </span>
        <ul class="pagination__list">
            <li>
                <c:choose>
                    <c:when test="${result.first}">
                        <span class="pagination__link is-disabled" aria-disabled="true" aria-label="Trang trước"><adm:icon name="chevron-left" size="15" /></span>
                    </c:when>
                    <c:otherwise>
                        <a class="pagination__link" href="<c:out value='${baseHref}${sep}page=${result.page - 1}'/>" rel="prev" aria-label="Trang trước"><adm:icon name="chevron-left" size="15" /></a>
                    </c:otherwise>
                </c:choose>
            </li>
            <c:if test="${start > 1}">
                <li><a class="pagination__link" href="<c:out value='${baseHref}${sep}page=1'/>">1</a></li>
                <c:if test="${start > 2}"><li><span class="pagination__ellipsis">…</span></li></c:if>
            </c:if>
            <c:forEach var="n" begin="${start}" end="${end}">
                <li>
                    <c:choose>
                        <c:when test="${n == result.page}">
                            <span class="pagination__link is-current" aria-current="page">${n}</span>
                        </c:when>
                        <c:otherwise>
                            <a class="pagination__link" href="<c:out value='${baseHref}${sep}page=${n}'/>">${n}</a>
                        </c:otherwise>
                    </c:choose>
                </li>
            </c:forEach>
            <c:if test="${end < result.totalPages}">
                <c:if test="${end < result.totalPages - 1}"><li><span class="pagination__ellipsis">…</span></li></c:if>
                <li><a class="pagination__link" href="<c:out value='${baseHref}${sep}page=${result.totalPages}'/>">${result.totalPages}</a></li>
            </c:if>
            <li>
                <c:choose>
                    <c:when test="${result.last}">
                        <span class="pagination__link is-disabled" aria-disabled="true" aria-label="Trang sau"><adm:icon name="chevron-right" size="15" /></span>
                    </c:when>
                    <c:otherwise>
                        <a class="pagination__link" href="<c:out value='${baseHref}${sep}page=${result.page + 1}'/>" rel="next" aria-label="Trang sau"><adm:icon name="chevron-right" size="15" /></a>
                    </c:otherwise>
                </c:choose>
            </li>
        </ul>
    </nav>
</c:if>
