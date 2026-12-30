<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="시작">
    <section class="intro">
        <h1>적어 둔 메모를 블로그 글로 다듬습니다</h1>
        <p>다녀온 곳의 정보와 느낀 점을 적으면 AI에게 줄 지시문을 만들고,
            AI가 써 준 글에 <mark>메모에 없는 내용</mark>이 섞였는지 찾아 줍니다.</p>
    </section>

    <c:if test="${not empty draft.category}">
        <div class="resume">
            <p>쓰던 글이 있습니다: <strong><c:out value="${empty draft.values['name'] ? draft.category.label : draft.values['name']}"/></strong><br>
                <small>쓰던 글은 이 기기의 브라우저에만 보관합니다.</small></p>
            <div class="actions">
                <a class="button primary" href="${root}/memo">이어서 쓰기</a>
                <form method="post" action="${root}/" data-confirm="쓰던 글을 지우고 새로 시작할까요?" data-forget>
                    <button class="button" name="action" value="reset">지우고 새로 쓰기</button>
                </form>
            </div>
        </div>
    </c:if>

    <h2>무엇에 대한 글인가요?</h2>
    <ul class="categories">
        <c:forEach items="${categories}" var="category">
            <li>
                <a href="${root}/memo?category=${category.name()}">
                    <strong>${category.label}</strong>
                    <span>${category.summary}</span>
                </a>
            </li>
        </c:forEach>
    </ul>

    <form class="sample" method="post" action="${root}/"
          <c:if test="${not empty draft.category}">data-confirm="쓰던 글이 예시로 바뀝니다. 계속할까요?"</c:if>>
        <p>먼저 둘러보고 싶다면 가상의 국숫집 예시로 사실 확인까지 체험할 수 있습니다.</p>
        <button class="button" name="action" value="sample">예시로 둘러보기</button>
    </form>
</t:layout>
