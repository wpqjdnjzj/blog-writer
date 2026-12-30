<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="지시문" step="${2}">
    <h1>분위기와 단어를 고르세요</h1>
    <div class="columns">
        <form id="prompt-form" method="post" action="${root}/prompt" data-max-keywords="${maxKeywords}">
            <fieldset>
                <legend>글 분위기</legend>
                <div class="moods">
                    <c:forEach items="${moods}" var="mood">
                        <label class="mood">
                            <input type="radio" name="mood" value="${mood.name()}" ${mood == draft.mood ? 'checked' : ''}>
                            <span><strong>${mood.label}</strong>${mood.sample}</span>
                        </label>
                    </c:forEach>
                </div>
            </fieldset>
            <fieldset>
                <legend>글에 넣을 단어</legend>
                <p class="help">메모를 조합한 제안이며 실제 검색량 순위는 아닙니다. ${maxKeywords}개까지 고를 수 있습니다.</p>
                <div class="chips">
                    <c:forEach items="${choices}" var="choice">
                        <label class="chip" title="<c:out value="${choice.reason}"/>">
                            <input type="checkbox" name="keyword" value="<c:out value="${choice.word}"/>"
                                   ${draft.keywords.contains(choice.word) ? 'checked' : ''}>
                            <span><c:out value="${choice.word}"/></span>
                        </label>
                    </c:forEach>
                </div>
                <div class="add">
                    <label for="custom">직접 추가</label>
                    <input id="custom" name="custom" type="text" maxlength="30">
                    <button class="button">추가하고 적용</button>
                </div>
            </fieldset>
        </form>

        <section class="panel" aria-labelledby="prompt-title">
            <h2 id="prompt-title">AI에게 줄 지시문</h2>
            <t:send-to-ai prompt="${prompt}" rows="12">
                <p>AI가 써 준 글을 복사해 다음 화면에 붙여넣으세요.</p>
                <a class="button" href="${root}/check">글을 받았어요</a>
            </t:send-to-ai>
            <c:if test="${hasInfo}">
                <p class="help">AI가 쓴 글의 [위치 정보] 자리에는 다음 단계에서 주소와 주차 안내가 자동으로 들어갑니다.</p>
            </c:if>
        </section>
    </div>
</t:layout>
