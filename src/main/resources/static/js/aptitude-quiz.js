document.addEventListener('DOMContentLoaded', () => {
    const slides = Array.from(document.querySelectorAll('.ct-quiz-slide'));
    const navButtons = Array.from(document.querySelectorAll('.ct-quiz-nav-btn'));
    const prevBtn = document.getElementById('quizPrevBtn');
    const nextBtn = document.getElementById('quizNextBtn');
    const submitBtn = document.getElementById('quizSubmitBtn');
    const timerDisplay = document.getElementById('quizTimer');
    const timeTakenInput = document.getElementById('timeTakenSeconds');
    const quizForm = document.getElementById('aptitudeQuizForm');

    if (slides.length === 0 || !quizForm) {
        return;
    }

    let currentIndex = 0;
    const totalSeconds = parseInt(quizForm.dataset.duration || '600', 10);
    let remainingSeconds = totalSeconds;
    let timerHandle = null;

    const showSlide = (index) => {
        currentIndex = Math.max(0, Math.min(slides.length - 1, index));
        slides.forEach((slide, idx) => {
            slide.classList.toggle('d-none', idx !== currentIndex);
        });
        navButtons.forEach((btn, idx) => {
            btn.classList.toggle('current', idx === currentIndex);
        });
        if (prevBtn) prevBtn.disabled = currentIndex === 0;
        if (nextBtn) nextBtn.classList.toggle('d-none', currentIndex === slides.length - 1);
        if (submitBtn) submitBtn.classList.toggle('d-none', currentIndex !== slides.length - 1);
    };

    const markAnswered = (index) => {
        if (navButtons[index]) {
            navButtons[index].classList.add('answered');
        }
    };

    slides.forEach((slide, idx) => {
        slide.querySelectorAll('input[type="radio"]').forEach((radio) => {
            radio.addEventListener('change', () => markAnswered(idx));
        });
    });

    navButtons.forEach((btn, idx) => {
        btn.addEventListener('click', () => showSlide(idx));
    });

    if (prevBtn) {
        prevBtn.addEventListener('click', () => showSlide(currentIndex - 1));
    }
    if (nextBtn) {
        nextBtn.addEventListener('click', () => showSlide(currentIndex + 1));
    }

    const formatTime = (secs) => {
        const mins = Math.floor(secs / 60);
        const rem = secs % 60;
        return String(mins).padStart(2, '0') + ':' + String(rem).padStart(2, '0');
    };

    const recordElapsed = () => {
        if (timeTakenInput) {
            timeTakenInput.value = Math.max(0, totalSeconds - remainingSeconds);
        }
    };

    quizForm.addEventListener('submit', () => {
        if (timerHandle) clearInterval(timerHandle);
        recordElapsed();
    });

    if (timerDisplay) {
        timerDisplay.textContent = formatTime(remainingSeconds);
        timerHandle = setInterval(() => {
            remainingSeconds--;
            if (remainingSeconds <= 60) {
                timerDisplay.classList.remove('bg-primary-subtle', 'text-primary');
                timerDisplay.classList.add('bg-danger-subtle', 'text-danger');
            }
            if (remainingSeconds <= 0) {
                clearInterval(timerHandle);
                timerDisplay.textContent = '00:00';
                recordElapsed();
                quizForm.submit();
                return;
            }
            timerDisplay.textContent = formatTime(remainingSeconds);
        }, 1000);
    }

    showSlide(0);
});
