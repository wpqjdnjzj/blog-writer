<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="마무리" step="${4}">
    <h1>본문을 토대로 마무리를 쓰세요</h1>
    <p class="lead">확인한 본문으로 꿀팁, 자주 물어볼 것 같은 질문, 3줄 결론을 만듭니다.</p>
    <c:if test="${openFindings > 0}">
        <p class="notice">본문에 아직 확인하지 않은 내용이 <strong>${openFindings}가지</strong> 있습니다.
            먼저 고치면 틀린 내용이 마무리에 다시 쓰이지 않습니다. <a href="${root}/check">사실 확인으로</a></p>
    </c:if>
    <div class="columns">
        <section class="panel" aria-labelledby="prompt-title">
            <h2 id="prompt-title">AI에게 줄 마무리 지시문</h2>
            <p class="help">본문을 쓴 채팅에 이어서 붙여넣어도 되고, 새 채팅에 붙여넣어도 됩니다.</p>
            <textarea id="prompt" rows="16" readonly><c:out value="${prompt}"/></textarea>
            <button class="button primary" type="button" data-copy="prompt">지시문 복사</button>
        </section>
        <form method="post" action="${root}/ending">
            <label class="block-label" for="ending">AI가 써 준 마무리</label>
            <textarea id="ending" name="ending" rows="16" maxlength="${maxEnding}" required
                      placeholder="AI가 써 준 꿀팁, FAQ, 3줄 결론을 붙여넣으세요."></textarea>
            <div class="actions after">
                <button class="button primary">${attached ? '새 마무리로 바꾸고 확인하기' : '글 끝에 붙이고 확인하기'}</button>
            </div>
        </form>
    </div>
</t:layout>
