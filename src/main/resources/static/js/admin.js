                                                                                 document.addEventListener('DOMContentLoaded', function () {
    const grid = document.getElementById('reportGrid');
    if (!grid) return;

    async function updateStatus(id, action, button) {
        button.disabled = true;
        const originalText = button.textContent;
        button.textContent = 'Updating...';

        try {
            const response = await fetch('/api/reports/' + id + '/' + action, {
                method: 'PATCH'
            });

            if (response.ok) {
                window.location.reload();
            } else {
                alert('Could not update the report. Please try again.');
                button.disabled = false;
                button.textContent = originalText;
            }
        } catch (err) {
            alert('Network error while updating the report.');
            button.disabled = false;
            button.textContent = originalText;
        }
    }

    grid.addEventListener('click', function (e) {
        const inProgressBtn = e.target.closest('.mark-in-progress');
        const clearedBtn = e.target.closest('.mark-cleared');

        if (inProgressBtn) {
            updateStatus(inProgressBtn.getAttribute('data-id'), 'in-progress', inProgressBtn);
        } else if (clearedBtn) {
            if (confirm('Mark this garbage spot as cleared?')) {
                updateStatus(clearedBtn.getAttribute('data-id'), 'clear', clearedBtn);
            }
        }
    });
});