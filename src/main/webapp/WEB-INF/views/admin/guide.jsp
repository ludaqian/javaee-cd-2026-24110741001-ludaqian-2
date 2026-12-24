<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="导览管理"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">导览管理</h4>
<form class="row g-2 mb-4" method="get" action="${pageContext.request.contextPath}/admin/guide">
    <div class="col-md-4">
        <select class="form-select" name="scenicId" onchange="this.form.submit()">
            <c:forEach items="${scenics}" var="s">
                <option value="${s.id}" ${s.id eq scenicId ? 'selected' : ''}>${s.name}</option>
            </c:forEach>
        </select>
    </div>
</form>

<h5>景点管理</h5>
<div class="table-responsive mb-3">
    <table class="table table-sm table-hover">
        <thead><tr><th>ID</th><th>顺序</th><th>名称</th><th>建议时长</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
        <c:forEach items="${spots}" var="s">
            <tr><td>${s.id}</td><td>${s.sortNo}</td><td>${s.name}</td><td>${s.suggestTime}</td>
                <td>${s.status eq 1 ? '显示' : '隐藏'}</td>
                <td>
                    <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/guide">
                        <input type="hidden" name="action" value="delete"><input type="hidden" name="type" value="spot">
                        <input type="hidden" name="id" value="${s.id}"><input type="hidden" name="scenicId" value="${scenicId}">
                        <button class="btn btn-sm btn-outline-danger" type="submit">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<div class="card p-3 mb-4">
    <form method="post" action="${pageContext.request.contextPath}/admin/guide" class="row g-2">
        <input type="hidden" name="action" value="spotSave"><input type="hidden" name="scenicId" value="${scenicId}">
        <div class="col-md-2"><input class="form-control" name="name" maxlength="100" placeholder="景点名称" required></div>
        <div class="col-md-2"><input class="form-control" name="suggestTime" maxlength="50" placeholder="建议时长"></div>
        <div class="col-md-2"><input class="form-control" name="mapNote" maxlength="300" placeholder="地图说明"></div>
        <div class="col-md-1"><input class="form-control" type="number" name="sortNo" value="1" min="0"></div>
        <div class="col-md-1"><select class="form-select" name="status"><option value="1">显示</option><option value="0">隐藏</option></select></div>
        <div class="col-md-3"><input class="form-control" name="description" maxlength="1000" placeholder="景点介绍"></div>
        <div class="col-auto"><button class="btn btn-primary btn-sm" type="submit">新增景点</button></div>
    </form>
</div>

<h5>游览路线管理</h5>
<div class="table-responsive mb-3">
    <table class="table table-sm table-hover">
        <thead><tr><th>ID</th><th>顺序</th><th>路线名称</th><th>预计分钟</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
        <c:forEach items="${routes}" var="r">
            <tr><td>${r.id}</td><td>${r.sortNo}</td><td>${r.name}</td><td>${r.estimatedMinutes}</td>
                <td>${r.status eq 1 ? '显示' : '隐藏'}</td>
                <td>
                    <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/guide">
                        <input type="hidden" name="action" value="delete"><input type="hidden" name="type" value="route">
                        <input type="hidden" name="id" value="${r.id}"><input type="hidden" name="scenicId" value="${scenicId}">
                        <button class="btn btn-sm btn-outline-danger" type="submit">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<div class="card p-3 mb-4">
    <form method="post" action="${pageContext.request.contextPath}/admin/guide" class="row g-2">
        <input type="hidden" name="action" value="routeSave"><input type="hidden" name="scenicId" value="${scenicId}">
        <div class="col-md-2"><input class="form-control" name="name" maxlength="100" placeholder="路线名称" required></div>
        <div class="col-md-1"><input class="form-control" type="number" name="estimatedMinutes" value="120" min="0"></div>
        <div class="col-md-1"><input class="form-control" type="number" name="sortNo" value="1" min="0"></div>
        <div class="col-md-1"><select class="form-select" name="status"><option value="1">显示</option><option value="0">隐藏</option></select></div>
        <div class="col-md-4"><input class="form-control" name="description" maxlength="1000" placeholder="路线说明与游览建议"></div>
        <div class="col-auto"><button class="btn btn-primary btn-sm" type="submit">新增路线</button></div>
    </form>
</div>

<h5>路线站点</h5>
<c:forEach items="${routes}" var="r">
    <div class="card p-3 mb-3">
        <strong>${r.name}</strong>
        <ol class="list-unstyled mt-2">
            <c:forEach items="${steps[r.id]}" var="sp">
                <li class="small">第 ${sp.stepNo} 站：${sp.spotName} —— ${sp.note}
                    <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/guide">
                        <input type="hidden" name="action" value="delete"><input type="hidden" name="type" value="routeSpot">
                        <input type="hidden" name="id" value="${sp.id}"><input type="hidden" name="scenicId" value="${scenicId}">
                        <button class="btn btn-sm btn-outline-danger py-0 px-1" type="submit">移除</button>
                    </form>
                </li>
            </c:forEach>
        </ol>
        <form method="post" action="${pageContext.request.contextPath}/admin/guide" class="row g-2">
            <input type="hidden" name="action" value="routeSpotAdd"><input type="hidden" name="scenicId" value="${scenicId}">
            <input type="hidden" name="routeId" value="${r.id}">
            <div class="col-md-3"><select class="form-select" name="spotId">
                <c:forEach items="${spots}" var="s"><option value="${s.id}">${s.name}</option></c:forEach>
            </select></div>
            <div class="col-md-1"><input class="form-control" type="number" name="stepNo" value="1" min="1" max="99"></div>
            <div class="col-md-5"><input class="form-control" name="note" maxlength="300" placeholder="该站提示"></div>
            <div class="col-auto"><button class="btn btn-outline-primary btn-sm" type="submit">添加站点</button></div>
        </form>
    </div>
</c:forEach>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
