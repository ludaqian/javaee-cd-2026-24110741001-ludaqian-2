<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="公告管理"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">公告管理</h4>
<div class="table-responsive mb-4">
    <table class="table table-hover align-middle">
        <thead><tr><th>ID</th><th>标题</th><th>范围</th><th>状态</th><th>发布时间</th><th>操作</th></tr></thead>
        <tbody>
        <c:forEach items="${notices}" var="n">
            <tr>
                <td>${n.id}</td><td>${n.title}</td><td>${n.scenicName}</td>
                <td>${n.status eq 1 ? '已发布' : '草稿'}</td><td>${n.publishTime}</td>
                <td>
                    <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/notices"
                          onsubmit="return confirm('确认删除该公告？')">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${n.id}">
                        <button class="btn btn-sm btn-outline-danger" type="submit">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<div class="card p-4">
    <h5 class="mb-3">发布公告</h5>
    <form method="post" action="${pageContext.request.contextPath}/admin/notices">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="0">
        <div class="row">
            <div class="col-md-6 mb-3"><label class="form-label">标题</label>
                <input class="form-control" name="title" maxlength="200" required></div>
            <div class="col-md-3 mb-3"><label class="form-label">范围</label>
                <select class="form-select" name="scenicId">
                    <option value="0">全站公告</option>
                    <c:forEach items="${scenics}" var="s"><option value="${s.id}">${s.name}</option></c:forEach>
                </select></div>
            <div class="col-md-3 mb-3"><label class="form-label">状态</label>
                <select class="form-select" name="status">
                    <option value="1">发布</option><option value="0">草稿</option>
                </select></div>
        </div>
        <div class="mb-3"><label class="form-label">内容</label>
            <textarea class="form-control" name="content" maxlength="2000" rows="4"></textarea></div>
        <button class="btn btn-primary" type="submit">保存公告</button>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
