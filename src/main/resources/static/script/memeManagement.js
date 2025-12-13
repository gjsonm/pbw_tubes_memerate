let selectedMemeId = null;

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
  const confirmBtn = document.getElementById("confirmDelete");

  confirmBtn.onclick = async () => {
    try {
      const res = await fetch(`/api/memes/${selectedMemeId}`, {
        method: "DELETE",
      });

      if (!res.ok) {
        throw new Error("Gagal menghapus meme");
      }

      alert("Meme berhasil dihapus ✅");

      // tutup popup
      document.getElementById("deletePopup").style.display = "none";

      // refresh halaman biar data update
      location.reload();
    } catch (err) {
      alert("Terjadi error saat menghapus meme ❌");
      console.error(err);
    }
  };
};

document.getElementById("cancelLock").onclick = () => {
  document.getElementById("lockPopup").style.display = "none";
};
