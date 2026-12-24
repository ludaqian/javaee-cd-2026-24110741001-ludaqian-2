<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="景区导览"/>
<c:set var="current" value="${null}"/>
<c:forEach items="${scenics}" var="area">
    <c:if test="${area.id eq scenicId}">
        <c:set var="current" value="${area}"/>
    </c:if>
</c:forEach>
<c:set var="coverImage" value="${scenicId eq 2 ? 'bishui-cover.jpg' : 'qinglan-cover.jpg'}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<section class="page-banner"
         style="background-image: linear-gradient(90deg, rgba(12,43,44,.82), rgba(12,43,44,.30)), url('${pageContext.request.contextPath}/images/${coverImage}');">
    <div class="banner-body">
        <form class="row g-2 align-items-center mb-2" method="get" action="${pageContext.request.contextPath}/user/guide">
            <div class="col-md-4">
                <select class="form-select form-select-sm" name="scenicId" onchange="this.form.submit()" aria-label="选择景区">
                    <c:forEach items="${scenics}" var="s">
                        <option value="${s.id}" ${s.id eq scenicId ? 'selected' : ''}>${s.name}</option>
                    </c:forEach>
                </select>
            </div>
        </form>
        <h3>${empty current ? '景区导览' : current.name}</h3>
        <p>
            <c:if test="${not empty current}">
                ${current.city} · ${current.address} · 开放 ${current.openTime}-${current.closeTime}
            </c:if>
        </p>
        <c:if test="${not empty current}">
            <a class="btn btn-light btn-sm mt-3" target="_blank" rel="noopener"
               href="https://www.amap.com/search?query=${current.city}${current.name}${current.address}">打开地图导航</a>
        </c:if>
    </div>
</section>

<c:if test="${not empty spots}">
    <div class="card map-card">
        <div class="map-canvas">
            <svg viewBox="0 0 800 420" preserveAspectRatio="xMidYMid slice" role="img" aria-label="${current.name}导览示意图">
                <defs>
                    <linearGradient id="mapBg" x1="0" y1="0" x2="1" y2="1">
                        <stop offset="0%" stop-color="#e9f5ef"/>
                        <stop offset="100%" stop-color="#cfe5ee"/>
                    </linearGradient>
                </defs>
                <rect width="800" height="420" fill="url(#mapBg)"/>

                <c:choose>
                    <c:when test="${scenicId eq 2}">
                        <ellipse cx="410" cy="235" rx="300" ry="125" fill="#9ed0df" opacity=".58"/>
                        <ellipse cx="410" cy="235" rx="230" ry="82" fill="#b9e0e8" opacity=".55"/>
                        <path d="M0,330 C120,292 210,350 330,318 C470,280 590,330 800,286 L800,420 L0,420 Z" fill="#9fcaa9" opacity=".55"/>
                        <path d="M70,112 C150,82 220,104 286,82" fill="none" stroke="#7fb58e" stroke-width="8" stroke-linecap="round" opacity=".45"/>
                        <path d="M570,92 C642,70 704,92 760,72" fill="none" stroke="#7fb58e" stroke-width="8" stroke-linecap="round" opacity=".45"/>
                    </c:when>
                    <c:otherwise>
                        <path d="M0,318 C92,236 164,270 246,184 C342,84 420,196 506,138 C610,68 690,164 800,104 L800,420 L0,420 Z" fill="#9fc7bd" opacity=".50"/>
                        <path d="M0,352 C118,286 206,326 318,252 C430,178 520,282 632,220 C704,180 752,206 800,184 L800,420 L0,420 Z" fill="#7fb3a4" opacity=".42"/>
                        <path d="M96,330 C170,286 220,286 286,238 C350,192 414,202 470,174" fill="none" stroke="#e8e0cf" stroke-width="10" stroke-linecap="round" opacity=".75"/>
                    </c:otherwise>
                </c:choose>

                <c:set var="routePoints" value=""/>
                <c:forEach items="${spots}" var="sp" varStatus="vs">
                    <c:choose>
                        <c:when test="${scenicId eq 2 and sp.sortNo eq 1}"><c:set var="mx" value="132"/><c:set var="my" value="236"/></c:when>
                        <c:when test="${scenicId eq 2 and sp.sortNo eq 2}"><c:set var="mx" value="392"/><c:set var="my" value="304"/></c:when>
                        <c:when test="${scenicId eq 2 and sp.sortNo eq 3}"><c:set var="mx" value="642"/><c:set var="my" value="178"/></c:when>
                        <c:when test="${sp.sortNo eq 1}"><c:set var="mx" value="132"/><c:set var="my" value="300"/></c:when>
                        <c:when test="${sp.sortNo eq 2}"><c:set var="mx" value="360"/><c:set var="my" value="154"/></c:when>
                        <c:when test="${sp.sortNo eq 3}"><c:set var="mx" value="612"/><c:set var="my" value="248"/></c:when>
                        <c:otherwise>
                            <c:set var="mx" value="${120 + vs.index * 220}"/>
                            <c:set var="my" value="${230 - (vs.index mod 2) * 82}"/>
                        </c:otherwise>
                    </c:choose>
                    <c:set var="routePoints" value="${routePoints}${mx},${my} "/>
                </c:forEach>
                <polyline class="map-route" points="${routePoints}"/>

                <c:forEach items="${spots}" var="sp" varStatus="vs">
                    <c:choose>
                        <c:when test="${scenicId eq 2 and sp.sortNo eq 1}"><c:set var="mx" value="132"/><c:set var="my" value="236"/></c:when>
                        <c:when test="${scenicId eq 2 and sp.sortNo eq 2}"><c:set var="mx" value="392"/><c:set var="my" value="304"/></c:when>
                        <c:when test="${scenicId eq 2 and sp.sortNo eq 3}"><c:set var="mx" value="642"/><c:set var="my" value="178"/></c:when>
                        <c:when test="${sp.sortNo eq 1}"><c:set var="mx" value="132"/><c:set var="my" value="300"/></c:when>
                        <c:when test="${sp.sortNo eq 2}"><c:set var="mx" value="360"/><c:set var="my" value="154"/></c:when>
                        <c:when test="${sp.sortNo eq 3}"><c:set var="mx" value="612"/><c:set var="my" value="248"/></c:when>
                        <c:otherwise>
                            <c:set var="mx" value="${120 + vs.index * 220}"/>
                            <c:set var="my" value="${230 - (vs.index mod 2) * 82}"/>
                        </c:otherwise>
                    </c:choose>
                    <g class="map-marker" transform="translate(${mx},${my})">
                        <text class="map-label" y="-30">${sp.name}</text>
                        <circle class="marker-core" r="19"/>
                        <text class="marker-num" y="1">${sp.sortNo}</text>
                    </g>
                </c:forEach>
            </svg>
            <div class="map-legend">彩色虚线为推荐游览顺序 · 示意图非精确测绘</div>
        </div>
    </div>
</c:if>

<div class="section-title">
    <div>
        <h5>景点介绍</h5>
        <div class="sub">按推荐顺序认识每个站点，安排适合自己的游览节奏。</div>
    </div>
</div>
<div class="row g-4 mb-4">
    <c:forEach items="${spots}" var="s">
        <div class="col-md-6 col-lg-4">
            <div class="card spot-card h-100">
                <div class="spot-cover">
                    <img src="${pageContext.request.contextPath}/images/spot-${s.id}.jpg"
                         alt="${s.name}风景图"
                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/images/${coverImage}';">
                    <span class="cover-badge">第 ${s.sortNo} 站</span>
                </div>
                <div class="card-body p-4">
                    <div class="d-flex justify-content-between align-items-start gap-2">
                        <h6 class="mb-2 fw-bold">${s.name}</h6>
                        <span class="soft-tag">建议 ${s.suggestTime}</span>
                    </div>
                    <p class="small mb-2" style="line-height:1.8;">${s.description}</p>
                    <div class="map-note">路线提示：${s.mapNote}</div>
                </div>
            </div>
        </div>
    </c:forEach>
</div>

<div class="section-title">
    <div>
        <h5>推荐游览路线</h5>
        <div class="sub">不用赶时间，选一条和同行人节奏匹配的路线。</div>
    </div>
</div>
<div class="row g-4">
    <c:forEach items="${routes}" var="r">
        <div class="col-lg-6">
            <div class="card route-card h-100">
                <div class="d-flex justify-content-between align-items-start gap-3">
                    <div>
                        <h5 class="fw-bold mb-2">${r.name}</h5>
                        <p class="small text-muted mb-0" style="line-height:1.8;">${r.description}</p>
                    </div>
                    <span class="soft-tag">约 ${r.estimatedMinutes} 分钟</span>
                </div>
                <ol class="route-steps">
                    <c:forEach items="${steps[r.id]}" var="sp">
                        <li>
                            <div class="route-step-name">${sp.stepNo}. ${sp.spotName}</div>
                            <div class="route-step-meta">建议停留 ${sp.suggestTime}</div>
                            <div class="route-step-note">${sp.note}；${sp.mapNote}</div>
                        </li>
                    </c:forEach>
                </ol>
            </div>
        </div>
    </c:forEach>
</div>
<c:if test="${empty routes}">
    <div class="alert alert-info">该景区暂未发布导览路线。</div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
