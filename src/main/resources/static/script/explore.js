(function () {
    const API_MEME = '/api/memes';
    const API_COMMENT = '/api/comments';
    const API_CATEGORIES = '/api/categories';
    let currentMemeList = []; //variable global buat scroll up dan down
    // ambil session id sama role
    const currentUserId = window.currentUserId || 0;
    const currentUserRole = window.currentUserRole || 'GUEST';

  let currentOpenMemeId = null;
  let currentCategory = "All";
  let searchTimeout = null;

  document.addEventListener("DOMContentLoaded", () => {
    loadFeed();
    loadTrending();
    loadCategories();

    //event listener untuk searchbar
    const searchInput = document.getElementById("searchInput");
    if (searchInput) {
      searchInput.addEventListener("input", (e) => {
        clearTimeout(searchTimeout);
        //tunggu 500 detik biar ga request bombing
        searchTimeout = setTimeout(() => {
          handleSearch(e.target.value);
        }, 500);
      });
    }
  });

    window.handleCategoryChange = function (element) {
        currentCategory = element.value;
        const searchInput = document.getElementById('searchInput');
        if (searchInput) searchInput.value = '';
        console.log("Filter Category:", currentCategory);
        loadFeed();
    };

    async function handleSearch(keyword) {
        const grid = document.getElementById("feedGrid");

  async function handleSearch(keyword) {
    const grid = document.getElementById("feedGrid");

    //kalo kosong search barnya(di trim biar spasi ga diitung) maka tampilin semuanya
    if (!keyword || keyword.trim() === "") {
      loadFeed();
      return;
    }

    grid.innerHTML =
      '<p style="text-align: center; width: 100%;">Searching...</p>';

    try {
      //panggil api untuk search
      const res = await fetch(
        `${API_MEME}/search?q=${encodeURIComponent(keyword)}`
      );
      const memes = await res.json();

      renderMemesToGrid(
        memes,
        `Tidak ada meme dengan kata kunci "<strong>${keyword}</strong>".`
      );
    } catch (err) {
      console.error(err);
      grid.innerHTML =
        '<p style="text-align: center; width: 100%;">Error searching memes.</p>';
    }
  }

  function renderMemesToGrid(memes, emptyMessage) {
    const grid = document.getElementById("feedGrid");
    grid.innerHTML = "";

    if (memes.length === 0) {
      grid.innerHTML = `
                <div style="grid-column: 1/-1; text-align: center; padding: 40px; color: #888;">
                    <p>${emptyMessage}</p>
                </div>`;
      return;
    }

    memes.forEach((m) => {
      //cek status meme apakah sudah di like blmm, udah di savedblm
      const isLiked = m.likedByCurrentUser;
      const isSaved = m.savedByCurrentUser;

      //pilih button yang akan menampilkan like nya
      const heartClass = isLiked ? "ri-heart-fill" : "ri-heart-line";
      const heartColor = isLiked ? "red" : "inherit";

      const saveClass = isSaved ? "ri-bookmark-fill" : "ri-bookmark-line";

      let mediaHtml = "";
      if (m.mediaType === "VIDEO") {
        mediaHtml = `<video src="${m.fileUrl}" muted onmouseover="this.play()" onmouseout="this.pause()" loop style="width:100%; height:100%; object-fit:cover;"></video>`;
      } else {
        //loading lazy tuh biar kalo udah banyak datanya ga di load dulu, nunggu kita scroll deket ke conten baru di load
        mediaHtml = `<img src="${m.fileUrl}" style="width:100%; height:100%; object-fit:cover;" loading="lazy">`;
      }

      let tagsHtml = "";
      if (m.tags && m.tags.length > 0) {
        tagsHtml = `<div style="font-size:0.8em; color:#007bff; margin-bottom:5px;">`;
        m.tags.forEach((t) => (tagsHtml += `#${t} `));
        tagsHtml += `</div>`;
      }

      const card = document.createElement("div");
      card.className = "feed-card";

      //biar bisa di feeds nya bisa like jadi tar like harus di stop propagation supaya kalo m=like doang mah gausah open moal popup
      card.innerHTML = `
                <div class="feed-image default" onclick="openMemeModal(${
                  m.id
                })">
                    ${mediaHtml}
                </div>
                <div class="feed-body">
                    <div class="feed-top">
                        <div>
                            <h4>${
                              m.username || "User #" + m.userId
                            }</h4> <!-- Nanti bisa ganti m.username jika DTO sudah ada username -->
                            <small>${
                              m.createdAt
                                ? new Date(m.createdAt).toLocaleDateString()
                                : "Just now"
                            }</small>
                        </div>
                        <span class="rating" id="feed-like-count-${m.id}">${
        m.upvoteCount
      }</span>
                    </div>
                    <p class="feed-desc" style="font-weight:bold; margin-bottom:5px;">${
                      m.title
                    }</p>
                    ${tagsHtml}
                    <p class="feed-desc">${m.caption || ""}</p>
                    <div class="feed-actions" style="display:flex; justify-content:space-between;">
                        <div>
                            <i id="feed-heart-${m.id}" 
                               class="${heartClass}" 
                               style="color: ${heartColor}; cursor: pointer; margin-right: 10px;"
                               onclick="upvoteMeme(${m.id}, event)"></i>
                            <i class="ri-message-2-line" onclick="openMemeModal(${
                              m.id
                            })"></i>
                        </div>
                         <div>
                            <i id="feed-save-${m.id}"
                               class="${saveClass}"
                               style="cursor: pointer;"
                               onclick="saveMeme(${m.id}, event)"></i>
                        </div>
                    </div>
                </div>
            `;
      grid.appendChild(card);
    });
  }

  //load semua meme yang ada
  async function loadFeed() {
    const grid = document.getElementById("feedGrid");

    try {
      let url = `${API_MEME}`;
      if (currentCategory && currentCategory !== "All") {
        //encode uri biar karakter non ascii ga dimasukin ke uri atoga spasi tar eibuat jadi %20 biar ga error di pemrorsesan uri/urlnya
        url += `?category=${encodeURIComponent(currentCategory)}`;
      }
      const res = await fetch(url);
      const memes = await res.json();

      renderMemesToGrid(
        memes,
        `Tidak ada meme di kategori <strong>${currentCategory}</strong>.`
      );
    } catch (err) {
      console.error(err);
      grid.innerHTML =
        '<p style="text-align: center; width: 100%;">Error loading feed.</p>';
    }
  }

    //load semua meme yang ada
    async function loadFeed() {
        const grid = document.getElementById('feedGrid');
        if (!grid) return;

        try {
            let url = `${API_MEME}`;
            if (currentCategory && currentCategory !== 'All') {
                //encode uri biar karakter non ascii ga dimasukin ke uri atoga spasi tar eibuat jadi %20 biar ga error di pemrorsesan uri/urlnya
                url += `?category=${encodeURIComponent(currentCategory)}`;
            } else {
                url += `/random`
            }
            const res = await fetch(url);
            const memes = await res.json();
            currentMemeList = memes;

      if (categoriesChips) {
        categoriesChips.innerHTML = `
                    <label class="radio-chip">
                        <input type="radio" name="category" value="All" checked onchange="handleCategoryChange(this)">
                        <span>All</span>
                    </label>`;

        categories.forEach((cat) => {
          categoriesChips.innerHTML += `
                    <label class="radio-chip">
                        <input type="radio" name="category" value="${cat.name}" onchange="handleCategoryChange(this)">
                        <span>${cat.name}</span>
                    </label>`;
        });
      }
    } catch (e) {
      console.error("Gagal load categories", e);
    }
  }

  //ini buat upvote meme dengan system update ui dan backendnya terpisah jadi ga perlu load ulang
  window.upvoteMeme = async function (memeId, event = null) {
    if (event) event.stopPropagation(); // ini tuh biar kalo user mencet di tombol likenya ya ga kebuka pop up nya soapnya pas bubbling di stop

    const userId = currentUserId;

    //ambil icon bedasrkan ide (idnya dibuat unik tiap card )
    const feedIcon = document.getElementById(`feed-heart-${memeId}`);
    const feedCount = document.getElementById(`feed-like-count-${memeId}`);

    const modalIcon = document.getElementById("modalLikeIcon");
    const modalCount = document.getElementById("modalLikeCountText");

    // tentuin dulu state awalnya liked atau unliked, trus save buat kalo gagal ngelike bisa di revert
    const feedState = feedIcon
      ? {
          className: feedIcon.className,
          color: feedIcon.style.color,
          count: feedCount ? feedCount.innerText : "",
        }
      : null;

    const modalState =
      currentOpenMemeId === memeId && modalIcon
        ? {
            className: modalIcon.className,
            color: modalIcon.style.color,
            count: modalCount ? modalCount.innerText : "",
          }
        : null;

    //buat ambil state saat ini (pilih satu aja)
    const targetIcon = feedIcon || modalIcon;
    if (!targetIcon) return;

    const isCurrentlyLiked = targetIcon.classList.contains("ri-heart-fill");

    //klo state awalnya liked diubah jadi unlike elemennya, kalo unlike diubah jadi like
    const newClass = isCurrentlyLiked ? "ri-heart-line" : "ri-heart-fill";
    const newColor = isCurrentlyLiked ? "inherit" : "red";
    const countChange = isCurrentlyLiked ? -1 : 1;

    // update icon sama jumlah nya (kalo di feed)
    if (feedIcon) {
      feedIcon.className = newClass;
      feedIcon.style.color = newColor;
      if (feedCount)
        feedCount.innerText = parseInt(feedCount.innerText) + countChange;
    }

    // update icon sama jumlahnya (kalo di modal)
    if (modalState) {
      modalIcon.className = newClass;
      modalIcon.style.color = newColor;
      if (modalCount) {
        let curr = parseInt(modalState.count.split(" ")[0]);
        modalCount.innerText = curr + countChange + " likes";
      }
    }

    try {
      //update di backend secara "terpisah"
      const res = await fetch(`${API_MEME}/${memeId}/upvote`, {
        method: "POST",
      }); // Tidak perlu userId param

      if (res.status === 401) {
        alert("Silakan login untuk like.");
        throw new Error("Unauthorized");
      }

      if (!res.ok) throw new Error("Gagal update di server " + res.status);

      const contentType = res.headers.get("content-type");
      if (contentType && contentType.includes("application/json")) {
        const data = await res.json();
        if (!data.success && data.success !== undefined) {
          throw new Error("Gagal update di server");
        }
      } else {
        await res.text();
      }
    } catch (err) {
      //klo ada error revert icon dan jumlah upvote
      if (feedState) {
        feedIcon.className = feedState.className;
        feedIcon.style.color = feedState.color;
        if (feedCount) feedCount.innerText = feedState.count;
      }

      if (modalState) {
        modalIcon.className = modalState.className;
        modalIcon.style.color = modalState.color;
        if (modalCount) modalCount.innerText = modalState.count;
      }
    }
  };

  // untuk save meme yang ga ga perlu reload (mirip sama yangn like)
  window.saveMeme = async function (memeId, event = null) {
    if (event) event.stopPropagation();

    const userId = currentUserId;

    // simpen state awal saved atau belom
    const feedSaveIcon = document.getElementById(`feed-save-${memeId}`);
    const modalSaveIcon = document.getElementById("modalSaveIcon");

    const feedState = feedSaveIcon
      ? { className: feedSaveIcon.className }
      : null;
    const modalState =
      currentOpenMemeId === memeId && modalSaveIcon
        ? { className: modalSaveIcon.className }
        : null;

    const targetIcon = feedSaveIcon || modalSaveIcon;
    if (!targetIcon) return;

    //cek status nya apakah udah di save blm
    const isCurrentlySaved = targetIcon.classList.contains("ri-bookmark-fill");
    const newClass = isCurrentlySaved ? "ri-bookmark-line" : "ri-bookmark-fill";

    // update si logonya misalnya jadi saved atau unsaved
    if (feedSaveIcon) feedSaveIcon.className = newClass;
    if (modalState) modalSaveIcon.className = newClass;

    // update di bagian backednnya secara terpisah sehingga ga usah load lagi
    try {
      const res = await fetch(`${API_MEME}/${memeId}/save`, { method: "POST" }); // Tidak perlu userId param

      if (res.status === 401) {
        alert("Silakan login untuk menyimpan.");
        throw new Error("Unauthorized");
      }

      const data = await res.json();
      if (!data.success) throw new Error("Gagal");
    } catch (err) {
      console.error("Error saving:", err);
      // kalo gagal baru revert ke state awal
      if (feedState) feedSaveIcon.className = feedState.className;
      if (modalState) modalSaveIcon.className = modalState.className;
      alert("Gagal menyimpan meme");
    }
  };

  async function loadTrending() {
    const container = document.getElementById("trendList");
    try {
      const res = await fetch(`${API_MEME}/trending`);
      const memes = await res.json();

      container.innerHTML = "";
      memes.slice(0, 5).forEach((m) => {
        let mediaHtml = "";
        if (m.mediaType === "VIDEO") {
          mediaHtml = `<video src="${m.fileUrl}" muted onmouseover="this.play()" onmouseout="this.pause()" loop style="width:40px; height:40px; object-fit:cover; border-radius: 4px;"></video>`;
        } else {
          mediaHtml = `<img src="${m.fileUrl}" style="width:40px; height:40px; object-fit:cover; border-radius: 4px;" loading="lazy">`;
        }

        // update icon sama jumlahnya (kalo di modal)
        if (modalState) {
            modalIcon.className = newClass;
            modalIcon.style.color = newColor;
            if (modalCount) {
                let curr = parseInt(modalState.count.split(" ")[0]);
                modalCount.innerText = (curr + countChange) + " likes";
            }
        }

        try {
            //update di backend secara "terpisah"
            const res = await fetch(`${API_MEME}/${memeId}/upvote`, { method: 'POST' }); // Tidak perlu userId param

            if (res.status === 401) {
                alert("Silakan login untuk like.");
                throw new Error("Unauthorized");
            }

            if (!res.ok) throw new Error("Gagal update di server " + res.status);

            const contentType = res.headers.get("content-type");
            if (contentType && contentType.includes("application/json")) {
                const data = await res.json();
                if (!data.success && data.success !== undefined) {
                    throw new Error("Gagal update di server");
                }
            } else {
                await res.text();
            }
        } catch (err) {
            //klo ada error revert icon dan jumlah upvote
            if (feedState) {
                feedIcon.className = feedState.className;
                feedIcon.style.color = feedState.color;
                if (feedCount) feedCount.innerText = feedState.count;
            }

            if (modalState) {
                modalIcon.className = modalState.className;
                modalIcon.style.color = modalState.color;
                if (modalCount) modalCount.innerText = modalState.count;
            }
        }
    };

    // untuk save meme yang ga ga perlu reload (mirip sama yangn like)
    window.saveMeme = async function (memeId, event = null) {
        if (event) event.stopPropagation();

        const userId = currentUserId;

        // simpen state awal saved atau belom
        const feedSaveIcon = document.getElementById(`feed-save-${memeId}`);
        const modalSaveIcon = document.getElementById("modalSaveIcon");

        const feedState = feedSaveIcon ? { className: feedSaveIcon.className } : null;
        const modalState =
            currentOpenMemeId === memeId && modalSaveIcon
                ? { className: modalSaveIcon.className }
                : null;

        const targetIcon = feedSaveIcon || modalSaveIcon;
        if (!targetIcon) return;

        //cek status nya apakah udah di save blm
        const isCurrentlySaved = targetIcon.classList.contains("ri-bookmark-fill");
        const newClass = isCurrentlySaved ? "ri-bookmark-line" : "ri-bookmark-fill";

        // update si logonya misalnya jadi saved atau unsaved
        if (feedSaveIcon) feedSaveIcon.className = newClass;
        if (modalState) modalSaveIcon.className = newClass;

        // update di bagian backednnya secara terpisah sehingga ga usah load lagi 
        try {
            const res = await fetch(`${API_MEME}/${memeId}/save`, { method: 'POST' }); // Tidak perlu userId param

            if (res.status === 401) {
                alert("Silakan login untuk menyimpan.");
                throw new Error("Unauthorized");
            }

            const data = await res.json();
            if (!data.success) throw new Error("Gagal");
        } catch (err) {
            console.error("Error saving:", err);
            // kalo gagal baru revert ke state awal
            if (feedState) feedSaveIcon.className = feedState.className;
            if (modalState) modalSaveIcon.className = modalState.className;
            alert("Gagal menyimpan meme");
        }
    };

    async function loadTrending() {
        const container = document.getElementById('trendList');
        try {
            const res = await fetch(`${API_MEME}/trending`);
            const memes = await res.json();
            if (!container) return;

            container.innerHTML = '';
            memes.slice(0, 5).forEach(m => {
                let mediaHtml = '';
                if (m.mediaType === 'VIDEO') {
                    mediaHtml = `<video src="${m.fileUrl}" muted onmouseover="this.play()" onmouseout="this.pause()" loop style="width:40px; height:40px; object-fit:cover; border-radius: 4px;"></video>`;
                } else {
                    mediaHtml = `<img src="${m.fileUrl}" style="width:40px; height:40px; object-fit:cover; border-radius: 4px;" loading="lazy">`;
                }

                container.innerHTML += `
                    <div class="trend-item" onclick="openMemeModal(${m.id})" style="cursor:pointer;">
                        ${mediaHtml}
                        <div class="trend-info">
                            <span>${m.title}</span>
                            <small>${m.upvoteCount} likes</small>
                        </div>
                    </div>
                `;
      });
    } catch (err) {
      container.innerHTML = "Error loading trending.";
    }
  }

  //open pop up yang nampilin sebuah meme yang dipanggil / diklik
  window.openMemeModal = async function (id) {
    currentOpenMemeId = id;
    const modal = document.getElementById("memeModal");

    document.getElementById("modalCommentsList").innerHTML =
      '<p style="text-align:center">Loading...</p>';
    clearCommentFile();
    document.getElementById("modalCommentInput").value = "";

    //tombolnya di reset dulu aja ke default
    const modalLikeIcon = document.getElementById("modalLikeIcon");
    if (modalLikeIcon) {
      modalLikeIcon.className = "ri-heart-line";
      modalLikeIcon.style.color = "inherit";
    }

    const modalSaveIcon = document.getElementById("modalSaveIcon");
    if (modalSaveIcon) {
      modalSaveIcon.className = "ri-bookmark-line";
    }

        //dapetin index di meme list dimana skrg idnya  
        const idx = currentMemeList.findIndex(m => m.id === id);
        const prevBtn = document.querySelector('.nav-left');
        const nextBtn = document.querySelector('.nav-right');
        //ini buat tombol next sama prev
        if (prevBtn) prevBtn.style.display = (idx > 0) ? 'flex' : 'none';
        if (nextBtn) nextBtn.style.display = (idx < currentMemeList.length - 1 && idx !== -1) ? 'flex' : 'none';

        document.getElementById("modalCommentsList").innerHTML =
            '<p style="text-align:center">Loading...</p>';
        clearCommentFile();
        document.getElementById("modalCommentInput").value = "";

    //tampilkan popup
    modal.classList.remove("hidden");
    modal.style.display = "flex";
    if (ownerControls) ownerControls.style.display = "none";

    try {
      const res = await fetch(`${API_MEME}/${id}`);
      const m = await res.json();
      console.log(m);

      //cek udah pernah di like blm
      const isLiked = m.likedByCurrentUser;

      //cek udah pernah di save blm
      const isSaved = m.savedByCurrentUser;

      //username uploader meme
      document.getElementById("modalUsername").innerText = `${
        m.username || "User #" + m.userId
      }`;
      //foto profile uploader meme
      const modalUserPic = document.getElementById("modalUserPic");
      if (modalUserPic) {
        modalUserPic.src = m.userProfilePic || "/assets/PP.jpg";
        console.log(m.userProfilePic);
      }

      //cek yang mau lockk olom komen itu admin atau owner
      const isOwner = m.userId === currentUserId;
      const isModerator = currentUserRole === "MODERATOR";

      if (isOwner || isModerator) {
        if (ownerControls) {
          ownerControls.style.display = "block";
          if (m.locked) {
            lockBtn.className = "ri-lock-2-fill";
            lockBtn.style.color = "red";
          } else {
            lockBtn.className = "ri-lock-unlock-line";
            lockBtn.style.color = "inherit";
          }
        }
      }

      // Atur visibilitas input komentar
      if (m.locked) {
        if (inputArea) inputArea.style.display = "none";
        if (lockedMsg) lockedMsg.style.display = "block";
      } else {
        if (inputArea) inputArea.style.display = "flex";
        if (lockedMsg) lockedMsg.style.display = "none";
      }

      let tagsHtml = "";
      if (m.tags && m.tags.length > 0) {
        tagsHtml = '<div style="margin-top:5px;">';
        m.tags.forEach((tag) => {
          tagsHtml += `<span style="color:#007bff; font-weight:600; margin-right:5px; cursor:pointer;">#${tag}</span>`;
        });
        tagsHtml += "</div>";
      }

      document.getElementById("modalCaption").innerHTML =
        (m.caption || "") + tagsHtml;
      document.getElementById("modalDate").innerText = m.createdAt
        ? new Date(m.createdAt).toLocaleDateString()
        : "Just now";

      const modalLikeText = document.getElementById("modalLikeCountText");

      if (modalLikeText) modalLikeText.innerText = `${m.upvoteCount} likes`;

      const modalCommentCount = document.getElementById("modalCommentCount");
      if (modalCommentCount)
        modalCommentCount.innerText = `${m.commentCount || 0} comments`;

      const heartClass = isLiked ? "ri-heart-fill" : "ri-heart-line";
      const heartColor = isLiked ? "red" : "inherit";
      const saveClass = isSaved ? "ri-bookmark-fill" : "ri-bookmark-line";

      //generate struktur dari pop upnya itu sendiri
      const actionsLeft = document.querySelector("#memeModal .actions-left");
      if (actionsLeft) {
        actionsLeft.innerHTML = `
                    <span onclick="upvoteMeme(${
                      m.id
                    })" style="cursor:pointer; display:flex; align-items:center; gap:5px;">
                        <i id="modalLikeIcon" class="${heartClass}" style="color:${heartColor}; font-size:1.1rem;"></i> 
                        <span id="modalLikeCountText" class="action-text">${
                          m.upvoteCount
                        } likes</span>
                    </span>
                    <span class="action-text" id="commentCounter"><i class="ri-chat-1-line"></i> ${
                      m.commentCount || 0
                    } comments</span>
                `;
      }

      //generate si tombol save nya
      const actionsRight = document.querySelector("#memeModal .actions-right");
      if (actionsRight) {
        actionsRight.innerHTML = `
                    <i id="modalSaveIcon" 
                       class="${saveClass}" 
                       style="font-size: 1.4rem; cursor: pointer;"
                       onclick="saveMeme(${m.id})"></i>
                `;
      }

      //masukon meme video atau fotonya
      const mediaBox = document.getElementById("modalMediaBox");
      if (m.mediaType === "VIDEO") {
        mediaBox.innerHTML = `<video src="${m.fileUrl}" controls autoplay style="width:100%; height:100%" ondblclick="upvoteMeme(${m.id}, event)";></video>`;
      } else {
        mediaBox.innerHTML = `<img src="${m.fileUrl}" style="width:100%; height:100%; object-fit:contain;" ondblclick="upvoteMeme(${m.id}, event)";>`;
      }

      //load commentnya
      loadComments(id);
    } catch (e) {
      console.error(e);
      alert("Error loading meme");
      window.closeMemeModal();
    }
  };

  //lock kolom komentar meme
  window.toggleLockMeme = async function () {
    const lockBtn = document.getElementById("lockBtn");
    const isCurrentlyLocked = lockBtn.classList.contains("ri-lock-2-fill");
    const newStatus = !isCurrentlyLocked;

    try {
      const res = await fetch(
        `${API_MEME}/${currentOpenMemeId}/lock?locked=${newStatus}`,
        { method: "POST" }
      );
      const data = await res.json();
      if (data.success) {
        openMemeModal(currentOpenMemeId);
      } else {
        alert("Gagal: " + data.message);
      }
    } catch (e) {
      alert("Terjadi kesalahan koneksi.");
    }
  };

  window.closeMemeModal = function () {
    document.getElementById("memeModal").style.display = "none";
    document.getElementById("modalMediaBox").innerHTML = "";
    currentOpenMemeId = null;
  };

  async function loadComments(id) {
    const list = document.getElementById("modalCommentsList");
    const res = await fetch(`${API_COMMENT}/meme/${id}/top`);
    const comments = await res.json();

    list.innerHTML = "";
    if (comments.length === 0) {
      list.innerHTML =
        '<p style="text-align: center; color: grey;">No comments yet.</p>';
      return;
    }

    comments.forEach((c) => {
      // tiap komen diliat apakah sudah pernah user ini ngeupvote blm komennya
      const isLiked = c.likedByCurrentUser;

      //buat nentuin tampilan upvote dan unvote
      const heartClass = isLiked ? "ri-heart-fill" : "ri-heart-line";
      const heartColor = isLiked ? "red" : "inherit";

      let mediaHtml = "";
      //ini tampilih gif atau gambar yang ada
      if (c.mediaFileUrl) {
        mediaHtml = `
                    <div style="margin-top: 5px;">
                        <img src="${c.mediaFileUrl}" style="max-height: 100px; border-radius: 4px; border: 1px solid #eee;">
                    </div>
                `;
      }

      //ini generate tiap komennya
      list.innerHTML += `
                <div class="comment" style="display:flex; justify-content: space-between; align-items: flex-start; margin-bottom:15px; width: 100%;" >
                    <!-- ini bagian kiri untuk pp, username, tanggal, gif klo ada-->
                    <div style="display: flex; gap: 10px; flex: 1; cursor: pointer; user-select: none;" ondblclick="upvoteComment(${
                      c.id
                    })">
                        <div class="user">
                            <img src="${
                              c.userProfilePic || "/assets/PP.jpg"
                            }" style="width:30px; height:30px; border-radius:50%; object-fit: cover;">
                        </div>
                        <div style="word-break: break-word;">
                            <h4 style="margin:0; font-size:0.9rem;">${
                              c.username
                            }</h4>
                            <p style="margin: 2px 0; font-size: 0.9rem;">${
                              c.content || ""
                            }</p>
                            ${mediaHtml}
                            <div class="meta" style="font-size: 0.75rem; color: grey; margin-top: 2px;">
                                ${
                                  c.createdAt
                                    ? new Date(c.createdAt).toLocaleDateString()
                                    : ""
                                }
                            </div>
                        </div>
                    </div>

                    <!-- ini bagian kanan untuk bagian upvote dan unvote heart-->
                    <div style="display:flex; flex-direction:column; align-items:center; min-width: 30px; margin-left: 10px;"> 
                        <i id="heart-icon-${c.id}"  
                           class="${heartClass}" 
                           onclick="upvoteComment(${c.id})" 
                           style="cursor: pointer; font-size: 1.1rem; transition: 0.2s; color: ${heartColor};">
                        </i>
                        <span id="like-count-${
                          c.id
                        }" style="font-size: 0.7rem; color: #555;">${
        c.upvoteCount || "0"
      }</span> 
                    </div>

                </div>
            `;
    });
  }

  //fungsinya sih ngeupdate tampilan di frontend tapi send data di backend, ga perlu selalu reload page
  window.upvoteComment = async function (commentId) {
    // ambil icon hati yg penuh ato yang garis doang skrg sama jumlah upvotenya
    const icon = document.getElementById(`heart-icon-${commentId}`);
    const countSpan = document.getElementById(`like-count-${commentId}`);

    //variable temp buat kalo tar ternyata ada error di backend bisa  di revert
    const previousClass = icon.className;
    const previousColor = icon.style.color;
    const previousCount = parseInt(countSpan.innerText);

    //cek apakah user sedang like atau ngga
    const isCurrentlyLiked = icon.classList.contains("ri-heart-fill");

    if (isCurrentlyLiked) {
      // kalo udah like maka unlike
      icon.classList.replace("ri-heart-fill", "ri-heart-line");
      icon.style.color = "inherit";
      countSpan.innerText = Math.max(0, previousCount - 1);
    } else {
      // klo blm like jadi like
      icon.classList.replace("ri-heart-line", "ri-heart-fill");
      icon.style.color = "red";
      countSpan.innerText = previousCount + 1;
    }

    try {
      //kirim ke backend tapi ga perlu load karena tampilan udah dibenerin
      const res = await fetch(`${API_COMMENT}/${commentId}/upvote`, {
        method: "POST",
      }); // userId dihapus

      if (res.status === 401) {
        //klo ada error revert icon dan jumlah upvote
        icon.className = previousClass;
        icon.style.color = previousColor;
        countSpan.innerText = previousCount;
        alert("Silakan login untuk like komentar.");
        return;
      }

      if (!res.ok) {
        throw new Error("Gagal update di server  " + res.status);
      }

      const contentType = res.headers.get("content-type");
      //cek apakah returnnya json atau text soalnya kita ngiriminnya text
      if (contentType && contentType.includes("application/json")) {
        const data = await res.json();
        if (!data.success && data.success !== undefined) {
          throw new Error("Gagal update di server");
        }
      } else {
        //klo text sih harusnya udah berhasil
        await res.text();
      }
    } catch (err) {
      console.error("Error upvoting:", err);

      //klo ada error revert icon dan jumlah upvote
      icon.className = previousClass;
      icon.style.color = previousColor;
      countSpan.innerText = previousCount;
      alert("Gagal melakukan like/unlike.");
    }
  };

  //buat liat dulu foto/gif yang ada di komen sblm di komen beneran, bisa di cancel juga
  window.previewCommentMedia = function (input) {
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
  };

  //ini cuman ngereset si kontainernya ke kondisi kosong, buat pas mau upload lagi udah berih
  window.clearCommentFile = function () {
    const input = document.getElementById("commentFileInput");
    if (input) input.value = "";
    const preview = document.getElementById("commentMediaPreview");
    if (preview) preview.style.display = "none";
  };

  //komen yang udah nyambung ke api
  window.postComment = async function () {
    const text = document.getElementById("modalCommentInput").value;
    const fileInput = document.getElementById("commentFileInput");
    const file = fileInput ? fileInput.files[0] : null;

    if (!text && !file) return;

    const formData = new FormData();
    formData.append("memeId", currentOpenMemeId);
    if (text) formData.append("content", text);
    if (file) formData.append("file", file);
    const commentCounter = document.getElementById("commentCounter");
    if (commentCounter)
      commentCounter.innerText =
        parseInt(commentCounter.innerText) + 1 + " comments";

    try {
      const res = await fetch(API_COMMENT, { method: "POST", body: formData });

      if (res.status === 401) {
        alert("Silakan login untuk komentar.");
        return;
      }

    //ini cuman ngereset si kontainernya ke kondisi kosong, buat pas mau upload lagi udah berih
    window.clearCommentFile = function () {
        const input = document.getElementById("commentFileInput");
        if (input) input.value = "";
        const preview = document.getElementById("commentMediaPreview");
        if (preview) preview.style.display = "none";
    };

    //komen yang udah nyambung ke api
    window.postComment = async function () {
        const text = document.getElementById("modalCommentInput").value;
        const fileInput = document.getElementById("commentFileInput");
        const file = fileInput ? fileInput.files[0] : null;

        if (!text && !file) return;

        const formData = new FormData();
        formData.append('memeId', currentOpenMemeId);
        if (text) formData.append('content', text);
        if (file) formData.append('file', file);
        const commentCounter = document.getElementById("commentCounter")
        if (commentCounter) commentCounter.innerText = (parseInt(commentCounter.innerText) + 1) + " comments";

        try {
            const res = await fetch(API_COMMENT, { method: "POST", body: formData });

            if (res.status === 401) {
                alert("Silakan login untuk komentar.");
                return;
            }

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
    };

    window.prevMeme = function (event) {
        if (event) event.stopPropagation(); //ini tuh biar ga ketutup si pop upnya kan kalo klik dimanapun selain di pop up disetnya close 
        navigateMeme(-1);
    }

    window.nextMeme = function (event) {
        if (event) event.stopPropagation();  //ini tuh biar ga ketutup si pop upnya kan kalo klik dimanapun selain di pop up disetnya close 
        navigateMeme(1);
    }

    function navigateMeme(direction) {
        if (!currentOpenMemeId || currentMemeList.length === 0) return;
        //cari index meme yang sedang dibuka
        const currentIndex = currentMemeList.findIndex(m => m.id === currentOpenMemeId);

        //kalo index ga ditemukan di meme list 
        if (currentIndex === -1) return;

        let newIndex = currentIndex + direction;

        //ini biar kalo abis ga balik lagi ke akhir / awal
        if (newIndex < 0) {
            return; 
        }
        if (newIndex >= currentMemeList.length) {
            return; 
        }

        const nextMeme = currentMemeList[newIndex];
        openMemeModal(nextMeme.id);
    }

})();