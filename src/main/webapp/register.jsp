<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="游客注册"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="auth-shell">
    <div class="auth-card">
        <section class="auth-visual"
                 style="background-image: url('${pageContext.request.contextPath}/images/bishui-cover.jpg');">
            <h3>从一次预约开始，遇见好风景</h3>
            <p>注册后即可在线购票、管理订单、获取核销码并查看景区导览路线。</p>
        </section>
        <section class="auth-form">
            <h3>游客注册</h3>
            <div class="auth-sub">填写以下信息，完成后即可登录</div>

            <c:if test="${not empty flashError}">
                <div class="alert alert-danger">${flashError}</div>
                <c:remove var="flashError" scope="session"/>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/register">
                <div class="mb-3">
                    <label class="form-label">登录账号（4-30 位字母、数字或下划线）</label>
                    <input type="text" class="form-control" name="username" maxlength="30" required>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">密码（至少 6 位）</label>
                        <input type="password" class="form-control" name="password" maxlength="64" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">确认密码</label>
                        <input type="password" class="form-control" name="confirm" maxlength="64" required>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">真实姓名</label>
                        <input type="text" class="form-control" name="realName" maxlength="50" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">手机号</label>
                        <input type="text" class="form-control" name="phone" maxlength="20" required>
                    </div>
                </div>
                <button type="submit" class="btn btn-primary w-100">注册</button>
            </form>
            <div class="text-center mt-3 small">
                <a href="${pageContext.request.contextPath}/login">已有账号，返回登录</a>
            </div>
        </section>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
