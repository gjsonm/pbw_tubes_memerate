let selectedMemeId = null;

document.querySelectorAll(".delete-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    selectedMemeId = btn.dataset.id;
    document.getElementById("deletePopup").style.display = "flex";
  });
});

document.getElementById("confirmDelete").onclick = async () => {
  const confirmBtn = document.getElementById("confirmDelete");

  const toggleStatus = document.querySelector(
    `button[data-id="${selectedMemeId}"]`
  );
  const lockIcon = toggleStatus.querySelector("i");
  const isCurrentlyDisabled = lockIcon.classList.contains("status-inactive");
  const newStatus = !isCurrentlyDisabled;

  try {
    if (isCurrentlyDisabled) {
      const res = await fetch(`/user/enable/${selectedMemeId}`, {
        method: "POST",
      });
      if (!res.ok) {
        throw new Error("Gagal");
      } else {
        alert("Berhasil mengaktifkan user");
      }
    } else {
      const res = await fetch(`/user/disable/${selectedMemeId}`, {
        method: "POST",
      });
      if (!res.ok) {
        throw new Error("Gagal");
      } else {
        alert("Berhasil menonaktifkan user");
      }
    }
    // tutup popup
    document.getElementById("deletePopup").style.display = "none";

    // refresh halaman biar data update
    location.reload();
  } catch (err) {
    alert("Terjadi error");
    console.error(err);
  }
};

document.getElementById("cancelDelete").onclick = () => {
  document.getElementById("deletePopup").style.display = "none";
};
