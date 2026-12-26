
// Login user
async function loginUser(event) {
    event.preventDefault();

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    try {
        const response = await apiRequest("/auth/login", "POST", {
            email,
            password
        });

        localStorage.setItem("token", response.token);
        localStorage.setItem("email", response.email);

        alert("Login successful!");

        window.location.href = "dashboard.html";

    } catch (error) {
        alert(error.message);
    }
}

// Register user
async function registerUser(event) {
    event.preventDefault();

    const name = document.getElementById("name").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    try {
        await apiRequest("/auth/register", "POST", {
            name,
            email,
            password
        });

        alert("Registration successful! Please login.");

        window.location.href = "login.html";

    } catch (error) {
        alert(error.message);
    }
}
