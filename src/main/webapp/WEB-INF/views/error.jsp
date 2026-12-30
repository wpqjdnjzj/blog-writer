<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<t:layout title="오류">
    <h1>${status == 404 ? '찾을 수 없는 주소입니다' : '요청을 처리하지 못했습니다'}</h1>
    <p class="lead">${status == 404 ? '주소가 맞는지 확인해 주세요.' : '잠시 뒤 다시 시도해 주세요. 쓰던 글은 첫 화면에서 이어서 쓸 수 있습니다.'}</p>
    <a class="button primary" href="${pageContext.request.contextPath}/">첫 화면으로</a>
</t:layout>
