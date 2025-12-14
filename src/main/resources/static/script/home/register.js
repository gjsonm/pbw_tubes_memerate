function previewImage(input) {
    const preview = document.getElementById('imagePreview');
    const icon = document.getElementById('uploadIcon');

    if (input.files && input.files[0]) {
        const reader = new FileReader();

        reader.onload = function(e) {
            preview.src = e.target.result; 
            if (icon) icon.style.display = 'none';   
        }

        reader.readAsDataURL(input.files[0]); 
    }
}