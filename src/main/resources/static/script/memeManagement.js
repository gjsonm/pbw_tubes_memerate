let selectedMemeId = null;
const API_MEME = "/api/memes";

document.querySelectorAll(".delete-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    selectedMemeId = btn.dataset.id;
    document.getElementById("deletePopup").style.display = "flex";
  });
});

document.getElementById("confirmDelete").onclick = async () => {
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

document.getElementById("confirmLock").onclick = async () => {
  const lockBtn = document.querySelector(`button[data-id="${selectedMemeId}"]`);
  const lockIcon = lockBtn.querySelector("i");
  const isCurrentlyLocked = lockIcon.classList.contains("status-inactive");
  const newStatus = !isCurrentlyLocked;

  console.log(newStatus);
  try {
    const res = await fetch(
      `${API_MEME}/${selectedMemeId}/lock?locked=${newStatus}`,
      { method: "POST" }
    );
    const data = await res.json();
    if (data.success) {
      if (newStatus == true) {
        alert("Comment section succesfully locked");
      } else {
        alert("Comment section succesfully unlocked");
      }
    } else {
      alert("Error: " + data.message);
    }
  } catch (e) {
    alert("Error Occured");
  }

  // tutup popup
  document.getElementById("lockPopup").style.display = "none";
  lockBtn.classList.remove("status-inactive");
  lockBtn.classList.add("status-active");

  // refresh halaman biar data update
  location.reload();
};

document.getElementById("cancelLock").onclick = () => {
  document.getElementById("lockPopup").style.display = "none";
};
