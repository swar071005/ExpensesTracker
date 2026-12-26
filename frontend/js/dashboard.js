
document.addEventListener("DOMContentLoaded", loadDashboard);

async function loadDashboard() {

    const token = getToken();

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    try {
        const summary = await apiRequest("/transactions/summary");

        document.getElementById("totalIncome").textContent =
            "₹" + Number(summary.totalIncome).toLocaleString("en-IN");

        document.getElementById("totalExpenses").textContent =
            "₹" + Number(summary.totalExpenses).toLocaleString("en-IN");

        document.getElementById("balance").textContent =
            "₹" + Number(summary.balance).toLocaleString("en-IN");

    } catch (error) {
        alert("Unable to load dashboard: " + error.message);
    }
}
