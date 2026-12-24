<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="游客首页"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<section class="hero hero-photo mb-4"
         style="background-image: linear-gradient(90deg, rgba(13,43,45,.80), rgba(13,43,45,.34)), url('${pageContext.request.contextPath}/images/home-hero.jpg');">
    <div class="hero-content">
        <span class="hero-kicker">把忙碌暂停，去山里和湖边喘口气</span>
        <h2>你好，${empty sessionScope.user.realName ? sessionScope.user.username : sessionScope.user.realName}</h2>
        <p>门票预约、核销码、景区导览和出行提示都在这里。选一个好天气，带着轻松的心情出发吧。</p>
        <div class="hero-actions">
            <a class="btn btn-light" href="${pageContext.request.contextPath}/user/tickets">挑选门票</a>
            <a class="btn btn-outline-light" href="${pageContext.request.contextPath}/user/guide">查看导览路线</a>
            <a class="btn btn-outline-light" href="${pageContext.request.contextPath}/user/orders">我的预约</a>
        </div>
    </div>
</section>

<div class="row g-3 mb-4">
    <div class="col-6 col-lg-3">
        <div class="card stat-card">
            <div class="stat-value">${myOrders}</div>
            <div class="stat-label">我的预约</div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card stat-card">
            <div class="stat-value">${myPending}</div>
            <div class="stat-label">待使用</div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card stat-card">
            <div class="stat-value">${fn:length(scenics)}</div>
            <div class="stat-label">可预约景区</div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card stat-card">
            <div class="stat-value">${fn:length(notices)}</div>
            <div class="stat-label">最新公告</div>
        </div>
    </div>
</div>

<div class="section-title">
    <div>
        <h4>热门景区</h4>
        <div class="sub">山水、云海、栈道与晚风，挑一个适合今天的目的地。</div>
    </div>
    <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/user/scenics">查看全部</a>
</div>

<div class="row g-4">
    <c:forEach items="${scenics}" var="s">
        <c:set var="coverImage" value="${s.id eq 2 ? 'bishui-cover.jpg' : 'qinglan-cover.jpg'}"/>
        <div class="col-md-6">
            <div class="card scenic-card h-100">
                <div class="card-cover">
                    <img src="${pageContext.request.contextPath}/images/${coverImage}" alt="${s.name}风景图">
                    <span class="cover-badge">${s.statusText}</span>
                    <span class="cover-location">${s.city} · ${s.address}</span>
                </div>
                <div class="card-body p-4">
                    <h5 class="mb-2">${s.name}</h5>
                    <p class="scenic-meta mb-2">开放时间 ${s.openTime} - ${s.closeTime}</p>
                    <p class="small text-muted mb-3" style="line-height:1.8;">${s.description}</p>
                    <div class="tag-row">
                        <c:choose>
                            <c:when test="${s.id eq 2}">
                                <span class="soft-tag">亲子观鸟</span>
                                <span class="soft-tag">环湖散步</span>
                                <span class="soft-tag">日落栈道</span>
                            </c:when>
                            <c:otherwise>
                                <span class="soft-tag">云海日出</span>
                                <span class="soft-tag">森林徒步</span>
                                <span class="soft-tag">古寺静心</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="action-row">
                        <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/user/tickets?scenicId=${s.id}">查看门票</a>
                        <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/user/guide?scenicId=${s.id}">导览路线</a>
                        <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/user/notices?scenicId=${s.id}">景区公告</a>
                    </div>
                </div>
            </div>
        </div>
    </c:forEach>
</div>

<c:if test="${not empty notices}">
    <div class="section-title">
        <div>
            <h4>出行提示与公告</h4>
            <div class="sub">出发前看一眼，避免闭园、天气和交通变化影响行程。</div>
        </div>
    </div>
    <div class="card notice-card">
        <c:forEach items="${notices}" var="n">
            <div class="notice-item">
                <div>
                    <span class="notice-title">${n.title}</span>
                    <span class="notice-time">${n.publishTime}</span>
                </div>
                <div class="notice-content">${n.content}</div>
            </div>
        </c:forEach>
    </div>
</c:if>

<div class="tip-panel mt-4">
    <h6>温馨出行提示</h6>
    <ul>
        <li>预约成功后可在「我的预约」中查看核销码，入园当天请携带购票时登记的有效证件。</li>
        <li>山区早晚温差较大，建议穿防滑鞋并准备薄外套；湿地水边蚊虫较多，可携带驱蚊用品。</li>
        <li>如行程变化，请在退票规则允许的时间内取消预约，让库存留给更需要的游客。</li>
    </ul>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
