<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="Hiển thị số tiền VND dạng 45.000 ₫" %>
<%@ attribute name="value" required="true" type="java.lang.Number" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<span class="money"><fmt:formatNumber value="${empty value ? 0 : value}" pattern="#,##0" />&nbsp;₫</span>
