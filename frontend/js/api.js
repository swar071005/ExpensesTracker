// // Central place for frontend API calls. Update this URL when the backend is running.
// const API_BASE_URL = "http://localhost:8080/api";

// async function apiRequest(path, options = {}) {
//   const response = await fetch(`${API_BASE_URL}${path}`, {
//     headers: { "Content-Type": "application/json", ...(options.headers || {}) },
//     ...options
//   });
//   if (!response.ok) {
//     const message = await response.text();
//     throw new Error(message || `Request failed: ${response.status}`);
//   }
//   if (response.status === 204) return null;
//   return response.json();
// }

const API_BASE_URL = "https://expensestracker-ss4i.onrender.com/api";

// Get saved JWT token
function getToken() {
    return localStorage.getItem("token");
}

// Common API request function
async function apiRequest(endpoint, method = "GET", data = null) {

    const headers = {
        "Content-Type": "application/json"
    };

    const token = getToken();

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const options = {
        method,
        headers
    };

    if (data) {
        options.body = JSON.stringify(data);
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, options);

    const result = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(result.message || "Something went wrong");
    }

    return result;
}

// Logout user
function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("email");
    window.location.href = "login.html";
}
