<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="디자인" step="${5}">
    <h1>디자인을 입힌 글을 복사하세요</h1>
    <p class="lead">제목과 본문을 따로 복사해 블로그 글쓰기 창에 붙여넣으세요. 사진은 붙여넣은 다음 넣으면 됩니다.
        강조할 말은 <a href="${root}/check">사실 확인</a>에서 바꿀 수 있습니다.</p>
    <c:if test="${openFindings > 0}">
        <p class="notice">글에 아직 확인하지 않은 내용이 <strong>${openFindings}가지</strong> 있습니다.
            <a href="${root}/check">사실 확인으로</a></p>
    </c:if>
    <c:if test="${not hasEnding}">
        <p class="notice">꿀팁, FAQ, 3줄 결론이 아직 없습니다. <a href="${root}/ending">마무리 쓰기로</a></p>
    </c:if>
    <section class="preview" aria-labelledby="design-title">
        <div class="preview-head">
            <h2 id="design-title"><c:out value="${empty parsed.title ? '미리보기' : parsed.title}"/></h2>
            <div class="actions">
                <button class="button" type="button" data-copy="title" ${empty parsed.title ? 'disabled' : ''}>제목 복사</button>
                <button class="button primary" type="button" data-copy="styled" data-rich>본문을 디자인까지 복사</button>
            </div>
        </div>
        <t:styled-post post="${styled}"/>
        <pre id="title" hidden><c:out value="${parsed.title}"/></pre>
    </section>
</t:layout>
