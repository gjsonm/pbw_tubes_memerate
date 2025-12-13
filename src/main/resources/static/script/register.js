function previewFile() {
    const file = document.getElementById("fileInput").files[0]; //ambil file dari input user
    const previewContainer = document.getElementById("previewContainer");
    const imgPreview = document.getElementById("imagePreview");
    const placeholder = document.getElementById("uploadPlaceholder");

    if (file) {
        const reader = new FileReader();
        //onload dipanggil kalo misalnya udah siap datanya oleh reader
        reader.onload = function (e) {
            placeholder.style.display = "none";
            previewContainer.style.display = "flex";
            imgPreview.src = e.target.result;
            imgPreview.style.display = "block";

        };
        reader.readAsDataURL(file);
    }
}