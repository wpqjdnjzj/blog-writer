<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="사실 확인" step="${3}">
    <h1>메모와 다른 내용이 있는지 확인하세요</h1>
    <t:pasted-prompt href="${root}/prompt"/>
    <div class="columns">
        <form id="check-form" method="post" action="${root}/check">
            <label class="block-label" for="post">AI가 써 준 글</label>
            <textarea id="post" name="post" rows="22" maxlength="${maxPost}" aria-describedby="emphasis-help"
                      placeholder="지시문이 아니라 AI가 써 준 글을 붙여넣으세요. 여기서 바로 고칠 수도 있습니다."><c:out value="${draft.post}"/></textarea>
            <div class="actions emphasis">
                <button class="button small" type="button" data-emphasis="1"><b><u>강조</u></b></button>
                <button class="button small strongest" type="button" data-emphasis="2"><b><u>아주 강조</u></b></button>
                <span class="help" id="emphasis-help" role="status">글에서 말을 선택하고 누르면 { }로 표시합니다. 다시 누르면 풀립니다. 금액은 강조하지 않습니다.</span>
            </div>
            <div class="actions">
                <button class="button primary">${empty result ? '확인하기' : '다시 확인'}</button>
                <span class="help" id="edited" role="status" hidden>고친 내용이 있습니다. 다시 확인을 눌러 주세요.</span>
            </div>
        </form>

        <section class="panel" aria-labelledby="result-title">
            <h2 id="result-title">확인 결과</h2>
            <c:choose>
                <c:when test="${empty result}">
                    <p class="help">글을 붙여넣고 확인하기를 누르면 메모에 없는 숫자와 주제를 찾아 표시합니다.</p>
                </c:when>
                <c:otherwise>
                    <c:choose>
                        <c:when test="${empty result.findings}">
                            <p class="notice good">규칙으로 찾을 수 있는 문제는 없습니다.</p>
                        </c:when>
                        <c:otherwise>
                            <p class="notice">메모에서 근거를 찾지 못한 내용이 <strong>${result.findings.size()}가지</strong> 있습니다.</p>
                            <ul class="findings">
                                <c:forEach items="${result.findings}" var="finding">
                                    <li>
                                        <div>
                                            <strong><c:forEach items="${finding.words}" var="word" varStatus="s"><c:if test="${not s.first}">, </c:if><mark><c:out value="${word}"/></mark></c:forEach></strong>
                                            <p><c:if test="${finding.id.startsWith('topic:')}"><c:out value="${finding.label}"/> · </c:if><c:out value="${finding.reason}"/></p>
                                        </div>
                                        <div class="actions">
                                            <button class="button small" type="button" data-find="<c:out value="${finding.words[0]}"/>"
                                                    data-at="${finding.spans[0].start}">글에서 보기</button>
                                            <button class="button small" form="check-form" name="confirm"
                                                    value="<c:out value="${finding.id}"/>">맞는 내용</button>
                                        </div>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>

                    <c:if test="${not empty result.missing}">
                        <h3>글에 없거나 다르게 적힌 메모</h3>
                        <dl>
                            <c:forEach items="${result.missing}" var="info">
                                <div><dt>${info.label}</dt><dd><c:out value="${info.value}"/></dd></div>
                            </c:forEach>
                        </dl>
                    </c:if>

                    <c:if test="${not empty result.keywords}">
                        <h3>고른 단어가 쓰인 횟수</h3>
                        <dl>
                            <c:forEach items="${result.keywords}" var="usage">
                                <div><dt><c:out value="${usage.word}"/></dt>
                                    <dd>${usage.count}번${usage.unused ? ' (쓰이지 않음)' : ''}${usage.tooMany ? ' (너무 많음)' : ''}</dd></div>
                            </c:forEach>
                        </dl>
                    </c:if>

                    <h3>AI에게 한 번 더 맡기기</h3>
                    <p class="help">지어낸 느낌이나 메뉴 이름은 규칙으로 놓칠 수 있습니다. 아래 지시문을 새 채팅에 붙여넣어 한 번 더 확인하세요.</p>
                    <button class="button" type="button" data-copy="recheck" data-needs-check>재확인 지시문 복사</button>
                    <pre id="recheck" hidden><c:out value="${recheck}"/></pre>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <c:if test="${not empty result}">
        <section class="preview" aria-labelledby="preview-title">
            <div class="preview-head">
                <h2 id="preview-title">표시된 글 <small>공백 제외 ${result.length}자</small></h2>
                <div class="actions">
                    <button class="button" type="button" data-copy="title" data-needs-check ${empty parsed.title ? 'disabled' : ''}>제목 복사</button>
                    <button class="button" type="button" data-copy="body" data-needs-check>본문 복사</button>
                    <form method="get" action="${root}/ending">
                        <button class="button ${hasEnding ? '' : 'primary'}" data-needs-check>${hasEnding ? '마무리 다시 쓰기' : '다음: 마무리 쓰기'}</button>
                    </form>
                    <c:if test="${hasEnding}">
                        <form method="get" action="${root}/design">
                            <button class="button primary" data-needs-check>다음: 디자인 입히기</button>
                        </form>
                    </c:if>
                </div>
            </div>
            <div class="paper"><c:forEach items="${result.segments}" var="segment"><c:choose><c:when test="${segment.marked}"><mark><c:out value="${segment.text}"/></mark></c:when><c:otherwise><c:out value="${segment.text}"/></c:otherwise></c:choose></c:forEach></div>
            <pre id="title" hidden><c:out value="${parsed.title}"/></pre>
            <pre id="body" hidden><c:out value="${parsed.body}"/></pre>
        </section>
    </c:if>
</t:layout>
