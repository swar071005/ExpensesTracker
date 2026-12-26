
document.addEventListener("DOMContentLoaded", () => {
    loadFinancialOverview();
});

function formatCurrency(amount) {
    return Number(amount || 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2
    });
}

function getMonthKey(date) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}`;
}

function getLastSixMonths() {
    const months = [];
    const now = new Date();

    for (let i = 5; i >= 0; i--) {
        const date = new Date(now.getFullYear(), now.getMonth() - i, 1);

        months.push({
            key: getMonthKey(date),
            label: date.toLocaleString("en-IN", { month: "short" }),
            income: 0,
            expenses: 0
        });
    }

    return months;
}

async function loadFinancialOverview() {
    if (!getToken()) {
        window.location.href = "login.html";
        return;
    }

    try {
        const [summary, transactions] = await Promise.all([
            apiRequest("/transactions/summary"),
            apiRequest("/transactions")
        ]);

        displaySummary(summary);
        displayMonthlyChart(transactions);
        displayCategoryChart(transactions);
        displayFinancialProgress(summary);

    } catch (error) {
        console.error("Financial overview error:", error);

        const errorElement = document.getElementById("overviewError");
        errorElement.textContent =
            "Unable to load financial data: " + error.message;
        errorElement.hidden = false;
    }
}

// Display total income, expenses and balance
function displaySummary(summary) {
    document.getElementById("overviewIncome").textContent =
        formatCurrency(summary.totalIncome);

    document.getElementById("overviewExpenses").textContent =
        formatCurrency(summary.totalExpenses);

    document.getElementById("overviewBalance").textContent =
        formatCurrency(summary.balance);
}

// Monthly income and expense comparison
function displayMonthlyChart(transactions) {
    const months = getLastSixMonths();

    const monthMap = new Map(
        months.map(month => [month.key, month])
    );

    transactions.forEach(transaction => {
        const parts = transaction.transactionDate.split("-");

        if (parts.length !== 3) return;

        const date = new Date(
            Number(parts[0]),
            Number(parts[1]) - 1,
            Number(parts[2])
        );

        const month = monthMap.get(getMonthKey(date));

        if (!month) return;

        const amount = Number(transaction.amount) || 0;

        if (transaction.type === "INCOME") {
            month.income += amount;
        } else if (transaction.type === "EXPENSE") {
            month.expenses += amount;
        }
    });

    const canvas = document.getElementById("incomeExpenseChart");

    new Chart(canvas, {
        type: "bar",
        data: {
            labels: months.map(month => month.label),
            datasets: [
                {
                    label: "Income",
                    data: months.map(month => month.income),
                    backgroundColor: "#35C98A",
                    borderRadius: 6
                },
                {
                    label: "Expenses",
                    data: months.map(month => month.expenses),
                    backgroundColor: "#F16D75",
                    borderRadius: 6
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    labels: {
                        color: "#CBD5E1",
                        usePointStyle: true
                    }
                },
                tooltip: {
                    callbacks: {
                        label: context =>
                            `${context.dataset.label}: ${formatCurrency(context.raw)}`
                    }
                }
            },
            scales: {
                x: {
                    ticks: { color: "#94A3B8" },
                    grid: { display: false }
                },
                y: {
                    beginAtZero: true,
                    ticks: {
                        color: "#94A3B8",
                        callback: value => "₹" + Number(value).toLocaleString("en-IN")
                    },
                    grid: { color: "#263449" }
                }
            }
        }
    });
}

// Expense breakdown by category
function displayCategoryChart(transactions) {
    const categoryTotals = {};

    transactions.forEach(transaction => {
        if (transaction.type !== "EXPENSE") return;

        const category = transaction.category || "Other";
        const amount = Number(transaction.amount) || 0;

        categoryTotals[category] =
            (categoryTotals[category] || 0) + amount;
    });

    const labels = Object.keys(categoryTotals);
    const values = Object.values(categoryTotals);

    if (labels.length === 0) {
        document.getElementById("categoryChart").hidden = true;
        document.getElementById("categoryEmpty").hidden = false;
        return;
    }

    new Chart(document.getElementById("categoryChart"), {
        type: "doughnut",
        data: {
            labels,
            datasets: [{
                data: values,
                backgroundColor: [
                    "#E9B95B",
                    "#35C98A",
                    "#F16D75",
                    "#6598E8",
                    "#A78BFA",
                    "#38BDF8",
                    "#F59E0B"
                ],
                borderColor: "#151F30",
                borderWidth: 3,
                hoverOffset: 8
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: "bottom",
                    labels: {
                        color: "#CBD5E1",
                        padding: 18,
                        usePointStyle: true
                    }
                },
                tooltip: {
                    callbacks: {
                        label: context =>
                            `${context.label}: ${formatCurrency(context.raw)}`
                    }
                }
            }
        }
    });
}

// Savings percentage and progress bar
function displayFinancialProgress(summary) {
    const income = Number(summary.totalIncome) || 0;
    const balance = Number(summary.balance) || 0;

    let percentage = 0;

    if (income > 0) {
        percentage = (balance / income) * 100;
    }

    const progressWidth = Math.max(0, Math.min(100, percentage));

    document.getElementById("savingsPercentage").textContent =
        `${percentage.toFixed(1)}%`;

    document.getElementById("savingsProgress").style.width =
        `${progressWidth}%`;

    let message;

    if (income <= 0) {
        message = "Add income transactions to start tracking your savings progress.";
    } else if (balance < 0) {
        message = "Your expenses are higher than your income. Review your spending.";
    } else {
        message = `You have retained ${percentage.toFixed(1)}% of your total income.`;
    }

    document.getElementById("progressMessage").textContent = message;
}
