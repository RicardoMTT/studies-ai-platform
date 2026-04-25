let flashcards = [];
let currentIndex = 0;
let quizData = [];
let answered = [];

window.renderStudyMaterial = (material) => {
    sessionStorage.setItem('currentMaterial', JSON.stringify(material));
    flashcards = material.flashcards;
    quizData   = material.quiz;
    currentIndex = 0;

    document.getElementById('fun-fact-text').textContent = material.funFact;

    buildDots();
    renderCard();
    buildQuiz();
    updateProgress();
};

// ── Flashcards ──
function buildDots() {
    const container = document.getElementById('fc-dots');
    container.innerHTML = flashcards
        .map((_, i) => `<div class="fc-dot ${i === 0 ? 'active' : ''}" id="dot-${i}"></div>`)
        .join('');
}

function renderCard() {
    const fc = flashcards[currentIndex];
    document.getElementById('fc-body').classList.remove('flipped');
    setTimeout(() => {
        document.getElementById('fc-question').textContent = fc.question;
        document.getElementById('fc-answer').textContent   = fc.answer;
    }, 50);
    document.getElementById('fc-counter').textContent = `${currentIndex + 1} / ${flashcards.length}`;
    document.getElementById('btn-prev').disabled = currentIndex === 0;
    document.getElementById('btn-next').disabled = currentIndex === flashcards.length - 1;
    document.querySelectorAll('.fc-dot').forEach((d, i) => {
        d.className = 'fc-dot' + (i === currentIndex ? ' active' : '');
    });
    updateProgress();
}

document.getElementById('flashcard-scene').addEventListener('click', () => {
    document.getElementById('fc-body').classList.toggle('flipped');
});

document.getElementById('btn-prev').addEventListener('click', () => {
    if (currentIndex > 0) { currentIndex--; renderCard(); }
});
document.getElementById('btn-next').addEventListener('click', () => {
    if (currentIndex < flashcards.length - 1) { currentIndex++; renderCard(); }
});

// ── Quiz ──
function buildQuiz() {
    answered = new Array(quizData.length).fill(false);
    const container = document.getElementById('quiz-container');
    container.innerHTML = quizData.map((q, qi) => `
        <div class="quiz-item" style="animation-delay:${qi * 0.08}s">
            <div class="quiz-q"><span class="quiz-q-num">${qi + 1}.</span>${q.question}</div>
            <div class="quiz-options">
                ${q.options.map((opt, oi) => `
                    <button class="quiz-opt"
                        data-qi="${qi}" data-oi="${oi}" data-correct="${q.correctIndex}">
                        ${opt}
                    </button>
                `).join('')}
            </div>
            <div class="quiz-explanation" id="exp-${qi}">&#128161; ${q.explanation}</div>
        </div>
    `).join('');

    document.getElementById('result-card').style.display = 'none';

    container.addEventListener('click', (e) => {
        const btn = e.target.closest('.quiz-opt');
        if (!btn) return;
        const qi      = +btn.dataset.qi;
        const oi      = +btn.dataset.oi;
        const correct = +btn.dataset.correct;
        if (answered[qi]) return;
        answered[qi] = true;

        container.querySelectorAll(`[data-qi="${qi}"]`).forEach(b => {
            b.disabled = true;
            if (+b.dataset.oi === correct) b.classList.add('correct');
        });
        if (oi !== correct) btn.classList.add('incorrect');
        document.getElementById(`exp-${qi}`).classList.add('show');
        updateProgress();
        if (answered.every(Boolean)) showResult();
    });
}

function showResult() {
    let correctCount = 0;
    quizData.forEach((q, qi) => {
        const wrong = document.querySelector(`[data-qi="${qi}"].incorrect`);
        if (!wrong) correctCount++;
    });
    document.getElementById('result-score').textContent = `${correctCount} / ${quizData.length}`;
    document.getElementById('result-card').style.display = 'block';
    document.getElementById('progress').style.width = '100%';
}

document.getElementById('btn-retry-quiz').addEventListener('click', () => {
    buildQuiz();
});

// ── Progreso ──
function updateProgress() {
    const fcProgress   = ((currentIndex + 1) / flashcards.length) * 50;
    const quizProgress = answered.length
        ? (answered.filter(Boolean).length / answered.length) * 50
        : 0;
    const total = Math.round(fcProgress + quizProgress);
    document.getElementById('progress').style.width = total + '%';
}

// ── Navegación ──
document.getElementById('btn-back').addEventListener('click', () => {
    showScreen('screen-upload');
    document.getElementById('preview-image').classList.add('hidden');
    document.getElementById('upload-placeholder').classList.remove('hidden');
    document.getElementById('btn-upload').disabled = true;
    document.getElementById('btn-upload').textContent = 'Analizar apuntes ✨';
});