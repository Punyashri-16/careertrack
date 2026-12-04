document.addEventListener('DOMContentLoaded', () => {
    // Mobile sidebar drawer toggle
    const sidebar = document.getElementById('ctSidebar');
    const backdrop = document.getElementById('ctSidebarBackdrop');
    const toggleBtn = document.getElementById('ctSidebarToggle');

    const closeSidebar = () => {
        if (sidebar) sidebar.classList.remove('open');
        if (backdrop) backdrop.classList.remove('show');
    };

    if (toggleBtn && sidebar && backdrop) {
        toggleBtn.addEventListener('click', () => {
            sidebar.classList.toggle('open');
            backdrop.classList.toggle('show');
        });
        backdrop.addEventListener('click', closeSidebar);
    }

    // Delete confirmation dialogs
    document.querySelectorAll('form[data-confirm]').forEach((form) => {
        form.addEventListener('submit', (event) => {
            const msg = form.getAttribute('data-confirm') || 'Are you sure you want to delete this item?';
            if (!window.confirm(msg)) {
                event.preventDefault();
            }
        });
    });

    // Live range slider value preview in Skill Form
    const progressRange = document.getElementById('progressRange');
    const progressValueLabel = document.getElementById('progressValueLabel');
    if (progressRange && progressValueLabel) {
        progressRange.addEventListener('input', () => {
            progressValueLabel.textContent = progressRange.value + '%';
        });
    }
});
