const API_MEME = '/api/memes';
const API_COMMENT = '/api/comments';
let selectedMemeId = null; //buat kalo di klik si salah satu memenya bakal keluar pop up gitu, nah ini buat set idnya

document.addEventListener('DOMContentLoaded', () => {
    loadAllMeme();
});

async function loadAllMeme() {
    const grid = document.getElementById('memeGrid');
    try {
        const res = await fetch(API_MEME);
        const memes = await res.json();

        grid.innerHTML = '';

        //kalo data dari db kosong
        if (memes.length === 0) {
            grid.innerHTML = '<p style="text-align:center; width:100%;">Belum ada meme.</p>';
            return;
        }

        memes.forEach(m => {
            const media = m.mediaType === 'VIDEO' ? `<video src="${m.fileUrl}" muted></video>`
                : `<img src="${m.fileUrl}" loading="lazy">`;
            //loading lazy tuh biar ga langsung di load si gambarnya biar ga berat
            //tar diload pas user ngescroll udah deket ke gambar itu

            const div = document.createElement('div');
            div.className = 'meme-card';
            div.onclick = () => openPopup(m.id);
            //bikin biar kalo yg memenya video kalo di hover bisa ngeplay dan kalo ga ya stop
            if (m.mediaType === 'VIDEO') {
                div.innerHTML = `<video src="${m.fileUrl}" muted></video>`;
                const video = div.querySelector('video');

                div.addEventListener('mouseenter', () => video.play());
                div.addEventListener('mouseleave', () => {
                    video.pause();
                    video.currentTime = 0;
                });
            } else {
                div.innerHTML = `<img src="${m.fileUrl}" loading="lazy">`;
            }

            grid.appendChild(div);
        });
    } catch (e) { console.error(e); }
}

async function openPopup(id) {
    selectedMemeId = id;
    const modal = document.getElementById('memeModal');

    document.getElementById('modalCommentsList').innerHTML = '<p style="text-align:center">Loading...</p>';
    clearCommentFile();
    document.getElementById('modalCommentInput').value = '';

    modal.style.display = 'flex';

    try {
        //ambil data dari backend buat ditampilin si baris barisnya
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

    } catch (e) { alert("Error loading meme"); }
}

async function loadComments(id) {
    //ambil semua komen termasuk si gif ato gambarnya dari api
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
        //ini ppnya masih hardcode wkakwk TODO : benerin pp
        list.innerHTML += `
            <div class="comment">
                <div class="user">
                    <img src="/assets/PP.jpg" style="width:24px; height:24px; border-radius:50%">
                    <h4>User #${c.userId}</h4>
                </div>
                <div style="margin-left: 34px;">
                    <p style="margin: 0; font-size: 0.9rem;">${c.content || ''}</p>
                    ${mediaHtml}
                    <div class="meta" style="font-size: 0.75rem; color: grey; margin-top: 2px;">
                        ${c.createdAt ? new Date(c.createdAt).toLocaleDateString() : ''} • Reply
                    </div>
                </div>
            </div>
        `;
    });
}

//ini tuh buat kalo mau upload komen yg ada gif / gambarnya dikasi preview dulu , bisa di cancel juga
function previewCommentMedia(input) {
    const previewBox = document.getElementById('commentMediaPreview');
    const previewImg = document.getElementById('previewCommentImg');

    //cek dulu ada ga filenya
    if (input.files && input.files[0]) {
        //ini filenya dibaca di browsernya dia jadi blm di kirim ke server
        const reader = new FileReader();
        //kalo reader udah baca filenya dia akan panggil si execute 
        reader.onload = function (e) {
            previewImg.src = e.target.result;
            previewBox.style.display = 'block';
        }
        //ini tuh ngeset si filenya biar bisa dibaca (jadi data string )
        reader.readAsDataURL(input.files[0]);
    }
}

// kosongin komennya (biar tar pas abis komen udh bersih si bagian komennya)
function clearCommentFile() {
    document.getElementById('commentFileInput').value = "";
    document.getElementById('commentMediaPreview').style.display = 'none';
}


async function postComment() {
    const text = document.getElementById('modalCommentInput').value;
    const fileInput = document.getElementById('commentFileInput');
    const file = fileInput.files[0];

    //minimal mah ada file / text klo mo komen
    if (!text && !file) return;

    const formData = new FormData();
    formData.append('userId', 1); //dummy dulu aja blm pake session 
    formData.append('memeId', selectedMemeId);
    if (text) formData.append('content', text);
    if (file) formData.append('file', file);

    try {
        //kirim ntar ke backend pake post 
        const res = await fetch(API_COMMENT, { method: 'POST', body: formData });
        if (res.ok) {
            document.getElementById('modalCommentInput').value = '';
            clearCommentFile();
            loadComments(selectedMemeId); //load ulang si komennya yg baru ditambah
        } else {
            alert("Gagal mengirim komentar.");
        }
    } catch (e) { console.error(e); }
}


function closePopUp() {
    document.getElementById('memeModal').style.display = 'none';
    document.getElementById('modalMediaBox').innerHTML = ''; // Stop video
}

window.onclick = function (e) {
    if (e.target == document.getElementById('memeModal')) closePopUp();
}