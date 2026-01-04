document.addEventListener("DOMContentLoaded", function () {
    const audienceId = localStorage.getItem("audienceId");
    if (!audienceId || audienceId === "undefined") {
        window.location.href = "login.html";
        return;
    }

    // 路径对齐 Controller: /api/member/info/{id}
    fetch(`/api/member/info/${audienceId}`)
        .then(response => response.json())
        .then(res => {
            console.log("详细用户信息:", res);
            // res 是 ApiResponse, res.data 是 Service 的 Map, res.data.data 是数据库查出的行
            if (res.success && res.data && res.data.success) {
                const user = res.data.data;
                // 修正点：使用你 SQL 语句中查询出来的中文列名
                document.getElementById("userId").innerText = user["观众编号"] || audienceId;
                document.getElementById("userName").innerText = user["昵称"] || "未提供";
            } else {
                console.error("加载失败:", res.message);
                layui.layer.msg(res.message || "用户信息加载失败", {icon: 2});
            }
        })
        .catch(err => {
            console.error("请求失败:", err);
            layui.layer.msg("网络异常，无法获取用户信息", {icon: 2});
        });
});

function logout() {
    layui.layer.confirm('确定退出登录？', {icon:3}, function(index){
        localStorage.clear();
        layui.layer.close(index);
        window.location.href = "login.html";
    });
}