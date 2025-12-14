let selectedMemeId = null;
const API_MEME = "/api/memes";

document.querySelectorAll(".delete-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    selectedMemeId = btn.dataset.id;
    document.getElementById("deletePopup").style.display = "flex";
  });
});

document.getElementById("confirmDelete").onclick = () => {
  const confirmBtn = document.getElementById("confirmDelete");

  confirmBtn.onclick = async () => {
    try {
      const res = await fetch(`/api/memes/${selectedMemeId}`, {
        method: "DELETE",
      });

      if (!res.ok) {
        throw new Error("Gagal menghapus meme");
      }

      alert("Meme berhasil dihapus");

      // tutup popup
      document.getElementById("deletePopup").style.display = "none";

      // refresh halaman biar data update
      location.reload();
    } catch (err) {
      alert("Terjadi error saat menghapus meme");
      console.error(err);
    }
  };
};

document.getElementById("cancelDelete").onclick = () => {
  document.getElementById("deletePopup").style.display = "none";
};

// INI BUAT LOCK
document.querySelectorAll(".lock-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    selectedMemeId = btn.dataset.id;
    document.getElementById("lockPopup").style.display = "flex";
  });
});

document.getElementById("confirmLock").onclick = () => {
  const confirmBtn = document.getElementById("confirmLock");
  const lockBtn = document.getElementById("lockBtn");
  const isCurrentlyLocked = lockBtn.classList.contains("ri-lock-2-fill");
  const newStatus = !isCurrentlyLocked;

  confirmBtn.onclick = async () => {
    try {
      const res = await fetch(`/api/memes/${selectedMemeId}`, {
        method: "DELETE",
      });

      try {
        const res = await fetch(
          `${API_MEME}/${currentOpenMemeId}/lock?locked=${newStatus}`,
          { method: "POST" }
        );
        const data = await res.json();
        if (data.success) {
          alert("Comment section succesfully locked");
        } else {
          alert("Error: " + data.message);
        }
      } catch (e) {
        alert("Terjadi kesalahan koneksi.");
      }

      // tutup popup
      document.getElementById("deletePopup").style.display = "none";

      // refresh halaman biar data update
      location.reload();
    } catch (err) {
      alert("Error Occured");
      console.error(err);
    }
  };
};

document.getElementById("cancelLock").onclick = () => {
  document.getElementById("lockPopup").style.display = "none";
};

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
