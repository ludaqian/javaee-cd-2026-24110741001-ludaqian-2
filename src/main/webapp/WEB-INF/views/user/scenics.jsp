<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="景区信息"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<section class="page-banner"
         style="background-image: linear-gradient(90deg, rgba(12,43,44,.80), rgba(12,43,44,.28)), url('${pageContext.request.contextPath}/images/qinglan-cover.jpg');">
    <div class="banner-body">
        <h3>认识每一处风景</h3>
        <p>地址、开放时间、在售票种和导览路线，都可以在这里提前了解。</p>
    </div>
</section>

<div class="row g-4">
    <c:forEach items="${scenics}" var="s">
        <c:set var="coverImage" value="${s.id eq 2 ? 'bishui-cover.jpg' : 'qinglan-cover.jpg'}"/>
        <div class="col-lg-6">
            <div class="card scenic-card h-100">
                <div class="card-cover">
                    <img src="${pageContext.request.contextPath}/images/${coverImage}" alt="${s.name}封面图">
                    <span class="cover-badge">${s.statusText}</span>
                </div>
                <div class="card-body p-4">
                    <div class="d-flex justify-content-between align-items-start gap-3">
                        <h5 class="mb-2">${s.name}</h5>
                        <span class="soft-tag">${ticketCounts[s.id]} 种票</span>
                    </div>
                    <table class="table table-sm mt-2 mb-3">
                        <tbody>
                        <tr><th style="width:90px">城市</th><td>${s.city}</td></tr>
                        <tr><th>地址</th><td>${s.address}</td></tr>
                        <tr><th>开放时间</th><td>${s.openTime} - ${s.closeTime}</td></tr>
                        </tbody>
                    </table>
                    <p class="small text-muted" style="line-height:1.9;">${s.description}</p>
                    <div class="tag-row">
                        <c:choose>
                            <c:when test="${s.id eq 2}">
                                <span class="soft-tag">亲子友好</span>
                                <span class="soft-tag">观鸟摄影</span>
                                <span class="soft-tag">平缓步道</span>
                            </c:when>
                            <c:otherwise>
                                <span class="soft-tag">登山徒步</span>
                                <span class="soft-tag">云海日出</span>
                                <span class="soft-tag">人文古寺</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="action-row">
                        <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/user/tickets?scenicId=${s.id}">查看门票</a>
                        <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/user/guide?scenicId=${s.id}">查看导览</a>
                        <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/user/notices?scenicId=${s.id}">景区公告</a>
                        <a class="btn btn-outline-secondary btn-sm" target="_blank" rel="noopener"
                           href="https://www.amap.com/search?query=${s.city}${s.name}${s.address}">地图导航</a>
                    </div>
                </div>
            </div>
        </div>
    </c:forEach>
</div>

<div class="tip-panel mt-4">
    <h6>出发前的小提醒</h6>
    <ul>
        <li>建议提前一天查看景区公告，确认天气、闭园维护和活动安排。</li>
        <li>门票库存和可预约日期以购票页实时显示为准，节假日建议尽早预约。</li>
        <li>到达景区后可先在导览页查看推荐路线，按自己的体力和同行人员节奏选择。</li>
    </ul>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
