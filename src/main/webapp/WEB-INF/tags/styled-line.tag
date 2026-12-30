<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="line" type="com.blogwriter.writing.StyledPost.Line" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:forEach items="${line.parts}" var="part"><c:choose>
<c:when test="${part.level == 'STRONGEST'}"><span style="color: #ff0000"><b><u><c:out value="${part.text}"/></u></b></span></c:when>
<c:when test="${part.level == 'STRONG'}"><b><u><c:out value="${part.text}"/></u></b></c:when>
<c:otherwise><c:out value="${part.text}"/></c:otherwise>
</c:choose></c:forEach>
