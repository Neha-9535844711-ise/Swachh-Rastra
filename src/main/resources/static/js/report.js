                                                                            document.addEventListener('DOMContentLoaded', function () {
    const form = document.getElementById('reportForm');
    const alertBox = document.getElementById('formAlert');
    const submitBtn = document.getElementById('submitBtn');

    function showAlert(message, type) {
        alertBox.className = 'alert alert-' + type;
        alertBox.textContent = message;
        alertBox.classList.remove('d-none');
    }

    form.addEventListener('submit', async function (e) {
        e.preventDefault();
        alertBox.classList.add('d-none');
        submitBtn.disabled = true;
        submitBtn.textContent = 'Submitting...';

        const formData = new FormData();
        formData.append('locality', document.getElementById('locality').value.trim());
        formData.append('locationText', document.getElementById('locationText').value.trim());
        formData.append('description', document.getElementById('description').value.trim());
        formData.append('urgency', document.getElementById('urgency').value);

        const imageFile = document.getElementById('imageFile').files[0];
        if (imageFile) {
            formData.append('imageFile', imageFile);
        }
        const imageUrl = document.getElementById('imageUrl').value.trim();
        if (imageUrl) {
            formData.append('imageUrl', imageUrl);
        }

        try {
            const response = await fetch('/api/reports', {
                method: 'POST',
                body: formData
            });

            if (response.ok) {
                showAlert('Report submitted successfully! Redirecting to your dashboard...', 'success');
                setTimeout(function () {
                    window.location.href = '/citizen/dashboard';
                }, 1200);
            } else {
                const errorData = await response.json().catch(function () { return {}; });
                let message = 'Something went wrong. Please check the form and try again.';
                if (errorData.errors) {
                    message = Object.values(errorData.errors).join(' | ');
                }
                showAlert(message, 'danger');
                submitBtn.disabled = false;
                submitBtn.textContent = 'Submit Report';
            }
        } catch (err) {
            showAlert('Network error. Please try again.', 'danger');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Submit Report';
        }
    });
});