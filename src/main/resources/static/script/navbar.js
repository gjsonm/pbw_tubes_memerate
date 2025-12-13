document.addEventListener("DOMContentLoaded", () => {
    // redirect ke profile page pas pp diclick
    const navAvatar = document.querySelector(".nav-avatar");
    if (navAvatar) {
        navAvatar.addEventListener("click", () => {
            window.location.href = "/profile";
        });
    }

    // redirect ke login page pas logout diclick
    const logout = document.querySelector(".ri-logout-box-r-line");
    if (logout) {
        logout.addEventListener("click", () => {
            window.location.href = "/logout";
        });
    }
});