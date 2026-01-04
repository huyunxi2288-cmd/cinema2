layui.use(['layer'], function() {
    // 💡 关键修改：直接读取你截图中的那个 Key
    const memberId = localStorage.getItem("audienceId");

    console.log("检测到登录ID:", memberId); // 你可以在 F12 控制台看到这个输出

    if (!memberId) {
        layer.msg("未检测到登录信息，请重新登录");
        document.getElementById("ticketContainer").innerHTML =
            '<div style="text-align:center;padding:50px;color:#ff5722;">未检测到 audienceId，请确保已成功登录</div>';
        return;
    }

    // 开始加载订单
    loadMemberTickets(memberId);
});

function loadMemberTickets(memberId) {
    const container = document.getElementById("ticketContainer");

    // 调用你 OrderController 里的接口
    fetch(`/order/member/${memberId}?pageNum=1&pageSize=10`)
        .then(res => res.json())
        .then(orders => {
            container.innerHTML = ""; // 清空加载提示

            if (!orders || orders.length === 0) {
                container.innerHTML = '<div style="text-align:center;color:#999;padding:50px;">暂无购票记录</div>';
                return;
            }

            // 按照时间倒序排列，最新的票在最上面
            orders.forEach(order => {
                // 调用你 OrderDetailController 里的详情接口
                fetch(`/orderDetail/info/${order.orderId}`)
                    .then(res => res.json())
                    .then(details => {
                        if (details && details.length > 0) {
                            renderTicketCard(order, details);
                        }
                    });
            });
        })
        .catch(err => {
            console.error(err);
            container.innerHTML = '<div style="text-align:center;color:red;">数据加载失败，请检查后端服务</div>';
        });
}

function renderTicketCard(order, details) {
    const container = document.getElementById("ticketContainer");
    const first = details[0];

    // 座位号处理：把 S409642_1排1座 变成 1排1座
    const seats = details.map(d => {
        return d.商品编号.includes('_') ? d.商品编号.split('_')[1] : d.商品编号;
    }).join(' | ');

    // 电子票 HTML 结构
    const html = `
        <div class="ticket-card" style="animation: fadeInUp 0.5s ease forwards;">
            <div class="ticket-body">
                <div class="movie-title">${first.电影名称}</div>
                <div class="info-row"><span class="info-label">影院影厅:</span>${first.影厅名称}</div>
                <div class="info-row"><span class="info-label">放映时间:</span><b style="color:#333;">${first.放映时间.replace('T', ' ')}</b></div>
                <div class="info-row"><span class="info-label">您的座位:</span><span style="color:#1E9FFF;">${seats}</span></div>
                
                <div class="ticket-price">￥${order.totalAmount}</div>
                <div class="status-tag">${order.orderStatus}</div>
                <div style="margin-top:10px; font-size:11px; color:#ccc;">订单号: ${order.orderId}</div>
            </div>
            <div class="ticket-edge">
                <div style="height:100%; display:flex; align-items:center; justify-content:center;">
                    <i class="layui-icon layui-icon-qrcode" style="font-size:30px; color:#eee;"></i>
                </div>
            </div>
        </div>
    `;
    container.insertAdjacentHTML('beforeend', html);
}