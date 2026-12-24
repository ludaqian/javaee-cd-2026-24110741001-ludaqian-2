<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="统计概览"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">运营统计概览</h4>
<div class="row g-3 mb-4">
    <div class="col-md-3"><div class="card p-4 text-center"><div class="stat-value">${stats.total}</div><div class="text-muted">订单总数</div></div></div>
    <div class="col-md-3"><div class="card p-4 text-center"><div class="stat-value">${stats.pending}</div><div class="text-muted">待使用（预约数）</div></div></div>
    <div class="col-md-3"><div class="card p-4 text-center"><div class="stat-value">${stats.used}</div><div class="text-muted">已核销</div></div></div>
    <div class="col-md-3"><div class="card p-4 text-center"><div class="stat-value">${stats.canceled}</div><div class="text-muted">已取消</div></div></div>
</div>
<div class="row g-3 mb-4">
    <div class="col-md-3"><div class="card p-4 text-center"><div class="stat-value">${stats.expired}</div><div class="text-muted">已过期</div></div></div>
    <div class="col-md-3"><div class="card p-4 text-center"><div class="stat-value">${stats.stock}</div><div class="text-muted">剩余库存</div></div></div>
    <div class="col-md-3"><div class="card p-4 text-center"><div class="stat-value">${stats.sold}</div><div class="text-muted">已售门票张数</div></div></div>
    <div class="col-md-3"><div class="card p-4 text-center"><div class="stat-value">${stats.userCount}</div><div class="text-muted">注册用户数</div></div></div>
</div>

<div class="card p-4">
    <h5>快捷操作</h5>
    <a class="btn btn-primary m-1" href="${pageContext.request.contextPath}/admin/scenics">管理景区</a>
    <a class="btn btn-primary m-1" href="${pageContext.request.contextPath}/admin/tickets">管理票种与库存</a>
    <a class="btn btn-primary m-1" href="${pageContext.request.contextPath}/admin/orders">查看预约订单</a>
    <a class="btn btn-primary m-1" href="${pageContext.request.contextPath}/admin/records">查看核销记录</a>
    <a class="btn btn-primary m-1" href="${pageContext.request.contextPath}/admin/guide">维护导览内容</a>
    <a class="btn btn-primary m-1" href="${pageContext.request.contextPath}/admin/notices">发布公告</a>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
