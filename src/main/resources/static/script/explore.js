const API_MEME = '/api/memes';
const API_COMMENT = '/api/comments';
let tags = [];
let currentOpenMemeId = null;

document.addEventListener('DOMContentLoaded', () => {
    loadFeed();
    loadTrending();
    setupTagInput();
});
//load semua meme yang ada
async function loadFeed() {
    const grid = document.getElementById('feedGrid');
    try {
        const res = await fetch(API_MEME);
        const memes = await res.json();

        grid.innerHTML = '';

        if (memes.length === 0) {
            grid.innerHTML = '<p style="text-align: center; width: 100%; color: #888;">No memes found.</p>';
            return;
        }

        memes.forEach(m => {
            let mediaHtml = '';
            if (m.mediaType === 'VIDEO') {
                mediaHtml = `<video src="${m.fileUrl}" muted onmouseover="this.play()" onmouseout="this.pause()" loop style="width:100%; height:100%; object-fit:cover;"></video>`;
            } else {
                //loading lazy tuh biar kalo udah banyak datanya ga di load dulu, nunggu kita scroll deket ke conten baru di load
                mediaHtml = `<img src="${m.fileUrl}" style="width:100%; height:100%; loading="lazy";object-fit:cover;">`;
            }

            const card = document.createElement('div');
            card.className = 'feed-card';
            card.onclick = () => openMemeModal(m.id);
            card.innerHTML = `
                <div class="feed-image default">
                    ${mediaHtml}
                </div>
                <div class="feed-body">
                    <div class="feed-top">
                        <div>
                            <h4>User #${m.userId}</h4>
                            <small>${m.createdAt ? new Date(m.createdAt).toLocaleDateString() : 'Just now'}</small>
                        </div>
                        <span class="rating">${m.upvoteCount}</span>
                    </div>
                    <p class="feed-desc" style="font-weight:bold; margin-bottom:5px;">${m.title}</p>
                    <p class="feed-desc">${m.caption || ''}</p>
                    <div class="feed-actions">
                        <i class="ri-heart-line"></i>
                        <i class="ri-message-2-line"></i>
                    </div>
                </div>
            `;
            grid.appendChild(card);
        });

    } catch (err) {
        console.error(err);
        grid.innerHTML = '<p style="text-align: center; width: 100%;">Error loading feed.</p>';
    }
}

async function loadTrending() {
    const container = document.getElementById('trendList');
    try {
        const res = await fetch(`${API_MEME}/trending`);
        const memes = await res.json();

        container.innerHTML = '';
        memes.slice(0, 5).forEach(m => {
            container.innerHTML += `
                <div class="trend-item" onclick="openMemeModal(${m.id})" style="cursor:pointer;">
                    <img src="${m.fileUrl}" style="width: 40px; height: 40px; object-fit: cover; border-radius: 4px;">
                    <div class="trend-info">
                        <span>${m.title}</span>
                        <small>${m.upvoteCount} likes</small>
                    </div>
                </div>
            `;
        });
    } catch (err) {
        container.innerHTML = 'Error loading trending.';
    }
}

function openUploadModal() {
    const uploadModal = document.getElementById('uploadModal')
    uploadModal.style.display = 'flex';
    uploadModal.classList.remove("hidden")
}

function closeUploadModal() {
    document.getElementById('uploadModal').style.display = 'none';
    resetUploadForm();
}
//buat kalo mau upload meme bisa dipreview dulu sebelom beneran di post
function previewFile() {
    const file = document.getElementById('fileInput').files[0]; //ambil file dari input user
    const previewContainer = document.getElementById('previewContainer');
    const imgPreview = document.getElementById('imagePreview');
    const videoPreview = document.getElementById('videoPreview');
    const placeholder = document.getElementById('uploadPlaceholder');

    if (file) {
        const reader = new FileReader();
        //onload dipanggil kalo misalnya udah siap datanya oleh reader
        reader.onload = function (e) {
            placeholder.style.display = 'none';
            previewContainer.style.display = 'flex';

            if (file.type.startsWith('video/')) {
                imgPreview.style.display = 'none';
                videoPreview.src = e.target.result;
                videoPreview.style.display = 'block';
            } else {
                videoPreview.style.display = 'none';
                imgPreview.src = e.target.result;
                imgPreview.style.display = 'block'; 
            }
        }
        reader.readAsDataURL(file);
    }
}

async function uploadMeme() {
    const fileInput = document.getElementById('fileInput');
    const title = document.getElementById('titleInput').value;
    const caption = document.getElementById('captionInput').value;

    if (!fileInput.files[0] || !title) {
        alert("Konten dan judul tidak ada!");
        return;
    }
    // masih dummy dulu useridnya blm jadi wkkwkw
    const formData = new FormData();
    formData.append('file', fileInput.files[0]);
    formData.append('title', title);
    formData.append('caption', caption);
    formData.append('userId', 1);

    try {
        const res = await fetch(API_MEME, { method: 'POST', body: formData });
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
    document.getElementById('fileInput').value = '';
    document.getElementById('titleInput').value = '';
    document.getElementById('captionInput').value = '';
    document.getElementById('uploadPlaceholder').style.display = 'flex';
    document.getElementById('previewContainer').style.display = 'none';
    document.getElementById('tagList').innerHTML = '';
    document.getElementById('tagInput').value = '';
    tags = [];
}

function setupTagInput() {
    const tagInput = document.getElementById("tagInput");
    const addTagBtn = document.getElementById("addTagBtn");

    if (addTagBtn) {
        addTagBtn.addEventListener("click", addTag);
    }

    //kalo ada isinya maka bikin tag baru
    if (tagInput) {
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
    let value = tagInput.value.trim();
    if (value === "" || tags.includes(value)) return;

    tags.push(value);
    renderTags();
    tagInput.value = "";
}

function renderTags() {
    const tagList = document.getElementById("tagList");
    tagList.innerHTML = "";
    tags.forEach(tag => {
        let chip = document.createElement("div");
        chip.className = "tag-item";
        chip.style.display = "inline-block";
        chip.style.backgroundColor = "#eee";
        chip.style.padding = "5px 10px";
        chip.style.margin = "2px";
        chip.style.borderRadius = "15px";
        chip.style.fontSize = "0.85rem";

        chip.innerHTML = `${tag} <i class="ri-close-line" style="cursor:pointer; margin-left:5px; vertical-align:middle;"></i>`;

        chip.querySelector("i").addEventListener("click", () => {
            tags = tags.filter(t => t !== tag);
            renderTags();
        });

        tagList.appendChild(chip);
    });
}

//open pop up yang nampilin sebuah meme yang dipanggil / diklik
async function openMemeModal(id) {
    currentOpenMemeId = id;
    const modal = document.getElementById('memeModal');

    document.getElementById('modalCommentsList').innerHTML = '<p style="text-align:center">Loading...</p>';
    clearCommentFile();
    document.getElementById('modalCommentInput').value = '';
    modal.classList.remove('hidden')
    modal.style.display = 'flex';

    try {
        const res = await fetch(`${API_MEME}/${id}`);
        const m = await res.json();

        document.getElementById('modalUsername').innerText = `User #${m.userId}`;
        document.getElementById('modalCaption').innerText = m.caption || "";
        document.getElementById('modalDate').innerText = m.createdAt ? new Date(m.createdAt).toLocaleDateString() : 'Just now';
        document.getElementById('modalLikeCount').innerText = `${m.upvoteCount} likes`;
        document.getElementById('modalCommentCount').innerText = `${m.commentCount || 0} comments`;

        const mediaBox = document.getElementById('modalMediaBox');
        if (m.mediaType === 'VIDEO') {
            mediaBox.innerHTML = `<video src="${m.fileUrl}" controls autoplay style="width:100%; height:100%"></video>`;
        } else {
            mediaBox.innerHTML = `<img src="${m.fileUrl}" style="width:100%; height:100%; object-fit:contain;">`;
        }

        loadComments(id);

    } catch (e) {
        alert("Error loading meme");
        closeMemeModal();
    }
}

function closeMemeModal() {
    document.getElementById('memeModal').style.display = 'none';
    document.getElementById('modalMediaBox').innerHTML = '';
    currentOpenMemeId = null;
}

async function loadComments(id) {
    const list = document.getElementById('modalCommentsList');
    const res = await fetch(`${API_COMMENT}/meme/${id}`);
    const comments = await res.json();

    list.innerHTML = '';
    if (comments.length === 0) {
        list.innerHTML = '<p style="text-align: center; color: grey;">No comments yet.</p>';
        return;
    }

    comments.forEach(c => {
        let mediaHtml = '';
        if (c.mediaFileUrl) {
            mediaHtml = `
                <div style="margin-top: 5px;">
                    <img src="${c.mediaFileUrl}" style="max-height: 100px; border-radius: 4px; border: 1px solid #eee;">
                </div>
            `;
        }

        list.innerHTML += `
            <div class="comment" style="display:flex; margin-bottom:15px;">
                <div class="user" style="margin-right:10px;">
                    <img src="/assets/PP.jpg" style="width:30px; height:30px; border-radius:50%">
                </div>
                <div>
                    <h4 style="margin:0; font-size:0.9rem;">User #${c.userId}</h4>
                    <p style="margin: 2px 0; font-size: 0.9rem;">${c.content || ''}</p>
                    ${mediaHtml}
                    <div class="meta" style="font-size: 0.75rem; color: grey; margin-top: 2px;">
                        ${c.createdAt ? new Date(c.createdAt).toLocaleDateString() : ''}
                    </div>
                </div>
            </div>
        `;
    });
}

//buat liat dulu foto/gif yang ada di komen sblm di komen beneran, bisa di cancel juga 
function previewCommentMedia(input) {
    const previewBox = document.getElementById('commentMediaPreview');
    const previewImg = document.getElementById('previewCommentImg');

    if (input.files && input.files[0]) {
        const reader = new FileReader();
        reader.onload = function (e) {
            previewImg.src = e.target.result;
            previewBox.style.display = 'block';
        }
        reader.readAsDataURL(input.files[0]);
    }
}

//ini cuman ngereset si kontainernya ke kondisi kosong, buat pas mau upload lagi udah berih
function clearCommentFile() {
    const input = document.getElementById('commentFileInput');
    if (input) input.value = "";
    const preview = document.getElementById('commentMediaPreview');
    if (preview) preview.style.display = 'none';
}

//komen yang udah nyambung ke api
async function postComment() {
    const text = document.getElementById('modalCommentInput').value;
    const fileInput = document.getElementById('commentFileInput');
    const file = fileInput ? fileInput.files[0] : null;

    if (!text && !file) return;

    const formData = new FormData();
    formData.append('userId', 1);
    formData.append('memeId', currentOpenMemeId);
    if (text) formData.append('content', text);
    if (file) formData.append('file', file);

    try {
        const res = await fetch(API_COMMENT, { method: 'POST', body: formData });
        if (res.ok) {
            document.getElementById('modalCommentInput').value = '';
            clearCommentFile();
            loadComments(currentOpenMemeId);
        } else {
            alert("Gagal mengirim komentar.");
        }
    } catch (e) { console.error(e); }
}

//kalau klik di luar pop up maka close pop up
window.onclick = function (e) {
    const uploadModal = document.getElementById('uploadModal');
    const memeModal = document.getElementById('memeModal');

    if (e.target == uploadModal) {
        closeUploadModal();
    }
    if (e.target == memeModal) {
        closeMemeModal();
    }
}