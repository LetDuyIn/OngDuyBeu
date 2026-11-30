<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="Hiển thị 1 icon SVG từ sprite assets/img/icons.svg" %>
<%@ attribute name="name" required="true" description="Tên icon trong icons.svg (không kèm tiền tố icon-)" %>
<%@ attribute name="size" required="false" description="Kích thước px, mặc định 18" %>
<%@ attribute name="cssClass" required="false" description="Class CSS bổ sung" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="sz" value="${empty size ? '18' : size}" />
<svg class="icon ${fn:escapeXml(cssClass)}" width="${fn:escapeXml(sz)}" height="${fn:escapeXml(sz)}" aria-hidden="true" focusable="false"><use href="${pageContext.request.contextPath}/assets/img/icons.svg#icon-${fn:escapeXml(name)}"></use></svg>
