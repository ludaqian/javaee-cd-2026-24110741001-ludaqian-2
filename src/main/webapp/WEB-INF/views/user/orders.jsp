<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="我的预约"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">我的预约</h4>
<form class="row g-2 mb-3" method="get" action="${pageContext.request.contextPath}/user/orders">
    <div class="col-md-3">
        <select class="form-select" name="status">
            <option value="0" ${status eq 0 ? 'selected' : ''}>全部状态</option>
            <option value="1" ${status eq 1 ? 'selected' : ''}>待使用</option>
            <option value="2" ${status eq 2 ? 'selected' : ''}>已核销</option>
            <option value="3" ${status eq 3 ? 'selected' : ''}>已取消</option>
            <option value="4" ${status eq 4 ? 'selected' : ''}>已过期</option>
        </select>
    </div>
    <div class="col-auto"><button class="btn btn-primary" type="submit">筛选</button></div>
</form>

<div class="table-responsive">
    <table class="table table-hover align-middle">
        <thead><tr>
            <th>预约编号</th><th>景区 / 票种</th><th>游览日期</th><th>数量</th>
            <th>金额</th><th>状态</th><th>核销码</th><th>操作</th>
        </tr></thead>
        <tbody>
        <c:forEach items="${page.data}" var="o">
            <tr>
                <td class="small">${o.orderNo}<br><span class="text-muted">${o.createTime}</span></td>
                <td>${o.scenicName}<br><span class="text-muted small">${o.ticketName}</span></td>
                <td>${o.visitDate}</td>
                <td>${o.quantity}</td>
                <td>¥${o.totalAmount}</td>
                <td><span class="status-${o.status}">${o.statusText}</span></td>
                <td class="code-box">${o.verifyCode}</td>
                <td>
                    <c:if test="${o.status eq 1}">
                        <form method="post" action="${pageContext.request.contextPath}/user/order/cancel"
                              onsubmit="return confirm('确认取消该预约吗？取消后将恢复库存。')">
                            <input type="hidden" name="orderId" value="${o.id}">
                            <button class="btn btn-outline-danger btn-sm" type="submit">取消预约</button>
                        </form>
                    </c:if>
                    <c:if test="${o.status ne 1}"><span class="text-muted small">—</span></c:if>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.data}">
            <tr><td colspan="8" class="text-center text-muted py-4">暂无预约记录</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<c:set var="baseUrl" value="${pageContext.request.contextPath}/user/orders"/>
<c:set var="extraParams" value="&status=${status}"/>
<%@ include file="/WEB-INF/views/common/pagination.jsp" %>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
