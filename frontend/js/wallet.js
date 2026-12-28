
// Load wallet information when the page opens
document.addEventListener("DOMContentLoaded", () => {
    loadWallet();
    loadWalletHistory();
    loadWalletRules();

    document.getElementById("redeemButton").addEventListener("click", redeemCashback);
});

// Format amounts in Indian Rupees
function formatCurrency(amount) {
    return Number(amount || 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR"
    });
}

// Load wallet balance and statistics
async function loadWallet() {
    try {
        const wallet = await apiRequest("/wallet");

        document.getElementById("walletBalance").textContent =
            formatCurrency(wallet.balance);

        document.getElementById("totalEarned").textContent =
            formatCurrency(wallet.totalEarned);

        document.getElementById("totalRedeemed").textContent =
            formatCurrency(wallet.totalRedeemed);

    } catch (error) {
        console.error("Unable to load wallet:", error);

        document.getElementById("walletBalance").textContent = "Unavailable";
        showWalletMessage("Unable to load wallet details. Please login again.");
    }
}

// Load cashback transaction history
async function loadWalletHistory() {
    const historyElement = document.getElementById("walletHistory");

    try {
        const history = await apiRequest("/wallet/history");

        historyElement.innerHTML = "";

        if (!history || history.length === 0) {
            historyElement.innerHTML =
                '<tr><td colspan="4">No cashback activity yet.</td></tr>';
            return;
        }

        history.forEach(item => {
            const row = document.createElement("tr");

            const type = String(item.entryType || "").toUpperCase();
            const isEarned = type === "EARN";

            const date = item.createdAt
                ? new Date(item.createdAt).toLocaleString("en-IN")
                : "-";

            const typeCell = document.createElement("td");
            typeCell.textContent = isEarned ? "Earned" : "Redeemed";
            typeCell.className = isEarned ? "wallet-earned" : "wallet-redeemed";

            const amountCell = document.createElement("td");
            amountCell.textContent =
                (isEarned ? "+" : "-") + formatCurrency(item.amount);

            const descriptionCell = document.createElement("td");
            descriptionCell.textContent = item.description || "-";

            const dateCell = document.createElement("td");
            dateCell.textContent = date;

            row.append(typeCell, amountCell, descriptionCell, dateCell);
            historyElement.appendChild(row);
        });

    } catch (error) {
        console.error("Unable to load wallet history:", error);

        historyElement.innerHTML =
            '<tr><td colspan="4">Unable to load cashback history.</td></tr>';
    }
}

// Load cashback rules
async function loadWalletRules() {
    const rulesElement = document.getElementById("walletRules");

    try {
        const rules = await apiRequest("/wallet/rules");

        rulesElement.innerHTML = "";

        if (!rules || rules.length === 0) {
            rulesElement.textContent = "No cashback rules available.";
            return;
        }

        rules.forEach(rule => {
            const card = document.createElement("div");
            card.className = "wallet-rule-card";

            const heading = document.createElement("h3");
            heading.textContent = rule.category;

            const percentage = document.createElement("p");
            percentage.textContent =
                rule.cashbackPercentage + "% Cashback";

            card.append(heading, percentage);
            rulesElement.appendChild(card);
        });

    } catch (error) {
        console.error("Unable to load cashback rules:", error);
        rulesElement.textContent = "Unable to load cashback rules.";
    }
}

// Redeem cashback
async function redeemCashback() {
    const amountInput = document.getElementById("redeemAmount");
    const amount = Number(amountInput.value);

    if (!amount || amount < 100) {
        showWalletMessage("Minimum redemption amount is Rs. 100.");
        return;
    }

    const button = document.getElementById("redeemButton");
    button.disabled = true;
    button.textContent = "Processing...";

    try {
        await apiRequest("/wallet/redeem", "POST", { amount });

        showWalletMessage("Cashback redeemed successfully!");

        amountInput.value = "";

        await loadWallet();
        await loadWalletHistory();

    } catch (error) {
        console.error("Redemption failed:", error);
        showWalletMessage(error.message || "Unable to redeem cashback.");
    } finally {
        button.disabled = false;
        button.textContent = "Redeem Now";
    }
}

// Display messages
function showWalletMessage(message) {
    document.getElementById("walletMessage").textContent = message;
}

