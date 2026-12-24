<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="核销记录"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">核销记录</h4>
<form class="row g-2 mb-3" method="get" action="${pageContext.request.contextPath}/admin/records">
    <div class="col-md-3">
        <select class="form-select" name="scenicId">
            <option value="0">全部景区</option>
            <c:forEach items="${scenics}" var="s">
                <option value="${s.id}" ${s.id eq scenicId ? 'selected' : ''}>${s.name}</option>
            </c:forEach>
        </select>
    </div>
    <div class="col-md-3"><input class="form-control" type="date" name="dateFrom" value="${dateFrom}"></div>
    <div class="col-md-3"><input class="form-control" type="date" name="dateTo" value="${dateTo}"></div>
    <div class="col-auto"><button class="btn btn-primary" type="submit">筛选</button></div>
</form>

<div class="table-responsive">
    <table class="table table-hover align-middle">
        <thead><tr>
            <th>ID</th><th>预约编号</th><th>核销码</th><th>景区</th><th>票种</th>
            <th>游客</th><th>数量</th><th>工作人员</th><th>核销时间</th>
        </tr></thead>
        <tbody>
        <c:forEach items="${page.data}" var="v">
            <tr>
                <td>${v.id}</td><td class="small">${v.orderNo}</td><td class="code-box small">${v.verifyCode}</td>
                <td>${v.scenicName}</td><td>${v.ticketName}</td><td>${v.contactName}</td>
                <td>${v.quantity}</td><td>${v.verifierName}</td><td>${v.verifyTime}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.data}"><tr><td colspan="9" class="text-center text-muted py-4">暂无核销记录</td></tr></c:if>
        </tbody>
    </table>
</div>

<c:set var="baseUrl" value="${pageContext.request.contextPath}/admin/records"/>
<c:set var="extraParams" value="&scenicId=${scenicId}&dateFrom=${dateFrom}&dateTo=${dateTo}"/>
<%@ include file="/WEB-INF/views/common/pagination.jsp" %>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
