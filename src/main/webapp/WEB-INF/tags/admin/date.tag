<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="Hiển thị ngày dạng dd/MM/yyyy" %>
<%@ attribute name="value" required="true" type="java.util.Date" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:formatDate value="${value}" pattern="dd/MM/yyyy" />
