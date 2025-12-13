function previewImage(input) {
    const preview = document.getElementById('imagePreview');
    const icon = document.getElementById('uploadIcon');

    if (input.files && input.files[0]) {
        const reader = new FileReader();

        reader.onload = function(e) {
            preview.src = e.target.result; // Ganti src gambar dengan data file
            if (icon) icon.style.display = 'none';   // Sembunyikan ikon kamera jika ada
        }

        reader.readAsDataURL(input.files[0]); // Baca file
    }
}