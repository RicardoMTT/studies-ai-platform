const uploadZone   = document.getElementById('upload-zone');
const fileInput    = document.getElementById('file-input');
const previewImage = document.getElementById('preview-image');
const placeholder  = document.getElementById('upload-placeholder');
const btnUpload    = document.getElementById('btn-upload');
const userIdInput  = document.getElementById('user-id');
const uploadError  = document.getElementById('upload-error');

let selectedFile = null;

uploadZone.addEventListener('click', () => fileInput.click());

uploadZone.addEventListener('dragover', (e) => {
    e.preventDefault();
    uploadZone.classList.add('dragover');
});
uploadZone.addEventListener('dragleave', () => uploadZone.classList.remove('dragover'));
uploadZone.addEventListener('drop', (e) => {
    e.preventDefault();
    uploadZone.classList.remove('dragover');
    const file = e.dataTransfer.files[0];
    if (file) handleFileSelected(file);
});

fileInput.addEventListener('change', () => {
    if (fileInput.files[0]) handleFileSelected(fileInput.files[0]);
});

userIdInput.addEventListener('input', checkReady);

function handleFileSelected(file) {
    if (!file.type.startsWith('image/')) {
        showError('Solo se permiten imágenes');
        return;
    }
    selectedFile = file;
    const reader = new FileReader();
    reader.onload = (e) => {
        previewImage.src = e.target.result;
        previewImage.classList.remove('hidden');
        placeholder.classList.add('hidden');
        document.getElementById('zoom-btn').classList.remove('hidden');
    };
    reader.readAsDataURL(file);
    checkReady();
}

function checkReady() {
    btnUpload.disabled = !(selectedFile && userIdInput.value.trim());
}

function showError(msg) {
    uploadError.textContent = msg;
    uploadError.classList.remove('hidden');
}

btnUpload.addEventListener('click', async () => {
    console.log('Click detectado, iniciando upload...');
    const userId = userIdInput.value.trim();
    uploadError.classList.add('hidden');
    btnUpload.disabled = true;

    try {
        const result = await Api.uploadNote(selectedFile, userId);
        console.log('Upload exitoso:', result);

        sessionStorage.setItem('currentImageId', result.imageId);
        sessionStorage.setItem('currentUserId', userId);
        showScreen('screen-processing');
        startPolling(result.imageId);

    } catch (err) {
        console.error('Error completo:', err);
        showError('Error al subir la imagen. ¿Está el servidor corriendo?');
        btnUpload.disabled = false;
    }
});


// ── Zoom ──
let zoomScale = 1, zoomTx = 0, zoomTy = 0, zoomDragging = false, zoomStartX, zoomStartY;

document.getElementById('zoom-btn').addEventListener('click', (e) => {
    e.stopPropagation(); // evita abrir el file picker
    openZoom();
});

function openZoom() {
    const src = document.getElementById('preview-image').src;
    document.getElementById('zoom-modal-img').src = src;
    zoomScale = 1; zoomTx = 0; zoomTy = 0;
    applyZoom();
    document.getElementById('zoom-modal').classList.remove('hidden');
}

document.getElementById('zoom-close').addEventListener('click', () => {
    document.getElementById('zoom-modal').classList.add('hidden');
});

document.getElementById('zoom-in').addEventListener('click', () => { zoomScale = Math.min(zoomScale + 0.25, 4); applyZoom(); });
document.getElementById('zoom-out').addEventListener('click', () => { zoomScale = Math.max(zoomScale - 0.25, 0.5); applyZoom(); });
document.getElementById('zoom-reset').addEventListener('click', () => { zoomScale = 1; zoomTx = 0; zoomTy = 0; applyZoom(); });

function applyZoom() {
    const img = document.getElementById('zoom-modal-img');
    img.style.transform = `translate(${zoomTx}px, ${zoomTy}px) scale(${zoomScale})`;
    document.getElementById('zoom-level').textContent = Math.round(zoomScale * 100) + '%';
}

const zoomImg = document.getElementById('zoom-modal-img');
zoomImg.addEventListener('wheel', (e) => {
    e.preventDefault();
    e.deltaY < 0
        ? (zoomScale = Math.min(zoomScale + 0.15, 4))
        : (zoomScale = Math.max(zoomScale - 0.15, 0.5));
    applyZoom();
}, { passive: false });

zoomImg.addEventListener('mousedown', (e) => {
    zoomDragging = true; zoomStartX = e.clientX - zoomTx; zoomStartY = e.clientY - zoomTy;
    zoomImg.classList.add('grabbing');
});
document.addEventListener('mousemove', (e) => {
    if (!zoomDragging) return;
    zoomTx = e.clientX - zoomStartX; zoomTy = e.clientY - zoomStartY;
    applyZoom();
});
document.addEventListener('mouseup', () => { zoomDragging = false; zoomImg.classList.remove('grabbing'); });

