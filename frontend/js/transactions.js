
document.addEventListener("DOMContentLoaded", () => {
    if (document.getElementById("transactionList")) {
        loadTransactions();
    }
});

// Load all transactions
async function loadTransactions() {

    if (!getToken()) {
        window.location.href = "login.html";
        return;
    }

    try {
        const transactions = await apiRequest("/transactions");
        const table = document.getElementById("transactionList");

        if (!table) return;

        if (transactions.length === 0) {
            table.innerHTML = `
                <tr>
                    <td colspan="6">No transactions found.</td>
                </tr>
            `;
            return;
        }

        table.innerHTML = transactions.map(transaction => `
            <tr>
                <td>${transaction.title}</td>
                <td>₹${Number(transaction.amount).toLocaleString("en-IN")}</td>
                <td>${transaction.type}</td>
                <td>${transaction.category}</td>
                <td>${transaction.transactionDate}</td>
                <td>
                   <button onclick="editTransaction(${transaction.id})">
    Edit
</button>

<button onclick="deleteTransaction(${transaction.id})">
    Delete
</button>
                </td>
            </tr>
        `).join("");

    } catch (error) {
        alert("Unable to load transactions: " + error.message);
    }
}

// Add a new transaction
async function addTransaction(event) {
    event.preventDefault();

    if (!getToken()) {
        window.location.href = "login.html";
        return;
    }

    const transaction = {
        title: document.getElementById("title").value.trim(),
        amount: Number(document.getElementById("amount").value),
        type: document.getElementById("type").value,
        category: document.getElementById("category").value,
        transactionDate: document.getElementById("transactionDate").value,
        description: document.getElementById("description").value.trim()
    };

    try {
        await apiRequest("/transactions", "POST", transaction);

        alert("Transaction added successfully!");

        window.location.href = "transactions.html";

    } catch (error) {
        alert("Unable to add transaction: " + error.message);
    }
}

// Delete a transaction
async function deleteTransaction(id) {

    if (!confirm("Are you sure you want to delete this transaction?")) {
        return;
    }

    try {
        await apiRequest(`/transactions/${id}`, "DELETE");

        alert("Transaction deleted successfully!");

        loadTransactions();

    } catch (error) {
        alert(error.message);
    }
}

async function editTransaction(id) {

    const title = prompt("Enter new transaction title:");
if (!title.trim()) return;

    const amount = prompt("Enter new amount:");
    if (!amount || Number(amount) <= 0) return;

    const type = prompt("Enter type (INCOME or EXPENSE):");
    if (!["INCOME", "EXPENSE"].includes(type?.toUpperCase())) {
        alert("Invalid transaction type.");
        return;
    }

    const category = prompt("Enter category:");
    if (!category) return;

    const transactionDate = prompt("Enter date (YYYY-MM-DD):");
    if (!transactionDate) return;

    const description = prompt("Enter description:");

    try {
        await apiRequest(`/transactions/${id}`, "PUT", {
            title,
            amount: Number(amount),
            type: type.toUpperCase(),
            category,
            transactionDate,
            description
        });

        alert("Transaction updated successfully!");
        loadTransactions();

    } catch (error) {
        alert(error.message);
    }
}