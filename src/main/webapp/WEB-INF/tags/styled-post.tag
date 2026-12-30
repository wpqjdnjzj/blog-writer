<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="post" type="com.blogwriter.writing.StyledPost" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 모양은 css/post.css에서 정합니다. --%>
<div class="paper post" id="styled"><c:forEach items="${post.lines}" var="line">
<p class="${line.style}"><span><c:out value="${line.text}"/>${empty line.text ? '&nbsp;' : ''}</span></p></c:forEach>
</div>
