<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>页面提示 - 景区门票预约与导览系统</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container" style="max-width: 640px; margin-top: 100px;">
    <div class="card p-5 text-center">
        <h2 class="text-danger">访问出错</h2>
        <p class="text-muted">可能原因：页面不存在、系统异常或没有访问权限。</p>
        <p>${requestScope['javax.servlet.error.message']}</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/">返回首页</a>
    </div>
</div>
</body>
</html>
