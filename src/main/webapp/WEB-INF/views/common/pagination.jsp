<c:if test="${page.totalPages gt 1}">
    <nav aria-label="分页导航">
        <ul class="pagination justify-content-center mt-3">
            <li class="page-item ${page.pageNo le 1 ? 'disabled' : ''}">
                <a class="page-link" href="${baseUrl}?pageNo=${page.pageNo - 1}${extraParams}">上一页</a>
            </li>
            <c:forEach begin="1" end="${page.totalPages}" var="i">
                <li class="page-item ${i eq page.pageNo ? 'active' : ''}">
                    <a class="page-link" href="${baseUrl}?pageNo=${i}${extraParams}">${i}</a>
                </li>
            </c:forEach>
            <li class="page-item ${page.pageNo ge page.totalPages ? 'disabled' : ''}">
                <a class="page-link" href="${baseUrl}?pageNo=${page.pageNo + 1}${extraParams}">下一页</a>
            </li>
        </ul>
    </nav>
    <div class="text-center text-muted small">共 ${page.total} 条记录，第 ${page.pageNo} / ${page.totalPages} 页</div>
</c:if>
