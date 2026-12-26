
document.addEventListener("DOMContentLoaded", () => {
    loadProfile();
});

async function loadProfile() {

    if (!getToken()) {
        window.location.href = "login.html";
        return;
    }

    try {
        const user = await apiRequest("/users/profile");

        document.getElementById("profileName").textContent = user.name;
        document.getElementById("userName").textContent = user.name;
        document.getElementById("userEmail").textContent = user.email;

        document.querySelector(".profile-avatar").textContent =
            user.name.charAt(0).toUpperCase();

        document.querySelector(".large-avatar").textContent =
            user.name.charAt(0).toUpperCase();

    } catch (error) {
        alert("Unable to load profile: " + error.message);
    }
}
