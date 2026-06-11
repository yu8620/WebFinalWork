/**
 * 模块C：回复与互动 - AJAX回复 + 表情包 + @提及联想 + 编辑/删除
 */

const EMOJI_LIST = [
    '😀', '😂', '🥰', '😎', '🤔', '😅', '😭', '😡',
    '👍', '👎', '👏', '🙏', '💪', '❤️', '🔥', '⭐',
    '🎉', '💯', '✅', '❌', '👀', '🙈', '🤝', '☕'
];

const MAX_REPLY_IMAGES = 3;
const IMG_TAG_REGEX = /<img[^>]+src=["']([^"']+)["'][^>]*>/gi;
const ALLOWED_IMG_SRC_REGEX = /^\/(static\/)?uploads\/[\w.-]+$/;

const HONOR_BADGE_META = {
    'badge-star': { icon: '🏅', label: '纪念徽章' }
};

let replyPostId = 0;
let replyCurrentUsername = '';
let replyCurrentUserId = 0;
let replyCanModerate = false;
let replyBounty = { canAdopt: false, rewardPoints: 0, postAuthorId: 0 };

function initReplySystem(postId, currentUsername, currentUserId, canModerateReplies, bountyContext) {
    replyPostId = postId;
    replyCurrentUsername = currentUsername || '';
    replyCurrentUserId = currentUserId || 0;
    replyCanModerate = !!canModerateReplies;
    replyBounty = bountyContext || { canAdopt: false, rewardPoints: 0, postAuthorId: 0 };

    const replyList = document.getElementById('reply-list');
    const replyForm = document.getElementById('reply-form');
    const contentInput = document.getElementById('reply-content');
    const parentIdInput = document.getElementById('parent-id');
    const replyTargetBar = document.getElementById('reply-target-bar');
    const replyTargetText = document.getElementById('reply-target-text');
    const cancelReplyBtn = document.getElementById('cancel-reply-btn');
    const emojiPicker = document.getElementById('emoji-picker');
    const errorBox = document.getElementById('reply-error');
    const imageSection = document.getElementById('reply-image-section');
    const imageInput = document.getElementById('reply-image-input');
    const imageBtn = document.getElementById('reply-image-btn');
    const imagePreview = document.getElementById('reply-image-preview');

    let pendingImages = [];
    let mentionDropdown = null;
    let mentionActiveIdx = -1;
    let mentionSuggestions = [];

    if (!replyForm || !contentInput) return;

    function isNestedReply() {
        return !!parentIdInput.value;
    }

    function canManageReply(reply) {
        return replyCurrentUserId && (reply.userId === replyCurrentUserId || replyCanModerate);
    }

    function toggleImageSection() {
        if (!imageSection) return;
        if (isNestedReply()) {
            imageSection.classList.add('d-none');
            clearPendingImages();
        } else {
            imageSection.classList.remove('d-none');
        }
    }

    function clearPendingImages() {
        pendingImages = [];
        if (imagePreview) imagePreview.innerHTML = '';
        if (imageInput) imageInput.value = '';
    }

    function renderImagePreview() {
        if (!imagePreview) return;
        imagePreview.innerHTML = pendingImages.map((url, idx) =>
            '<div class="reply-image-preview-item">'
            + '<img src="' + escapeAttr(url) + '" alt="预览">'
            + '<button type="button" class="remove-img" data-idx="' + idx + '" title="移除">×</button>'
            + '</div>'
        ).join('');
    }

    function buildContentWithImages(text) {
        let content = text;
        pendingImages.forEach(url => {
            content += '<img src="' + url + '" class="reply-img">';
        });
        return content;
    }

    function extractImageUrls(content) {
        const urls = [];
        let match;
        IMG_TAG_REGEX.lastIndex = 0;
        while ((match = IMG_TAG_REGEX.exec(content)) !== null) {
            if (ALLOWED_IMG_SRC_REGEX.test(match[1])) {
                urls.push(match[1]);
            }
        }
        return urls;
    }

    function stripImages(content) {
        return (content || '').replace(IMG_TAG_REGEX, '').trim();
    }

    function rebuildContent(text, imageUrls) {
        let content = text || '';
        (imageUrls || []).forEach(url => {
            content += '<img src="' + url + '" class="reply-img">';
        });
        return content;
    }

    if (emojiPicker) {
        EMOJI_LIST.forEach(emoji => {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'emoji-btn';
            btn.textContent = emoji;
            btn.addEventListener('click', () => {
                contentInput.value += emoji;
                contentInput.focus();
            });
            emojiPicker.appendChild(btn);
        });
    }

    if (imageBtn && imageInput) {
        imageBtn.addEventListener('click', () => {
            if (!guardBannedAction()) return;
            if (isNestedReply()) return;
            imageInput.click();
        });

        imageInput.addEventListener('change', async () => {
            if (isNestedReply() || !imageInput.files || !imageInput.files[0]) return;

            if (pendingImages.length >= MAX_REPLY_IMAGES) {
                showError('最多上传 ' + MAX_REPLY_IMAGES + ' 张图片');
                imageInput.value = '';
                return;
            }

            const file = imageInput.files[0];
            const formData = new FormData();
            formData.append('file', file);

            imageBtn.disabled = true;
            try {
                const resp = await fetch('/upload/image', { method: 'POST', body: formData });
                if (!resp.ok) {
                    showError(resp.status === 401 ? '请先登录后再上传图片' : '图片上传失败（HTTP ' + resp.status + '）');
                    return;
                }
                const result = await resp.json();
                if (result.errno !== 0) {
                    showError(result.message || '图片上传失败');
                    return;
                }
                pendingImages.push(result.data.url);
                renderImagePreview();
            } catch (err) {
                showError('图片上传失败，请稍后重试');
            } finally {
                imageBtn.disabled = false;
                imageInput.value = '';
            }
        });
    }

    if (imagePreview) {
        imagePreview.addEventListener('click', (e) => {
            const btn = e.target.closest('.remove-img');
            if (!btn) return;
            pendingImages.splice(parseInt(btn.dataset.idx), 1);
            renderImagePreview();
        });
    }

    function showError(msg) {
        if (!errorBox) return;
        errorBox.textContent = msg;
        errorBox.classList.remove('d-none');
    }

    function ensureMentionDropdown() {
        if (mentionDropdown) return mentionDropdown;
        mentionDropdown = document.createElement('div');
        mentionDropdown.id = 'mention-dropdown';
        mentionDropdown.className = 'mention-dropdown d-none';
        const wrapper = contentInput.parentElement;
        if (wrapper) {
            wrapper.style.position = 'relative';
            wrapper.appendChild(mentionDropdown);
        }
        return mentionDropdown;
    }

    function hideMentionDropdown() {
        if (mentionDropdown) {
            mentionDropdown.classList.add('d-none');
            mentionDropdown.innerHTML = '';
        }
        mentionActiveIdx = -1;
        mentionSuggestions = [];
    }

    function getMentionQuery(value, cursorPos) {
        const before = value.substring(0, cursorPos);
        const match = before.match(/@([\w\u4e00-\u9fa5]{0,20})$/);
        if (!match) return null;
        return { keyword: match[1], start: before.length - match[0].length };
    }

    function renderMentionDropdown(items) {
        const dropdown = ensureMentionDropdown();
        if (!items.length) {
            hideMentionDropdown();
            return;
        }
        mentionSuggestions = items;
        mentionActiveIdx = 0;
        dropdown.innerHTML = items.map((name, idx) =>
            '<button type="button" class="mention-item' + (idx === 0 ? ' active' : '') + '" data-name="' + escapeAttr(name) + '">@' + escapeHtml(name) + '</button>'
        ).join('');
        dropdown.classList.remove('d-none');
    }

    async function handleMentionInput() {
        const value = contentInput.value;
        const cursorPos = contentInput.selectionStart;
        const query = getMentionQuery(value, cursorPos);
        if (!query || query.keyword.length < 1) {
            hideMentionDropdown();
            return;
        }
        try {
            const resp = await fetch('/api/users/mention?keyword=' + encodeURIComponent(query.keyword));
            const result = await resp.json();
            if (result.success) {
                renderMentionDropdown(result.data || []);
            }
        } catch (e) {
            hideMentionDropdown();
        }
    }

    function insertMention(username) {
        const value = contentInput.value;
        const cursorPos = contentInput.selectionStart;
        const query = getMentionQuery(value, cursorPos);
        if (!query) return;
        const before = value.substring(0, query.start);
        const after = value.substring(cursorPos);
        contentInput.value = before + '@' + username + ' ' + after;
        const newPos = before.length + username.length + 2;
        contentInput.setSelectionRange(newPos, newPos);
        contentInput.focus();
        hideMentionDropdown();
    }

    contentInput.addEventListener('input', handleMentionInput);

    contentInput.addEventListener('keydown', (e) => {
        if (!mentionDropdown || mentionDropdown.classList.contains('d-none')) return;
        if (e.key === 'ArrowDown') {
            e.preventDefault();
            mentionActiveIdx = Math.min(mentionActiveIdx + 1, mentionSuggestions.length - 1);
            updateMentionActive();
        } else if (e.key === 'ArrowUp') {
            e.preventDefault();
            mentionActiveIdx = Math.max(mentionActiveIdx - 1, 0);
            updateMentionActive();
        } else if (e.key === 'Enter' && mentionActiveIdx >= 0) {
            e.preventDefault();
            insertMention(mentionSuggestions[mentionActiveIdx]);
        } else if (e.key === 'Escape') {
            hideMentionDropdown();
        }
    });

    function updateMentionActive() {
        if (!mentionDropdown) return;
        mentionDropdown.querySelectorAll('.mention-item').forEach((el, idx) => {
            el.classList.toggle('active', idx === mentionActiveIdx);
        });
    }

    document.addEventListener('click', (e) => {
        const mentionItem = e.target.closest('.mention-item');
        if (mentionItem) {
            insertMention(mentionItem.dataset.name);
            return;
        }
        if (!e.target.closest('#mention-dropdown') && e.target !== contentInput) {
            hideMentionDropdown();
        }

        const btn = e.target.closest('.btn-reply-to');
        if (btn) {
            if (!guardBannedAction()) return;
            parentIdInput.value = btn.dataset.replyId;
            replyTargetText.textContent = '正在回复 @' + btn.dataset.username + '（仅支持文字和表情）';
            replyTargetBar.classList.remove('d-none');
            contentInput.placeholder = '回复 @' + btn.dataset.username + '...';
            toggleImageSection();
            contentInput.focus();
            return;
        }

        const editBtn = e.target.closest('.btn-edit-reply');
        if (editBtn) {
            if (!guardBannedAction()) return;
            startEditReply(editBtn.dataset.replyId);
            return;
        }

        const deleteBtn = e.target.closest('.btn-delete-reply');
        if (deleteBtn) {
            if (!guardBannedAction()) return;
            deleteReply(deleteBtn.dataset.replyId);
            return;
        }

        const adoptBtn = e.target.closest('.btn-adopt-reply');
        if (adoptBtn) {
            if (!guardBannedAction()) return;
            adoptReply(adoptBtn.dataset.replyId);
            return;
        }

        const likeBtn = e.target.closest('.btn-reply-like');
        if (likeBtn) {
            if (!guardBannedAction()) return;
            toggleReplyLike(likeBtn.dataset.replyId);
            return;
        }

        const saveBtn = e.target.closest('.btn-save-edit');
        if (saveBtn) {
            if (!guardBannedAction()) return;
            saveEditReply(saveBtn.dataset.replyId);
            return;
        }

        const cancelEditBtn = e.target.closest('.btn-cancel-edit');
        if (cancelEditBtn) {
            refreshReplyList(replyPostId, replyList, replyCurrentUsername, replyCurrentUserId, replyCanModerate, replyBounty);
        }
    });

    if (cancelReplyBtn) {
        cancelReplyBtn.addEventListener('click', () => {
            parentIdInput.value = '';
            replyTargetBar.classList.add('d-none');
            contentInput.placeholder = '写下你的回复，可使用 @用户名 提及他人...';
            toggleImageSection();
        });
    }

    replyForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!guardBannedAction()) return;
        if (errorBox) {
            errorBox.classList.add('d-none');
            errorBox.textContent = '';
        }

        const text = contentInput.value.trim();
        const nested = isNestedReply();
        if (!text && (nested || pendingImages.length === 0)) return;

        if (nested && pendingImages.length > 0) {
            showError('楼中楼回复仅支持文字和表情');
            return;
        }

        let content = nested ? text : buildContentWithImages(text);
        if (!content.trim()) return;

        const payload = { content };
        if (nested) {
            payload.parentId = parseInt(parentIdInput.value);
        }

        try {
            const resp = await fetch('/api/posts/' + replyPostId + '/replies', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            const result = await resp.json();

            if (!result.success) {
                showError(result.message);
                return;
            }

            contentInput.value = '';
            parentIdInput.value = '';
            clearPendingImages();
            if (replyTargetBar) replyTargetBar.classList.add('d-none');
            contentInput.placeholder = '写下你的回复，可使用 @用户名 提及他人...';
            toggleImageSection();
            hideMentionDropdown();

            await refreshReplyList(replyPostId, replyList, replyCurrentUsername, replyCurrentUserId, replyCanModerate, replyBounty);
            await updateReplyCount(replyPostId);
        } catch (err) {
            showError('网络错误，请稍后重试');
        }
    });

    async function startEditReply(replyId) {
        const card = document.querySelector('[data-reply-id="' + replyId + '"]');
        if (!card || card.querySelector('.reply-edit-form')) return;

        const contentEl = card.querySelector('.reply-content');
        const originalHtml = contentEl.innerHTML;
        const rawContent = card.dataset.rawContent || '';

        const text = stripImages(rawContent);
        const imageUrls = extractImageUrls(rawContent);
        const isNested = !!card.dataset.parentId;

        let imageHint = '';
        if (!isNested && imageUrls.length > 0) {
            imageHint = '<small class="text-muted d-block mb-2">编辑时保留原有 ' + imageUrls.length + ' 张图片</small>';
        }

        contentEl.innerHTML =
            '<div class="reply-edit-form">'
            + imageHint
            + '<textarea class="form-control mb-2 reply-edit-textarea" rows="3">' + escapeHtml(text) + '</textarea>'
            + '<button type="button" class="btn btn-sm btn-bbs btn-save-edit" data-reply-id="' + replyId + '">保存</button> '
            + '<button type="button" class="btn btn-sm btn-bbs-outline btn-cancel-edit" data-reply-id="' + replyId + '">取消</button>'
            + '</div>';

        card.dataset.rawContent = rawContent;
        card.dataset.editImages = JSON.stringify(imageUrls);
        card.dataset.editOriginal = originalHtml;
    }

    async function saveEditReply(replyId) {
        const card = document.querySelector('[data-reply-id="' + replyId + '"]');
        if (!card) return;

        const textarea = card.querySelector('.reply-edit-textarea');
        const text = textarea ? textarea.value.trim() : '';
        const imageUrls = JSON.parse(card.dataset.editImages || '[]');
        const isNested = !!card.dataset.parentId;

        if (!text && imageUrls.length === 0) {
            alert('回复内容不能为空');
            return;
        }

        let content = isNested ? text : rebuildContent(text, imageUrls);
        if (!content.trim()) return;

        try {
            const resp = await fetch('/api/posts/' + replyPostId + '/replies/' + replyId, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ content })
            });
            const result = await resp.json();
            if (!result.success) {
                alert(result.message || '修改失败');
                return;
            }
            await refreshReplyList(replyPostId, document.getElementById('reply-list'), replyCurrentUsername, replyCurrentUserId, replyCanModerate, replyBounty);
        } catch (e) {
            alert('网络错误，请稍后重试');
        }
    }

    async function deleteReply(replyId) {
        if (!guardBannedAction()) return;
        if (!confirm('确定要删除此回复吗？子回复也会一并删除。')) return;
        try {
            const resp = await fetch('/api/posts/' + replyPostId + '/replies/' + replyId, { method: 'DELETE' });
            const result = await resp.json();
            if (!result.success) {
                alert(result.message || '删除失败');
                return;
            }
            await refreshReplyList(replyPostId, document.getElementById('reply-list'), replyCurrentUsername, replyCurrentUserId, replyCanModerate, replyBounty);
            await updateReplyCount(replyPostId);
        } catch (e) {
            alert('网络错误，请稍后重试');
        }
    }

    async function toggleReplyLike(replyId) {
        try {
            const resp = await fetch('/api/posts/' + replyPostId + '/replies/' + replyId + '/like', { method: 'POST' });
            const result = await resp.json();
            if (!result.success) {
                alert(result.message || '操作失败');
                return;
            }
            const data = result.data;
            const card = document.querySelector('.reply-card[data-reply-id="' + replyId + '"]');
            if (!card) return;
            const btn = card.querySelector('.btn-reply-like');
            const countEl = card.querySelector('.reply-like-count');
            if (btn) {
                btn.classList.toggle('active', !!data.liked);
            }
            if (countEl) {
                countEl.textContent = data.count;
            }
        } catch (e) {
            alert('网络错误，请稍后重试');
        }
    }

    async function adoptReply(replyId) {
        if (!guardBannedAction()) return;
        const pts = replyBounty.rewardPoints || 0;
        if (!confirm('确定采纳该回复并奖励 ' + pts + ' 积分？采纳后悬赏将发放且不可撤销。')) return;
        try {
            const resp = await fetch('/api/posts/' + replyPostId + '/replies/' + replyId + '/adopt', { method: 'POST' });
            const result = await resp.json();
            if (!result.success) {
                alert(result.message || '采纳失败');
                return;
            }
            replyBounty.canAdopt = false;
            await refreshReplyList(replyPostId, document.getElementById('reply-list'), replyCurrentUsername, replyCurrentUserId, replyCanModerate, replyBounty);
            alert(result.message || '采纳成功');
            location.reload();
        } catch (e) {
            alert('网络错误，请稍后重试');
        }
    }
}

async function updateReplyCount(postId) {
    const countEl = document.getElementById('reply-count');
    if (!countEl) return;
    try {
        const listResp = await fetch('/api/posts/' + postId + '/replies');
        const listResult = await listResp.json();
        if (listResult.success) {
            countEl.textContent = countAllReplies(listResult.data);
        }
    } catch (e) { /* ignore */ }
}

function countAllReplies(tree) {
    let count = 0;
    tree.forEach(r => {
        count += 1;
        if (r.children && r.children.length) {
            count += countAllReplies(r.children);
        }
    });
    return count;
}

async function refreshReplyList(postId, container, currentUsername, currentUserId, canModerateReplies, bountyContext) {
    const resp = await fetch('/api/posts/' + postId + '/replies');
    const result = await resp.json();
    if (!result.success || !container) return;
    const bounty = bountyContext || replyBounty;
    container.innerHTML = renderReplyTree(result.data, currentUsername, currentUserId, canModerateReplies, bounty);
}

function renderReplyTree(replies, currentUsername, currentUserId, canModerateReplies, bountyContext) {
    if (!replies || replies.length === 0) {
        return '<div class="bbs-empty py-4"><div class="bbs-empty-icon">💬</div><p class="mb-0">暂无回复，来抢沙发吧！</p></div>';
    }
    const bounty = bountyContext || replyBounty;
    return replies.map(r => renderReplyItem(r, currentUsername, currentUserId, canModerateReplies, false, bounty)).join('');
}

function renderReplyLikeAction(reply, currentUserId) {
    const likeCount = reply.likeCount || 0;
    if (!currentUserId) {
        return '<span class="reply-action-btn reply-like-btn readonly">'
            + '<span class="reply-action-icon">👍</span>'
            + '<span class="reply-like-count">' + likeCount + '</span></span>';
    }
    const liked = !!reply.liked;
    return '<button type="button" class="reply-action-btn reply-like-btn btn-reply-like'
        + (liked ? ' active' : '') + '" data-reply-id="' + reply.id + '">'
        + '<span class="reply-action-icon">👍</span>'
        + '<span class="reply-like-count" data-reply-id="' + reply.id + '">' + likeCount + '</span></button>';
}

function renderBbsAvatar(reply) {
    const username = reply.username || 'U';
    const letter = escapeHtml(username.charAt(0).toUpperCase());
    const frame = reply.avatarFrame;
    const frameClass = frame ? ' bbs-frame-' + escapeAttr(frame) : '';
    let inner;
    if (reply.avatar) {
        inner = '<img src="' + escapeAttr(reply.avatar) + '" alt="avatar" class="bbs-avatar-img">';
    } else {
        inner = '<span class="bbs-avatar-letter">' + letter + '</span>';
    }
    return '<span class="bbs-avatar-wrap bbs-avatar-md' + frameClass + '">'
        + '<span class="bbs-avatar-inner">' + inner + '</span></span>';
}

function renderHonorBadge(displayBadge) {
    if (!displayBadge) return '';
    const meta = HONOR_BADGE_META[displayBadge] || { icon: '🏅', label: '纪念徽章' };
    return '<span class="bbs-honor-badge bbs-honor-' + escapeAttr(displayBadge) + '" title="'
        + escapeAttr(meta.label) + '"><span>' + meta.icon + '</span><span>'
        + escapeHtml(meta.label) + '</span></span>';
}

function renderReplyItem(reply, currentUsername, currentUserId, canModerateReplies, isChild, bountyContext) {
    const bounty = bountyContext || replyBounty;
    const time = formatTime(reply.createdAt);
    const replyTo = reply.replyToUsername
        ? '<span class="reply-to-tag">回复 @' + escapeHtml(reply.replyToUsername) + '</span> '
        : '';
    const body = reply.formattedContent || formatReplyContent(reply.content);
    const canManage = currentUserId && (reply.userId === currentUserId || canModerateReplies);

    let actions = renderReplyLikeAction(reply, currentUserId);
    if (currentUserId) {
        actions += '<button type="button" class="reply-action-btn reply-reply-btn btn-reply-to" '
            + 'data-reply-id="' + reply.id + '" data-username="' + escapeHtml(reply.username) + '">回复</button>';
        const canAdopt = bounty.canAdopt && reply.userId !== bounty.postAuthorId && reply.isAdopted !== 1;
        if (canAdopt) {
            actions += '<button type="button" class="reply-action-btn reply-adopt-btn btn-adopt-reply" data-reply-id="'
                + reply.id + '">采纳奖励</button>';
        }
        if (canManage) {
            actions += '<button type="button" class="reply-action-btn reply-edit-btn btn-edit-reply" data-reply-id="'
                + reply.id + '">编辑</button>'
                + '<button type="button" class="reply-action-btn reply-delete-btn btn-delete-reply" data-reply-id="'
                + reply.id + '">删除</button>';
        }
    }

    const adoptedBadge = reply.isAdopted === 1
        ? '<span class="reply-badge-adopted">已采纳 +' + (reply.adoptedPoints || 0) + ' 积分</span>'
        : '';
    const modBadge = reply.authorIsBoardOwner
        ? '<span class="bbs-role-badge bbs-role-badge-moderator" title="板块主">版主</span>'
        : '';
    const lzBadge = (bounty.postAuthorId && reply.userId === bounty.postAuthorId)
        ? '<span class="bbs-role-badge bbs-role-badge-lz" title="发帖人">楼主</span>'
        : (reply.postAuthor
            ? '<span class="bbs-role-badge bbs-role-badge-lz" title="发帖人">楼主</span>'
            : '');

    let html = '<div class="reply-card' + (isChild ? ' reply-child' : '') + '" data-reply-id="' + reply.id + '"'
        + ' data-raw-content="' + escapeAttr(reply.content || '') + '"'
        + (reply.parentId ? ' data-parent-id="' + reply.parentId + '"' : '')
        + '><div class="reply-card-inner">'
        + renderBbsAvatar(reply)
        + '<div class="reply-body">'
        + '<div class="reply-meta"><span class="reply-author">' + escapeHtml(reply.username) + '</span>'
        + modBadge
        + lzBadge
        + renderHonorBadge(reply.displayBadge)
        + adoptedBadge
        + '<span class="reply-time">' + time + '</span></div>'
        + '<div class="reply-content">' + replyTo + body + '</div>'
        + '<div class="reply-actions">' + actions + '</div>'
        + '</div></div></div>';

    if (reply.children && reply.children.length > 0) {
        html += '<div class="reply-children">';
        reply.children.forEach(child => {
            html += renderReplyItem(child, currentUsername, currentUserId, canModerateReplies, true, bounty);
        });
        html += '</div>';
    }
    return html;
}

function formatReplyContent(content) {
    if (!content) return '';
    let result = '';
    let lastIndex = 0;
    let match;
    IMG_TAG_REGEX.lastIndex = 0;
    while ((match = IMG_TAG_REGEX.exec(content)) !== null) {
        result += formatMentions(content.substring(lastIndex, match.index));
        const src = match[1];
        if (ALLOWED_IMG_SRC_REGEX.test(src)) {
            result += '<img src="' + escapeAttr(src) + '" class="reply-img" alt="回复图片">';
        }
        lastIndex = match.index + match[0].length;
    }
    result += formatMentions(content.substring(lastIndex));
    return result;
}

function restoreSafeReplyTags(escaped) {
    return escaped
        .replace(/&lt;p&gt;/gi, '<p>')
        .replace(/&lt;\/p&gt;/gi, '</p>')
        .replace(/&lt;br\s*\/?&gt;/gi, '<br/>');
}

function formatMentions(content) {
    const escaped = restoreSafeReplyTags(escapeHtml(content));
    return escaped.replace(/@([\w\u4e00-\u9fa5]{2,20})/g, '<span class="mention-tag">@$1</span>');
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function escapeAttr(text) {
    return (text || '').replace(/&/g, '&amp;').replace(/"/g, '&quot;').replace(/</g, '&lt;');
}

function formatTime(dateStr) {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    const mm = String(d.getMonth() + 1).padStart(2, '0');
    const dd = String(d.getDate()).padStart(2, '0');
    const hh = String(d.getHours()).padStart(2, '0');
    const mi = String(d.getMinutes()).padStart(2, '0');
    return mm + '-' + dd + ' ' + hh + ':' + mi;
}
