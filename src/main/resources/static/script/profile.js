const memecards = document.querySelectorAll(".meme-card");

memecards.forEach((memecard) => {
  console.log("card ditemukan:", memecard);
  memecard.addEventListener("click", () => {
    const modal = document.getElementById("memeModal");
    modal.classList.remove("hidden");
    console.log("card diklik");
  });
});
