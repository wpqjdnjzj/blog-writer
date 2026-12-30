<%@ tag pageEncoding="UTF-8" description="AI의 답 대신 지시문을 붙여넣었을 때의 안내" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="href" required="true" %>
<c:if test="${requestScope.pastedPrompt}">
    <p class="notice wrong" role="alert"><strong>붙여넣은 내용에 AI에게 줄 지시문이 들어 있어 저장하지 않았습니다.</strong><br>
        지시문을 ChatGPT 같은 AI 채팅에 보낸 다음, AI가 써 준 답만 복사해 붙여넣어 주세요.
        <a href="${href}">지시문 보기</a></p>
</c:if>
