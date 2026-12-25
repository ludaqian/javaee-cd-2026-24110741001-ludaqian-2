<%
    String flashMsg = (String) session.getAttribute("flashMsg");
    String flashError = (String) session.getAttribute("flashError");
    session.removeAttribute("flashMsg");
    session.removeAttribute("flashError");
    pageContext.setAttribute("flashMsg", flashMsg);
    pageContext.setAttribute("flashError", flashError);
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${pageTitle} - 景区门票预约与导览系统</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css">
    <link rel="icon" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' rx='20' fill='%230d6efd'/%3E%3Cpath d='M18 72 L40 42 L54 60 L64 47 L82 72 Z' fill='white'/%3E%3C/svg%3E">
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/">景区门票预约与导览系统</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#nav">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="nav">
            <ul class="navbar-nav me-auto flex-wrap">
                <c:choose>
                    <c:when test="${sessionScope.user.role eq 'ADMIN'}">
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/index">统计概览</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/scenics">景区管理</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/tickets">票种管理</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/orders">订单管理</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/records">核销记录</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/guide">导览管理</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/notices">公告管理</a></li>
                    </c:when>
                    <c:when test="${sessionScope.user.role eq 'STAFF'}">
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/staff/index">核销台</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/staff/records">当日记录</a></li>
                    </c:when>
                    <c:otherwise>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/home">首页</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/scenics">景区</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/tickets">门票</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/guide">导览</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/notices">公告</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/orders">我的预约</a></li>
                    </c:otherwise>
                </c:choose>
            </ul>
            <ul class="navbar-nav">
                <c:if test="${not empty sessionScope.user}">
                    <li class="nav-item"><span class="nav-link">${sessionScope.user.realName}（${sessionScope.user.role}）</span></li>
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/logout">退出</a></li>
                </c:if>
            </ul>
        </div>
    </div>
</nav>

<div class="container pb-5">
    <c:if test="${not empty flashMsg}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            ${flashMsg}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
    <c:if test="${not empty flashError}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            ${flashError}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
