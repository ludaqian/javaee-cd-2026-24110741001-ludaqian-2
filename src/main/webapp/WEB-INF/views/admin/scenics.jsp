<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="景区管理"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">景区管理</h4>
<div class="table-responsive mb-4">
    <table class="table table-hover align-middle">
        <thead><tr><th>ID</th><th>名称</th><th>城市</th><th>开放时间</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
        <c:forEach items="${scenics}" var="s">
            <tr>
                <td>${s.id}</td><td>${s.name}</td><td>${s.city}</td>
                <td>${s.openTime} - ${s.closeTime}</td>
                <td>${s.statusText}</td>
                <td>
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/scenics?editId=${s.id}">编辑</a>
                    <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/scenics"
                          onsubmit="return confirm('确认删除该景区？存在关联数据时将无法删除。')">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${s.id}">
                        <button class="btn btn-sm btn-outline-danger" type="submit">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<div class="card p-4">
    <h5 class="mb-3">${empty editId ? '新增景区' : '编辑景区'}</h5>
    <c:set var="editing" value="${null}"/>
    <c:forEach items="${scenics}" var="s">
        <c:if test="${s.id eq editId}"><c:set var="editing" value="${s}"/></c:if>
    </c:forEach>
    <form method="post" action="${pageContext.request.contextPath}/admin/scenics">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${empty editing ? 0 : editing.id}">
        <div class="row">
            <div class="col-md-6 mb-3"><label class="form-label">景区名称</label>
                <input class="form-control" name="name" maxlength="100" value="${empty editing ? '' : editing.name}" required></div>
            <div class="col-md-6 mb-3"><label class="form-label">城市</label>
                <input class="form-control" name="city" maxlength="50" value="${empty editing ? '' : editing.city}" required></div>
        </div>
        <div class="mb-3"><label class="form-label">详细地址</label>
            <input class="form-control" name="address" maxlength="200" value="${empty editing ? '' : editing.address}"></div>
        <div class="row">
            <div class="col-md-4 mb-3"><label class="form-label">开放时间</label>
                <input class="form-control" name="openTime" maxlength="20" value="${empty editing ? '08:00' : editing.openTime}" required></div>
            <div class="col-md-4 mb-3"><label class="form-label">闭园时间</label>
                <input class="form-control" name="closeTime" maxlength="20" value="${empty editing ? '17:30' : editing.closeTime}" required></div>
            <div class="col-md-4 mb-3"><label class="form-label">状态</label>
                <select class="form-select" name="status">
                    <option value="1" ${empty editing or editing.status eq 1 ? 'selected' : ''}>开放</option>
                    <option value="0" ${not empty editing and editing.status eq 0 ? 'selected' : ''}>关闭</option>
                </select></div>
        </div>
        <div class="mb-3"><label class="form-label">景区简介</label>
            <textarea class="form-control" name="description" maxlength="1000" rows="3">${empty editing ? '' : editing.description}</textarea></div>
        <button class="btn btn-primary" type="submit">保存</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/scenics">取消编辑</a>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
