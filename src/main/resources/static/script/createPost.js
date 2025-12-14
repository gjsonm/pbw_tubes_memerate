(function () {
    const API_MEME_UPLOAD = '/api/memes';
    const API_CATEGORIES_UPLOAD = '/api/categories';

    let uploadTags = [];
    let uploadSelectedCategoryId = null;

    //pake window artinya ini methodnya diset biar global misal di file html manapun kalo onClick="openUploadNodal" ya bisa bisa aja dibuka 
    window.openUploadModal = function () {
        const uploadModal = document.getElementById('uploadModal');
        if (uploadModal) {
            uploadModal.style.display = 'flex';
            uploadModal.classList.remove("hidden");

            //load dropdown 
            const dropdownContent = document.getElementById('categoryDropdownContent');
            if (dropdownContent && dropdownContent.children.length === 0) {
                loadCategoriesForUpload();
            }
        }
    };

    window.closeUploadModal = function () {
        const uploadModal = document.getElementById('uploadModal');
        if (uploadModal) {
            uploadModal.style.display = 'none';
            resetUploadForm();
        }
    };

    //kalau klik di luar pop up maka close pop up
    window.addEventListener('click', (e) => {
        const uploadModal = document.getElementById('uploadModal');
        if (e.target === uploadModal) {
            window.closeUploadModal();
        }
    });


    //buat kalo mau upload meme bisa dipreview dulu sebelom beneran di post
    window.previewFile = function () {
        const fileInput = document.getElementById('fileInput');
        const previewContainer = document.getElementById('previewContainer');
        const imgPreview = document.getElementById('imagePreview');
        const videoPreview = document.getElementById('videoPreview');
        const placeholder = document.getElementById('uploadPlaceholder');

        if (fileInput && fileInput.files && fileInput.files[0]) {
            const file = fileInput.files[0]; //ambil file dari input user
            const reader = new FileReader();

            //onload dipanggil kalo misalnya udah siap datanya oleh reader
            reader.onload = function (e) {
                if (placeholder) placeholder.style.display = 'none';
                if (previewContainer) previewContainer.style.display = 'flex';

                if (file.type.startsWith('video/')) {
                    if (imgPreview) imgPreview.style.display = 'none';
                    if (videoPreview) {
                        videoPreview.src = e.target.result;
                        videoPreview.style.display = 'block';
                    }
                } else {
                    if (videoPreview) videoPreview.style.display = 'none';
                    if (imgPreview) {
                        imgPreview.src = e.target.result;
                        imgPreview.style.display = 'block';
                    }
                }
            };
            reader.readAsDataURL(file);
        }
    };

    window.uploadMeme = async function () {
        const fileInput = document.getElementById('fileInput');
        const titleInput = document.getElementById('titleInput');
        const captionInput = document.getElementById('captionInput');

        if (!fileInput || !fileInput.files[0] || !titleInput || !titleInput.value) {
            alert("File dan Judul wajib diisi!");
            return;
        }

        const formData = new FormData();
        formData.append('file', fileInput.files[0]);
        formData.append('title', titleInput.value);
        if (captionInput) formData.append('caption', captionInput.value);

        // masih dummy dulu useridnya blm jadi wkkwkw (tapi sekarang sudah ambil dari session via window)
        const userId = window.currentUserId || 0;
        formData.append('userId', userId);

        if (uploadSelectedCategoryId) {
            formData.append('categoryId', uploadSelectedCategoryId);
        }

        if (uploadTags.length > 0) {
            uploadTags.forEach(tag => formData.append('tags', tag));
        }

        try {
            const res = await fetch(API_MEME_UPLOAD, { method: 'POST', body: formData });

            if (res.status === 401) {
                alert("Silakan login untuk upload.");
                return;
            }

            if (res.ok) {
                window.closeUploadModal();

                //kalo di file htmlnya juga ada script.js yang ada function load feed (kek di explore) maka di reload feednya
                if (typeof window.loadFeed === 'function') {
                    window.loadFeed();
                } else { //kalo ga ada ya cuma reload di halaman tsb
                    window.location.reload();
                }
            } else {
                alert("Gagal mengupload meme.");
            }
        } catch (err) {
            console.error(err);
            alert("Error mengupload meme.");
        }
    };

    //upload
    function resetUploadForm() {
        const fileInput = document.getElementById('fileInput');
        const titleInput = document.getElementById('titleInput');
        const captionInput = document.getElementById('captionInput');
        const placeholder = document.getElementById('uploadPlaceholder');
        const previewContainer = document.getElementById('previewContainer');
        const tagList = document.getElementById('tagList');
        const tagInput = document.getElementById('tagInput');

        if (fileInput) fileInput.value = '';
        if (titleInput) titleInput.value = '';
        if (captionInput) captionInput.value = '';
        if (placeholder) placeholder.style.display = 'flex';
        if (previewContainer) previewContainer.style.display = 'none';
        if (tagList) tagList.innerHTML = '';
        if (tagInput) tagInput.value = '';

        uploadTags = [];
        selectCategory(null, "Categories");
    }

    function setupTagInput() {
        const tagInput = document.getElementById("tagInput");
        const addTagBtn = document.getElementById("addTagBtn");

        if (addTagBtn) {
            // kalo ada file script yang masih ada method ini didalamnya tolong 3 baris kebawah ini di unkomen, ini gunanya biar ga ada 2 eventlistener yang sama
            // const newBtn = addTagBtn.cloneNode(true); //copy button tapi event listenernya ga ikut dicopy
            // addTagBtn.parentNode.replaceChild(newBtn, addTagBtn); //replace yang lama sama yang baru
            // newBtn.addEventListener("click", addTag); //baru tambahin lagi event listner
            addTagBtn.addEventListener("click", addTag);

        }

        //kalo ada isinya maka bikin tag baru
        // kalo ada file script yang masih ada method ini didalamnya tolong 3 baris kebawah ini di unkomen, ini gunanya biar ga ada 2 eventlistener yang sama
        if (tagInput) {
            // const newInput = tagInput.cloneNode(true); //copy button tapi event listenernya ga ikut dicopy
            // tagInput.parentNode.replaceChild(newInput, tagInput); //replace yang lama sama yang baru
            // //baru tambahin lagi event listner
            // newInput.addEventListener("keypress", (e) => {
            //     if (e.key === "Enter") {
            //         e.preventDefault();
            //         addTag();
            //     }
            // });
            tagInput.addEventListener("keypress", (e) => {
                if (e.key === "Enter") {
                    e.preventDefault();
                    addTag();
                }
            });
        }
    }

    //buat namabahin tag, blm ada Api nya tar harus dibuat
    function addTag() {
        const tagInput = document.getElementById("tagInput");
        if (!tagInput) return;

        let value = tagInput.value.trim();
        if (value === "" || uploadTags.includes(value)) return;

        uploadTags.push(value);
        renderTags();
        tagInput.value = "";
    }

    function renderTags() {
        const tagList = document.getElementById("tagList");
        if (!tagList) return;

        tagList.innerHTML = "";
        uploadTags.forEach(tag => {
            let chip = document.createElement("div");
            chip.className = "tag-item";
            chip.style.cssText = "display:inline-block; background-color:#eee; padding:5px 10px; margin:2px; border-radius:15px; font-size:0.85rem;";

            chip.innerHTML = `${tag} <i class="ri-close-line" style="cursor:pointer; margin-left:5px; vertical-align:middle;"></i>`;

            chip.querySelector("i").addEventListener("click", () => {
                uploadTags = uploadTags.filter(t => t !== tag);
                renderTags();
            });

            tagList.appendChild(chip);
        });
    }

    //ngeload dropdown buat upload  
    async function loadCategoriesForUpload() {
        try {
            const res = await fetch(API_CATEGORIES_UPLOAD);
            const categories = await res.json();

            const dropdownContent = document.getElementById('categoryDropdownContent');
            if (!dropdownContent) return;

            dropdownContent.innerHTML = '';

            categories.forEach(cat => {
                const a = document.createElement('a');
                a.href = "#";
                a.textContent = cat.name;
                a.onclick = (e) => {
                    e.preventDefault();
                    selectCategory(cat.id, cat.name);
                };
                dropdownContent.appendChild(a);
            });

            const resetLink = document.createElement('a');
            resetLink.href = "#";
            resetLink.textContent = "None";
            resetLink.onclick = (e) => { e.preventDefault(); selectCategory(null, "Categories"); };
            dropdownContent.appendChild(resetLink);

        } catch (e) { console.error("Gagal load categories upload", e); }
    }

    function selectCategory(id, name) {
        uploadSelectedCategoryId = id;
        const btn = document.querySelector('#uploadModal .dropdown-btn');
        if (btn) btn.innerHTML = `${name} <i class="ri-arrow-down-s-line"></i>`;

        const dropdown = document.querySelector("#uploadModal .dropdown");
        if (dropdown) dropdown.classList.remove("show");
    }

    document.addEventListener('DOMContentLoaded', () => {
        setupTagInput();

        //event listener untuk dropdown categories pas upload
        document.addEventListener("click", (e) => {
            // Pastikan hanya handle dropdown di dalam uploadModal agar tidak konflik
            const uploadModal = document.getElementById('uploadModal');
            if (uploadModal && uploadModal.contains(e.target)) {
                const dropdown = uploadModal.querySelector(".dropdown");
                if (dropdown) {
                    if (e.target.closest(".dropdown-btn")) {
                        dropdown.classList.toggle("show");
                    } else {
                        dropdown.classList.remove("show");
                    }
                }
            }
        });
    });

})();