/**
 * 模块C：点赞 / 收藏 AJAX 切换（粉蓝胶囊按钮）
 */
function initPostInteraction(postId) {
    const likeBtn = document.getElementById('btn-like');
    const favoriteBtn = document.getElementById('btn-favorite');
    const likeCount = document.getElementById('like-count');
    const favoriteCount = document.getElementById('favorite-count');

    if (likeBtn) {
        likeBtn.addEventListener('click', () => {
            if (!guardBannedAction()) return;
            toggleInteraction('/api/posts/' + postId + '/like', likeBtn, likeCount, 'liked');
        });
    }

    if (favoriteBtn) {
        favoriteBtn.addEventListener('click', () => {
            if (!guardBannedAction()) return;
            toggleInteraction('/api/posts/' + postId + '/favorite', favoriteBtn, favoriteCount, 'favorited');
        });
    }
}

async function toggleInteraction(url, btn, countEl, stateKey) {
    btn.disabled = true;
    try {
        const resp = await fetch(url, { method: 'POST' });
        const result = await resp.json();
        if (!result.success) {
            alert(result.message || '操作失败');
            return;
        }
        const data = result.data;
        const active = !!data[stateKey];
        if (countEl) {
            countEl.textContent = data.count;
        }
        btn.classList.toggle('active', active);
        const labelSpan = btn.querySelector('span:nth-child(2)');
        if (labelSpan) {
            if (stateKey === 'liked') {
                labelSpan.textContent = active ? '已点赞' : '点赞';
            } else if (stateKey === 'favorited') {
                labelSpan.textContent = active ? '已收藏' : '收藏';
            }
        }
    } catch (err) {
        console.error('interaction toggle failed:', err);
        alert('网络错误，请稍后重试');
    } finally {
        btn.disabled = false;
    }
}
