document.querySelector('input[name="profilePicture"]').addEventListener('change', (e) => {
        const file = e.target.files[0];
        document.getElementById('profilePreview').src = URL.createObjectURL(file);
    });