let pollingInterval = null;
const MAX_WAIT_MS   = 120_000; // 2 minutos máximo
let elapsedMs       = 0;
const POLL_EVERY_MS = 3_000;

function startPolling(imageId) {
    // Actualiza los pasos visuales
    setTimeout(() => markStep('step-2'), 1500);

    elapsedMs = 0;
    pollingInterval = setInterval(async () => {
        elapsedMs += POLL_EVERY_MS;

        try {
            const material = await Api.getMaterialByImageId(imageId);

            if (material) {
                clearInterval(pollingInterval);
                markStep('step-3');
                setTimeout(() => {
                    showScreen('screen-study');
                    renderStudyMaterial(material);
                }, 800);
                return;
            }
        } catch (err) {
            console.warn('Polling error:', err);
        }

        // Timeout máximo
        if (elapsedMs >= MAX_WAIT_MS) {
            clearInterval(pollingInterval);
            showScreen('screen-upload');
            alert('El procesamiento tardó demasiado. Intenta de nuevo.');
        }
    }, POLL_EVERY_MS);
}

function markStep(stepId) {
    // Marca el paso anterior como done
    const steps = ['step-1', 'step-2', 'step-3'];
    const idx = steps.indexOf(stepId);
    if (idx > 0) {
        document.getElementById(steps[idx - 1]).classList.remove('active');
        document.getElementById(steps[idx - 1]).classList.add('done');
    }
    document.getElementById(stepId).classList.add('active');
}