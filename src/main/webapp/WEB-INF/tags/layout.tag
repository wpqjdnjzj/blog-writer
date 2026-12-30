<%@ tag pageEncoding="UTF-8" body-content="scriptless" trimDirectiveWhitespaces="true" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="step" type="java.lang.Integer" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | 블로그작성기</title>
    <link rel="icon" href="data:,">
    <link rel="stylesheet" href="${root}/css/style.css">
    <link rel="stylesheet" href="${root}/css/post.css">
</head>
<body data-home="${root}/">
<header class="top">
    <div class="top-inner">
        <a class="brand" href="${root}/">블로그작성기</a>
        <c:if test="${not empty step}">
            <nav aria-label="작성 단계">
                <ol class="steps">
                    <li><a href="${root}/memo" ${step == 1 ? 'aria-current="step"' : ''}><span>1</span>메모</a></li>
                    <c:choose>
                        <c:when test="${draft.ready}">
                            <li><a href="${root}/prompt" ${step == 2 ? 'aria-current="step"' : ''}><span>2</span>지시문</a></li>
                            <li><a href="${root}/check" ${step == 3 ? 'aria-current="step"' : ''}><span>3</span>사실 확인</a></li>
                            <c:choose>
                                <c:when test="${not empty draft.post}">
                                    <li><a href="${root}/ending" ${step == 4 ? 'aria-current="step"' : ''}><span>4</span>마무리</a></li>
                                    <li><a href="${root}/design" ${step == 5 ? 'aria-current="step"' : ''}><span>5</span>디자인</a></li>
                                </c:when>
                                <c:otherwise>
                                    <li class="locked"><span>4</span>마무리</li>
                                    <li class="locked"><span>5</span>디자인</li>
                                </c:otherwise>
                            </c:choose>
                        </c:when>
                        <c:otherwise>
                            <li class="locked"><span>2</span>지시문</li>
                            <li class="locked"><span>3</span>사실 확인</li>
                            <li class="locked"><span>4</span>마무리</li>
                            <li class="locked"><span>5</span>디자인</li>
                        </c:otherwise>
                    </c:choose>
                </ol>
            </nav>
        </c:if>
    </div>
</header>
<main>
    <jsp:doBody/>
</main>
<c:if test="${not empty draft.category}">
    <form id="backup" hidden>
        <c:forEach items="${draft.backup}" var="item"><input type="hidden" name="${item.name}" value="<c:out value="${item.value}"/>"></c:forEach>
    </form>
</c:if>
<p id="waking" class="notice" role="status" hidden>서버를 깨우는 중입니다. 1분쯤 걸릴 수 있습니다. 쓰던 글은 그대로 있습니다.</p>
<script src="${root}/js/app.js"></script>
</body>
</html>
