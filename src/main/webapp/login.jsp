<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="登录"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="auth-shell">
    <div class="auth-card">
        <section class="auth-visual"
                 style="background-image: url('${pageContext.request.contextPath}/images/home-hero.jpg');">
            <h3>把山水和晚风，留进下一次出发</h3>
            <p>登录后管理预约、查看核销码、跟随推荐路线轻松游览。</p>
        </section>
        <section class="auth-form">
            <h3>欢迎回来</h3>
            <div class="auth-sub">登录景区门票预约与导览系统</div>

            <c:if test="${not empty flashMsg}">
                <div class="alert alert-success">${flashMsg}</div>
                <c:remove var="flashMsg" scope="session"/>
            </c:if>
            <c:if test="${not empty flashError}">
                <div class="alert alert-danger">${flashError}</div>
                <c:remove var="flashError" scope="session"/>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/login">
                <div class="mb-3">
                    <label class="form-label">账号</label>
                    <input type="text" class="form-control" name="username" maxlength="30"
                           value="${fn:escapeXml(param.username)}" required autofocus>
                </div>
                <div class="mb-3">
                    <label class="form-label">密码</label>
                    <input type="password" class="form-control" name="password" maxlength="64" required>
                </div>
                <button type="submit" class="btn btn-primary w-100">登录</button>
            </form>

            <div class="d-flex justify-content-between mt-3 small">
                <a href="${pageContext.request.contextPath}/register">注册游客账号</a>
                <a href="${pageContext.request.contextPath}/index.jsp">返回首页</a>
            </div>

            <div class="demo-account mt-4">
                <strong>演示账号</strong><br>
                游客：tourist / 123456<br>
                管理员：admin / 123456<br>
                核销员：staff / 123456
            </div>
        </section>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
