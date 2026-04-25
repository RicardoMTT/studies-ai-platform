const API_BASE     = 'http://localhost:8081';
const CONTENT_BASE = 'http://localhost:8082';

// ── Retry genérico — debe ir PRIMERO ──
async function withRetry(fn, maxAttempts = 3, baseDelayMs = 1000) {
    let lastError;
    for (let attempt = 1; attempt <= maxAttempts; attempt++) {
        try {
            return await fn();
        } catch (err) {
            lastError = err;
            if (attempt === maxAttempts) break;
            const delay = baseDelayMs * Math.pow(2, attempt - 1);
            console.warn(`Intento ${attempt} fallido. Reintentando en ${delay}ms...`);
            await new Promise(resolve => setTimeout(resolve, delay));
        }
    }
    throw lastError;
}

// ── Pantallas ──
function showScreen(screenId) {
    document.querySelectorAll('.screen').forEach(s => s.classList.remove('active'));
    document.getElementById(screenId).classList.add('active');
}

// ── API ──
const Api = {
    uploadNote: async (file, userId) => {
        return withRetry(async () => {
            const formData = new FormData();
            formData.append('file', file);
            formData.append('userId', userId);

            const response = await fetch(`${API_BASE}/api/v1/notes/upload`, {
                method: 'POST',
                body: formData
            });

            if (!response.ok) throw new Error(`Upload falló: ${response.status}`);

            const text = await response.text();
            try {
                return JSON.parse(text);
            } catch {
                const match = text.match(/"imageId"\s*:\s*"([^"]+)"/);
                if (match) return { imageId: match[1] };
                throw new Error('No se pudo extraer el imageId');
            }
        }, 3, 1000);
    },

    getMaterialByImageId: async (imageId) => {
        const response = await fetch(`${CONTENT_BASE}/api/v1/materials/image/${imageId}`);
        if (response.status === 404) return null;
        if (!response.ok) throw new Error(`Error consultando material: ${response.status}`);
        return response.json();
    },

    getMaterialsByUser: async (userId) => {
        return withRetry(async () => {
            const response = await fetch(`${CONTENT_BASE}/api/v1/materials/user/${userId}`);
            if (response.status === 204) return [];
            if (!response.ok) throw new Error(`Error consultando materiales: ${response.status}`);
            return response.json();
        }, 3, 1000);
    }
};