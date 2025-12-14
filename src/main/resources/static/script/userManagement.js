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
      const res = await fetch(`/user/${selectedMemeId}`, {
        method: "DELETE",
      });

      if (!res.ok) {
        throw new Error("Gagal menonaktifkan user");
      }

      alert("User berhasil dinonaktifkan");

      // tutup popup
      document.getElementById("deletePopup").style.display = "none";

      // refresh halaman biar data update
      location.reload();
    } catch (err) {
      alert("Terjadi error");
      console.error(err);
    }
  };
};

document.getElementById("cancelDelete").onclick = () => {
  document.getElementById("deletePopup").style.display = "none";
};
