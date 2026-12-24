<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="门票信息"/>
<c:set var="ticketScenic" value="${null}"/>
<c:forEach items="${scenics}" var="area">
    <c:if test="${area.id eq scenicId}">
        <c:set var="ticketScenic" value="${area}"/>
    </c:if>
</c:forEach>
<c:set var="ticketCover" value="${scenicId eq 2 ? 'bishui-cover.jpg' : (scenicId eq 1 ? 'qinglan-cover.jpg' : 'home-hero.jpg')}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<section class="page-banner"
         style="background-image: linear-gradient(90deg, rgba(12,43,44,.82), rgba(12,43,44,.28)), url('${pageContext.request.contextPath}/images/${ticketCover}');">
    <div class="banner-body">
        <h3>${empty ticketScenic ? '挑选适合你的门票' : ticketScenic.name}</h3>
        <p>
            <c:choose>
                <c:when test="${not empty ticketScenic}">
                    ${ticketScenic.city} · ${ticketScenic.address} · ${ticketScenic.openTime}-${ticketScenic.closeTime}
                </c:when>
                <c:otherwise>成人票、优惠票、亲子票和讲解套餐，按出行人数与行程安排选择。</c:otherwise>
            </c:choose>
        </p>
    </div>
</section>

<form class="row g-2 mb-4" method="get" action="${pageContext.request.contextPath}/user/tickets">
    <div class="col-md-4">
        <select class="form-select" name="scenicId">
            <option value="0">全部景区</option>
            <c:forEach items="${scenics}" var="s">
                <option value="${s.id}" ${s.id eq scenicId ? 'selected' : ''}>${s.name}</option>
            </c:forEach>
        </select>
    </div>
    <div class="col-auto">
        <button class="btn btn-primary" type="submit">筛选门票</button>
    </div>
</form>

<div class="row g-4">
    <c:forEach items="${tickets}" var="t">
        <div class="col-md-6 col-lg-4">
            <div class="card h-100">
                <div class="card-body p-4">
                    <div class="d-flex justify-content-between align-items-start gap-2">
                        <div>
                            <h5 class="mb-1">${t.name}</h5>
                            <div class="text-muted small mb-2">${t.scenicName}</div>
                        </div>
                        <span class="soft-tag">${t.statusText}</span>
                    </div>
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <span class="text-danger fs-4 fw-bold">¥${t.price}</span>
                        <span class="badge ${t.stock gt 0 ? 'bg-success' : 'bg-danger'}">剩余 ${t.stock}</span>
                    </div>
                    <table class="table table-sm small mb-3">
                        <tbody>
                        <tr><th style="width:80px">有效期</th><td>${t.validFrom} 至 ${t.validTo}</td></tr>
                        <tr><th>退票规则</th><td>${t.refundRule}</td></tr>
                        <tr><th>使用说明</th><td>${t.description}</td></tr>
                        </tbody>
                    </table>
                    <c:choose>
                        <c:when test="${t.status eq 1 and t.stock gt 0}">
                            <a class="btn btn-primary btn-sm w-100" href="${pageContext.request.contextPath}/user/booking?ticketId=${t.id}">立即预约</a>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-secondary btn-sm w-100" disabled>暂不可预约</button>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </c:forEach>
</div>
<c:if test="${empty tickets}">
    <div class="alert alert-info">暂无可预约门票，请稍后再试。</div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
