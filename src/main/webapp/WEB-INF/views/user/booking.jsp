<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="填写预约"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<h4 class="mb-3">填写预约信息</h4>
<div class="row">
    <div class="col-md-4">
        <div class="card p-4">
            <h5>${ticket.name}</h5>
            <div class="text-muted">${ticket.scenicName}</div>
            <div class="text-danger fs-3 my-2">¥${ticket.price}</div>
            <table class="table table-sm small">
                <tbody>
                <tr><th>剩余库存</th><td>${ticket.stock} 张</td></tr>
                <tr><th>有效期</th><td>${ticket.validFrom} 至 ${ticket.validTo}</td></tr>
                <tr><th>退票规则</th><td>${ticket.refundRule}</td></tr>
                <tr><th>使用说明</th><td>${ticket.description}</td></tr>
                </tbody>
            </table>
        </div>
    </div>
    <div class="col-md-8">
        <div class="card p-4">
            <form method="post" action="${pageContext.request.contextPath}/user/booking" id="bookingForm">
                <input type="hidden" name="ticketId" value="${ticket.id}">
                <input type="hidden" name="scenicId" value="${ticket.scenicId}">
                <input type="hidden" name="token" value="${token}">
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">预约游览日期</label>
                        <input type="date" class="form-control" name="visitDate" min="${ticket.validFrom}" max="${ticket.validTo}" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">预约数量（1-10 张）</label>
                        <input type="number" class="form-control" name="quantity" min="1" max="10" value="1" required>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">游客姓名</label>
                        <input type="text" class="form-control" name="contactName" maxlength="50" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">手机号</label>
                        <input type="text" class="form-control" name="contactPhone" maxlength="20" pattern="1[3-9][0-9]{9}" required>
                    </div>
                </div>
                <div class="alert alert-info small">
                    提交后请到「我的预约」查看预约编号和核销码。表单令牌仅可使用一次，刷新页面后请重新填写。
                </div>
                <button type="submit" class="btn btn-primary">提交预约</button>
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/user/tickets?scenicId=${ticket.scenicId}">返回</a>
            </form>
        </div>
    </div>
</div>
<script>
    document.getElementById('bookingForm').addEventListener('submit', function (e) {
        var btn = this.querySelector('button[type=submit]');
        btn.disabled = true;
        btn.textContent = '提交中...';
    });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
