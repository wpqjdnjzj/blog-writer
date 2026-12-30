<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="메모" step="${1}">
    <h1>${draft.category.label} 메모</h1>
    <p class="lead">모르는 칸은 비워 두세요. 비운 내용은 글에서 언급하지 않도록 AI에게 전합니다.
        <a href="${root}/">종류 바꾸기</a></p>

    <c:if test="${not empty missing}">
        <p class="alert" role="alert">필수 칸을 적어 주세요.</p>
    </c:if>

    <form method="post" action="${root}/memo">
        <c:forEach items="${sections}" var="section" varStatus="status">
            <fieldset>
                <legend>${section.title}</legend>
                <c:if test="${not empty section.note}"><p class="help">${section.note}</p></c:if>
                <div class="fields">
                    <c:forEach items="${section.fields}" var="field">
                        <c:set var="lacking" value="${not empty missing and missing.contains(field.id)}"/>
                        <div class="field ${field.size}">
                            <label for="f-${field.id}">${field.label}<c:if test="${field.required}"> <em>필수</em></c:if></label>
                            <c:choose>
                                <c:when test="${field.size == 'long'}">
                                    <textarea id="f-${field.id}" name="${field.id}" rows="3" maxlength="1000"
                                              placeholder="${field.placeholder}"><c:out value="${draft.values[field.id]}"/></textarea>
                                </c:when>
                                <c:otherwise>
                                    <input id="f-${field.id}" name="${field.id}" type="text" maxlength="1000"
                                           placeholder="${field.placeholder}" value="<c:out value="${draft.values[field.id]}"/>"
                                           ${lacking ? 'aria-invalid="true"' : ''} ${field.required ? 'required' : ''}>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </c:forEach>
                    <c:if test="${status.last}">
                        <div class="field half">
                            <label for="nickname">닉네임</label>
                            <input id="nickname" name="nickname" type="text" maxlength="20" placeholder="글 첫머리에 쓸 이름"
                                   value="<c:out value="${draft.nickname}"/>">
                        </div>
                    </c:if>
                </div>
            </fieldset>
        </c:forEach>
        <div class="bar">
            <button class="button primary">다음: 지시문 만들기</button>
        </div>
    </form>
</t:layout>
