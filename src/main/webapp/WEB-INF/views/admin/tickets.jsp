<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="票种管理"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">票种管理</h4>
<div class="table-responsive mb-4">
    <table class="table table-hover align-middle">
        <thead><tr>
            <th>ID</th><th>景区</th><th>票种</th><th>价格</th><th>库存</th><th>有效期</th><th>状态</th><th>操作</th>
        </tr></thead>
        <tbody>
        <c:forEach items="${tickets}" var="t">
            <tr>
                <td>${t.id}</td><td>${t.scenicName}</td><td>${t.name}</td>
                <td>¥${t.price}</td><td>${t.stock}</td>
                <td class="small">${t.validFrom}<br>至 ${t.validTo}</td>
                <td>${t.statusText}</td>
                <td>
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/tickets?editId=${t.id}">编辑</a>
                    <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/tickets">
                        <input type="hidden" name="action" value="${t.status eq 1 ? 'off' : 'on'}">
                        <input type="hidden" name="id" value="${t.id}">
                        <button class="btn btn-sm btn-outline-secondary" type="submit">${t.status eq 1 ? '下架' : '上架'}</button>
                    </form>
                    <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/tickets"
                          onsubmit="return confirm('确认删除该票种？存在订单关联时无法删除。')">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${t.id}">
                        <button class="btn btn-sm btn-outline-danger" type="submit">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<div class="card p-4">
    <h5 class="mb-3">${empty editId ? '新增票种' : '编辑票种'}</h5>
    <c:set var="editing" value="${null}"/>
    <c:forEach items="${tickets}" var="t">
        <c:if test="${t.id eq editId}"><c:set var="editing" value="${t}"/></c:if>
    </c:forEach>
    <form method="post" action="${pageContext.request.contextPath}/admin/tickets">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${empty editing ? 0 : editing.id}">
        <div class="row">
            <div class="col-md-6 mb-3"><label class="form-label">所属景区</label>
                <select class="form-select" name="scenicId">
                    <c:forEach items="${scenics}" var="s">
                        <option value="${s.id}" ${not empty editing and editing.scenicId eq s.id ? 'selected' : ''}>${s.name}</option>
                    </c:forEach>
                </select></div>
            <div class="col-md-6 mb-3"><label class="form-label">票种名称</label>
                <input class="form-control" name="name" maxlength="100" value="${empty editing ? '' : editing.name}" required></div>
        </div>
        <div class="row">
            <div class="col-md-3 mb-3"><label class="form-label">票价（元）</label>
                <input class="form-control" name="price" maxlength="10" value="${empty editing ? '0.00' : editing.price}" required></div>
            <div class="col-md-3 mb-3"><label class="form-label">库存</label>
                <input class="form-control" name="stock" type="number" min="0" value="${empty editing ? 0 : editing.stock}" required></div>
            <div class="col-md-3 mb-3"><label class="form-label">可预约开始</label>
                <input class="form-control" name="validFrom" type="date" value="${empty editing ? '' : editing.validFrom}" required></div>
            <div class="col-md-3 mb-3"><label class="form-label">可预约结束</label>
                <input class="form-control" name="validTo" type="date" value="${empty editing ? '' : editing.validTo}" required></div>
        </div>
        <div class="mb-3"><label class="form-label">退票规则</label>
            <input class="form-control" name="refundRule" maxlength="500" value="${empty editing ? '' : editing.refundRule}"></div>
        <div class="mb-3"><label class="form-label">使用说明</label>
            <textarea class="form-control" name="description" maxlength="500" rows="2">${empty editing ? '' : editing.description}</textarea></div>
        <div class="mb-3"><label class="form-label">状态</label>
            <select class="form-select" name="status">
                <option value="1" ${empty editing or editing.status eq 1 ? 'selected' : ''}>上架</option>
                <option value="0" ${not empty editing and editing.status eq 0 ? 'selected' : ''}>下架</option>
            </select></div>
        <button class="btn btn-primary" type="submit">保存</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/tickets">取消编辑</a>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
