<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="核销台"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="row">
    <div class="col-md-5">
        <div class="card p-4">
            <h4 class="mb-3">门票核销</h4>
            <form method="post" action="${pageContext.request.contextPath}/staff/verify" id="verifyForm">
                <div class="mb-3">
                    <label class="form-label">预约编号或核销码</label>
                    <input class="form-control code-box" name="code" maxlength="40" placeholder="例如 VC20261222103012A3F9C2D1" required autofocus>
                </div>
                <div class="alert alert-warning small">
                    本系统采用整单核销：一次核销该订单全部门票。重复核销、已取消、非本景区和过期订单均会被拒绝。
                </div>
                <button class="btn btn-success w-100" type="submit">确认核销</button>
            </form>
            <div class="mt-3 text-end"><a href="${pageContext.request.contextPath}/staff/records">查看当日全部记录</a></div>
        </div>
    </div>
    <div class="col-md-7">
        <div class="card p-4">
            <div class="d-flex justify-content-between">
                <h5>当日核销记录</h5>
                <span class="badge bg-primary">共 ${todayCount} 条</span>
            </div>
            <div class="table-responsive">
                <table class="table table-sm table-hover mt-2">
                    <thead><tr><th>预约编号</th><th>核销码</th><th>票种</th><th>数量</th><th>时间</th></tr></thead>
                    <tbody>
                    <c:forEach items="${records}" var="v">
                        <tr><td class="small">${v.orderNo}</td><td class="code-box small">${v.verifyCode}</td>
                            <td>${v.ticketName}</td><td>${v.quantity}</td><td>${v.verifyTime}</td></tr>
                    </c:forEach>
                    <c:if test="${empty records}"><tr><td colspan="5" class="text-center text-muted py-3">今日暂无核销记录</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<script>
    document.getElementById('verifyForm').addEventListener('submit', function () {
        var btn = this.querySelector('button[type=submit]');
        btn.disabled = true;
        btn.textContent = '核销中...';
    });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
