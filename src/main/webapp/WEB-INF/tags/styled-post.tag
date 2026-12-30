<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="post" type="com.blogwriter.writing.StyledPost" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- 블로그 편집기로 옮겨 갈 모양이라 CSS 파일이 아니라 태그에 직접 적습니다. --%>
<c:set var="center" value="margin: 0; text-align: center"/>
<div class="paper styled" id="styled"><c:forEach items="${post.lines}" var="line"><c:choose>
<c:when test="${line.kind == 'HEADING'}"><p style="${center}"><span style="font-size: 19px${empty line.color ? '' : '; background-color: '}${line.color}"><b><u><c:out value="${line.text}"/></u></b></span></p></c:when>
<c:when test="${line.kind == 'BOLD'}"><p style="${center}"><b><t:styled-line line="${line}"/></b></p></c:when>
<c:when test="${line.kind == 'BLANK'}"><p style="${center}">&nbsp;</p></c:when>
<c:otherwise><p style="${center}"><t:styled-line line="${line}"/></p></c:otherwise>
</c:choose></c:forEach></div>
