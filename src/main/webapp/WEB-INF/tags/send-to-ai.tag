<%@ tag pageEncoding="UTF-8" description="지시문을 AI에게 보내고 답을 받아 오는 순서" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="prompt" required="true" %>
<%@ attribute name="rows" required="true" %>
<p class="notice">아래 지시문은 완성된 글이 아닙니다. AI 채팅에 보내면 <strong>AI가 답으로 글을 써 줍니다.</strong></p>
<ol class="how">
    <li>
        <p>지시문을 복사하세요.</p>
        <button class="button primary" type="button" data-copy="prompt">지시문 복사</button>
    </li>
    <li>
        <p>AI 채팅 하나를 열어 붙여넣고 보내세요.</p>
        <div class="actions">
            <a class="button" href="https://chatgpt.com/" target="_blank" rel="noopener noreferrer">ChatGPT</a>
            <a class="button" href="https://gemini.google.com/" target="_blank" rel="noopener noreferrer">Gemini</a>
            <a class="button" href="https://claude.ai/" target="_blank" rel="noopener noreferrer">Claude</a>
        </div>
    </li>
    <li><jsp:doBody/></li>
</ol>
<label class="block-label" for="prompt">지시문 내용</label>
<textarea id="prompt" rows="${rows}" readonly><c:out value="${prompt}"/></textarea>
<p class="help">메모 내용이 그 서비스로 전달되니 개인정보는 적지 마세요.</p>
