document.addEventListener("DOMContentLoaded", () => {
    loadFeed();
    loadTrending();
    setupTagInput();
    loadCategories();

    // redirect ke profile page pas pp diclick
    const navAvatar = document.querySelector(".nav-avatar");
    if (navAvatar) {
        navAvatar.addEventListener("click", () => {
            window.location.href = "pbw_tubes/pbw_tubes.main/templates/home/profile.html";
        });
    }

    // redirect ke login page pas logout diclick
    const logout = document.querySelector(".ri-logout-box-r-line");
    if (logout) {
        logout.addEventListener("click", () => {
            window.location.href = "pbw_tubes/pbw_tubes.main/templates/home/login.html";
        });
    }
});