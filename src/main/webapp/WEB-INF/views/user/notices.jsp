<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="公告与提示"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">公告与温馨提示</h4>
<div class="row g-3">
    <c:forEach items="${notices}" var="n">
        <div class="col-md-8">
            <div class="card p-4">
                <div class="d-flex justify-content-between">
                    <h5>${n.title}</h5>
                    <span class="text-muted small">${n.publishTime}</span>
                </div>
                <div class="small text-muted mb-2">${n.scenicName}</div>
                <div>${n.content}</div>
            </div>
        </div>
    </c:forEach>
</div>
<c:if test="${empty notices}">
    <div class="alert alert-info">暂无公告。</div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
