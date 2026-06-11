(function () {
    const MAX_IMAGES = 3;
    const pendingImages = [];
    const preview = document.getElementById('image-preview');
    const hidden = document.getElementById('imageUrls');
    const imageBtn = document.getElementById('image-btn');
    const imageInput = document.getElementById('image-input');
    const form = document.getElementById('appeal-form');
    if (!form) return;

    function renderPreview() {
        preview.innerHTML = '';
        pendingImages.forEach((url, idx) => {
            const wrap = document.createElement('div');
            wrap.className = 'position-relative';
            wrap.innerHTML = '<img src="' + url + '" class="rounded border" style="width:100px;height:100px;object-fit:cover;">' +
                '<button type="button" class="btn btn-sm btn-danger position-absolute top-0 end-0" data-idx="' + idx + '">×</button>';
            preview.appendChild(wrap);
        });
        hidden.value = pendingImages.join(',');
        preview.querySelectorAll('button[data-idx]').forEach(btn => {
            btn.addEventListener('click', () => {
                pendingImages.splice(parseInt(btn.getAttribute('data-idx'), 10), 1);
                renderPreview();
            });
        });
    }

    imageBtn.addEventListener('click', () => imageInput.click());
    imageInput.addEventListener('change', async () => {
        if (!imageInput.files || !imageInput.files[0]) return;
        if (pendingImages.length >= MAX_IMAGES) {
            alert('最多上传 ' + MAX_IMAGES + ' 张图片');
            imageInput.value = '';
            return;
        }
        const formData = new FormData();
        formData.append('file', imageInput.files[0]);
        imageBtn.disabled = true;
        try {
            const resp = await fetch('/upload/image', { method: 'POST', body: formData });
            const result = await resp.json();
            if (result.errno !== 0) {
                alert(result.message || '上传失败');
                return;
            }
            pendingImages.push(result.data.url);
            renderPreview();
        } catch (e) {
            alert('上传失败，请稍后重试');
        } finally {
            imageBtn.disabled = false;
            imageInput.value = '';
        }
    });

    form.addEventListener('submit', () => {
        hidden.value = pendingImages.join(',');
    });
})();
