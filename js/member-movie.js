document.addEventListener("DOMContentLoaded", function () {
    const audienceId = localStorage.getItem("audienceId");
    if (!audienceId || audienceId === "undefined") {
        layui.use('layer', function(){
            layui.layer.msg('请先登录', {icon: 5}, function(){
                window.location.href = "login.html";
            });
        });
        return;
    }

    fetch("/movie/list?pageNum=1&pageSize=20")
        .then(res => res.json())
        .then(movies => {
            const container = document.getElementById("movieContainer");
            if (!container) return;
            container.innerHTML = "";

            if (!movies || movies.length === 0) {
                container.innerHTML = '<div style="text-align:center;padding:50px;">暂无上映影片</div>';
                return;
            }

            movies.forEach(m => {
                const card = document.createElement("div");
                card.className = "movie-card";
                card.innerHTML = `
                    <div class="movie-poster">
                        <div class="poster-text">${m.movieName}</div>
                    </div>
                    <div class="movie-info">
                        <div class="movie-name">${m.movieName}</div>
                        <div><span class="tag">${m.type}</span><span class="tag">${m.duration} 分钟</span></div>
                        <div class="info-item">导演：${m.director}</div>
                        <div class="info-item" style="color:#ccc; font-size:12px; margin-top:10px;">编号：${m.movieId}</div>
                        <button class="layui-btn buy-btn-fixed" 
                                onclick="goToBuy('${m.movieId}', '${encodeURIComponent(m.movieName)}')">
                            选座购票
                        </button>
                    </div>
                `;
                container.appendChild(card);
            });
        })
        .catch(err => console.error("加载失败:", err));
});

function goToBuy(id, name) {
    location.href = `buy-ticket.html?movieId=${id}&movieName=${name}`;
}