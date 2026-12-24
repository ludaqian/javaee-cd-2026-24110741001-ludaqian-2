<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="当日核销记录"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">当日核销记录</h4>
    <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/staff/index">返回核销台</a>
</div>
<div class="table-responsive">
    <table class="table table-hover align-middle">
        <thead><tr>
            <th>预约编号</th><th>核销码</th><th>票种</th><th>游客</th><th>数量</th><th>工作人员</th><th>核销时间</th>
        </tr></thead>
        <tbody>
        <c:forEach items="${records}" var="v">
            <tr>
                <td class="small">${v.orderNo}</td><td class="code-box small">${v.verifyCode}</td>
                <td>${v.ticketName}</td><td>${v.contactName}</td><td>${v.quantity}</td>
                <td>${v.verifierName}</td><td>${v.verifyTime}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty records}"><tr><td colspan="7" class="text-center text-muted py-4">今日暂无核销记录</td></tr></c:if>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
