// UNTUK POST AN MEME
const memecards = document.querySelectorAll(".meme-card");

// memecards.forEach((memecard) => {
//   console.log("card ditemukan:", memecard);
//   memecard.addEventListener("click", () => {
//     const modal = document.querySelector(".memepopup");
//     modal.classList.remove("hidden");
//     modal.style.display = "flex"; // Pastikan modal ditampilkan
//     console.log("card diklik");
//   });
// });

function showMemeDetail(memeId) {
  // ID dari popup yang ingin ditampilkan
  const targetPopupId = 'popup-' + memeId;
  const targetPopup = document.getElementById(targetPopupId);

  if (targetPopup) {
    targetPopup.classList.remove('hidden');
    targetPopup.style.display = "flex"; // biar nongol lagi
  }
}

function closePopup() {
  const memepopup = document.querySelectorAll(".memepopup");
  memepopup.forEach(modal => {
    modal.classList.add("hidden");
    modal.style.display = "none";
  });
  currentOpenMemeId = null;
}

// biar kalo klik diluar overlay bakal ketutup jg
window.onclick = function (e) {
  const memepopup = document.querySelectorAll(".memepopup");
  const uploadModal = document.getElementById("uploadModal");

  memepopup.forEach(memepopup => {
    if (e.target === memepopup) {
      closePopup();
    }
  });

  if (e.target === uploadModal) {
    closeUploadModal(); // Pastikan closeUploadModal didefinisikan
  }
};

// ini buat post comment
async function postComment() {
  const text = document.getElementById("modalCommentInput").value;
  const fileInput = document.getElementById("commentFileInput");
  const file = fileInput ? fileInput.files[0] : null;

  if (!text && !file) return;

  const formData = new FormData();
  formData.append("userId", 1);
  formData.append("memeId", currentOpenMemeId);
  if (text) formData.append("content", text);
  if (file) formData.append("file", file);
  const commentCounter = document.getElementById("commentCounter");
  if (commentCounter)
    commentCounter.innerText =
      parseInt(commentCounter.innerText) + 1 + " comments";

  try {
    const res = await fetch(API_COMMENT, { method: "POST", body: formData });
    if (res.ok) {
      document.getElementById("modalCommentInput").value = "";
      clearCommentFile();
      loadComments(currentOpenMemeId);
    } else {
      alert("Gagal mengirim komentar.");
    }
  } catch (e) {
    console.error(e);
  }
}

function previewCommentMedia(input) {
  const previewBox = document.getElementById("commentMediaPreview");
  const previewImg = document.getElementById("previewCommentImg");

  if (input.files && input.files[0]) {
    const reader = new FileReader();
    reader.onload = function (e) {
      previewImg.src = e.target.result;
      previewBox.style.display = "block";
    };
    reader.readAsDataURL(input.files[0]);
  }
}

function clearCommentFile() {
  const input = document.getElementById("commentFileInput");
  if (input) input.value = "";
  const preview = document.getElementById("commentMediaPreview");
  if (preview) preview.style.display = "none";
}


// UNTUK MODAL CREATE POST
function openUploadModal() {
  const uploadModal = document.getElementById("uploadModal");
  uploadModal.style.display = "flex";
  uploadModal.classList.remove("hidden");
}

function closeUploadModal() {
  document.getElementById("uploadModal").style.display = "none";
  resetUploadForm();
}

function previewFile() {
  const file = document.getElementById("fileInput").files[0]; //ambil file dari input user
  const previewContainer = document.getElementById("previewContainer");
  const imgPreview = document.getElementById("imagePreview");
  const videoPreview = document.getElementById("videoPreview");
  const placeholder = document.getElementById("uploadPlaceholder");

  if (file) {
    const reader = new FileReader();
    //onload dipanggil kalo misalnya udah siap datanya oleh reader
    reader.onload = function (e) {
      placeholder.style.display = "none";
      previewContainer.style.display = "flex";

      if (file.type.startsWith("video/")) {
        imgPreview.style.display = "none";
        videoPreview.src = e.target.result;
        videoPreview.style.display = "block";
      } else {
        videoPreview.style.display = "none";
        imgPreview.src = e.target.result;
        imgPreview.style.display = "block";
      }
    };
    reader.readAsDataURL(file);
  }
}

async function uploadMeme() {
  const fileInput = document.getElementById("fileInput");
  const title = document.getElementById("titleInput").value;
  const caption = document.getElementById("captionInput").value;

  if (!fileInput.files[0] || !title) {
    alert("Konten dan judul tidak ada!");
    return;
  }
  // masih dummy dulu useridnya blm jadi wkkwkw
  const formData = new FormData();
  formData.append("file", fileInput.files[0]);
  formData.append("title", title);
  formData.append("caption", caption);
  formData.append("userId", 1);

  try {
    const res = await fetch(API_MEME, { method: "POST", body: formData });
    if (res.ok) {
      closeUploadModal();
      loadFeed();
    } else {
      alert("Gagal mengupload meme.");
    }
  } catch (err) {
    console.error(err);
    alert("Error mengupload meme.");
  }
}

//upload
function resetUploadForm() {
  document.getElementById("fileInput").value = "";
  document.getElementById("titleInput").value = "";
  document.getElementById("captionInput").value = "";
  document.getElementById("uploadPlaceholder").style.display = "flex";
  document.getElementById("previewContainer").style.display = "none";
  document.getElementById("tagList").innerHTML = "";
  document.getElementById("tagInput").value = "";
  tags = [];
}