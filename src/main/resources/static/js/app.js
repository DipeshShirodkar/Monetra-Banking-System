
// ==========================================
// MONETRA - FRONTEND JAVASCRIPT
// PREMIUM UI + BANKING FUNCTIONALITY
// ==========================================

// If frontend is served by Spring Boot
const API_BASE = "";

// If using VS Code Live Server:
// const API_BASE = "http://localhost:8080";

let token = localStorage.getItem("monetra_token");
let username = localStorage.getItem("monetra_username");
let currentRole = null;


// ==========================================
// COMMON API FUNCTION
// ==========================================

async function apiRequest(url, method = "GET", body = null) {

    const headers = {};

    if (token) {
        headers["Authorization"] = "Bearer " + token;
    }

    if (body !== null) {
        headers["Content-Type"] = "application/json";
    }

    const response = await fetch(API_BASE + url, {
        method: method,
        headers: headers,
        body: body !== null ? JSON.stringify(body) : null
    });

    const responseText = await response.text();

    let result = responseText;

    try {
        result = responseText ? JSON.parse(responseText) : null;
    } catch (error) {
        result = responseText;
    }

    if (!response.ok) {

        let message = "Something went wrong.";

        if (typeof result === "string" && result.trim() !== "") {
            message = result;
        } else if (result && result.message) {
            message = result.message;
        } else if (response.status === 401) {
            message = "Session expired. Please login again.";
        } else if (response.status === 403) {
            message = "You are not authorized to perform this action.";
        }

        const apiError = new Error(message);
        apiError.status = response.status;

        throw apiError;
    }

    return result;
}


// ==========================================
// MESSAGE DISPLAY
// ==========================================

function showMessage(elementId, message, isError = false) {

    const element = document.getElementById(elementId);

    element.textContent = message;
    element.classList.toggle("error", isError);

    if (elementId === "appMessage") {

        setTimeout(() => {
            element.textContent = "";
            element.classList.remove("error");
        }, 5000);
    }
}


// ==========================================
// AUTHENTICATION TABS
// ==========================================

const loginTab = document.getElementById("loginTab");
const registerTab = document.getElementById("registerTab");

loginTab.addEventListener("click", () => {

    loginTab.classList.add("active");
    registerTab.classList.remove("active");

    document.getElementById("loginForm").classList.remove("hidden");
    document.getElementById("registerForm").classList.add("hidden");

    showMessage("authMessage", "");
});


registerTab.addEventListener("click", () => {

    registerTab.classList.add("active");
    loginTab.classList.remove("active");

    document.getElementById("registerForm").classList.remove("hidden");
    document.getElementById("loginForm").classList.add("hidden");

    showMessage("authMessage", "");
});


// ==========================================
// LOGIN
// ==========================================

document.getElementById("loginForm").addEventListener("submit", async (event) => {

    event.preventDefault();

    const empName = document.getElementById("loginUsername").value.trim();
    const password = document.getElementById("loginPassword").value;

    try {

        const result = await apiRequest("/api/auth/login", "POST", {
            empName: empName,
            password: password
        });

        let receivedToken = result;

        if (typeof result === "object" && result !== null) {
            receivedToken = result.token || result.jwt || result.accessToken;
        }

        if (typeof receivedToken !== "string" || receivedToken.length < 20) {
            throw new Error("Login response did not contain a valid JWT token.");
        }

        token = receivedToken;
        username = empName;

        localStorage.setItem("monetra_token", token);
        localStorage.setItem("monetra_username", username);

        await openApplication();

    } catch (error) {

        showMessage("authMessage", error.message, true);
    }
});


// ==========================================
// REGISTER
// ==========================================

document.getElementById("registerForm").addEventListener("submit", async (event) => {

    event.preventDefault();

    const empName = document.getElementById("registerName").value.trim();
    const empEmail = document.getElementById("registerEmail").value.trim();
    const password = document.getElementById("registerPassword").value;
    const amount = Number(document.getElementById("registerAmount").value);

    if (amount < 0) {
        showMessage("authMessage", "Opening balance cannot be negative.", true);
        return;
    }

    try {

        const result = await apiRequest("/api/auth/register", "POST", {
            empName: empName,
            empEmail: empEmail,
            password: password,
            amount: amount
        });

        showMessage(
            "authMessage",
            "Registration successful! Account ID: " +
            (result && result.id !== undefined ? result.id : "created") +
            ". Please login."
        );

        document.getElementById("registerForm").reset();

        loginTab.click();

        document.getElementById("loginUsername").value = empName;

    } catch (error) {

        showMessage("authMessage", error.message, true);
    }
});


// ==========================================
// OPEN APPLICATION AND DETECT ROLE
// ==========================================

async function openApplication() {

    try {

        let dashboardResponse;

        try {

            dashboardResponse = await apiRequest("/api/admin/dashboard");

            currentRole = "ADMIN";

        } catch (error) {

            if (error.status === 403) {

                currentRole = "USER";

            } else {

                throw error;
            }
        }

        document.getElementById("authSection").classList.add("hidden");
        document.getElementById("appSection").classList.remove("hidden");

        document.getElementById("sidebarUsername").textContent = username;
        document.getElementById("overviewUsername").textContent = username;

        document.getElementById("sidebarRole").textContent = currentRole + " ACCOUNT";
        document.getElementById("overviewRole").textContent = currentRole;

        const firstLetter = username.charAt(0).toUpperCase();

        document.getElementById("userAvatar").textContent = firstLetter;
        document.getElementById("topAvatar").textContent = firstLetter;

        if (currentRole === "ADMIN") {

            document.getElementById("userNavigation").classList.add("hidden");
            document.getElementById("adminNavigation").classList.remove("hidden");

            await loadEmployees();

            showPage("overview");

        } else {

            document.getElementById("adminNavigation").classList.add("hidden");
            document.getElementById("userNavigation").classList.remove("hidden");

            await loadBalance();

            showPage("overview");
        }

    } catch (error) {

        showMessage("authMessage", error.message, true);

        if (error.status === 401) {
            logout();
        }
    }
}


// ==========================================
// PAGE NAVIGATION
// ==========================================

function showPage(pageName) {

    document.querySelectorAll(".page").forEach(page => {
        page.classList.add("hidden");
    });

    let pageId;

    if (currentRole === "ADMIN") {

        pageId = pageName === "employees"
            ? "employeesPage"
            : "adminOverview";

    } else {

        const pageMap = {
            overview: "userOverview",
            deposit: "depositPage",
            withdraw: "withdrawPage",
            transfer: "transferPage",
            transactions: "transactionsPage"
        };

        pageId = pageMap[pageName];
    }

    if (!pageId) {
        return;
    }

    const activePage = document.getElementById(pageId);

    activePage.classList.remove("hidden");

    // Smooth page transition
    activePage.style.animation = "none";
    void activePage.offsetWidth;
    activePage.style.animation = "pageAppear 0.45s ease both";

    document.querySelectorAll(".nav-link").forEach(button => {

        button.classList.toggle(
            "active",
            button.dataset.page === pageName
        );
    });

    const titles = {
        overview: currentRole === "ADMIN" ? "Admin Dashboard" : "Overview",
        deposit: "Deposit Money",
        withdraw: "Withdraw Money",
        transfer: "Transfer Money",
        transactions: "Transaction History",
        employees: "Manage Employees"
    };

    document.getElementById("pageTitle").textContent = titles[pageName] || "Overview";

    document.getElementById("pageGreeting").textContent =
        "Welcome back, " + username;

    if (pageName === "overview" && currentRole === "USER") {
        loadBalance();
    }

    if (pageName === "transactions") {
        loadHistory();
    }

    if (pageName === "employees") {
        loadEmployees();
    }

    if (pageName === "overview" && currentRole === "ADMIN") {
        loadEmployees();
    }
}


// ==========================================
// SIDEBAR NAVIGATION
// ==========================================

document.querySelectorAll(".nav-link").forEach(button => {

    button.addEventListener("click", () => {
        showPage(button.dataset.page);
    });
});


// ==========================================
// QUICK ACTION CARDS
// ==========================================

document.querySelectorAll(".action-card").forEach(button => {

    button.addEventListener("click", () => {
        showPage(button.dataset.page);
    });
});


// ADMIN DASHBOARD BUTTON

document.getElementById("goEmployeesBtn").addEventListener("click", () => {
    showPage("employees");
});


// ==========================================
// USER - CHECK BALANCE
// ==========================================

async function loadBalance() {

    try {

        const balance = await apiRequest("/api/user/balance");

        document.getElementById("balanceValue").textContent =
            "₹ " + Number(balance).toLocaleString("en-IN");

    } catch (error) {

        showMessage("appMessage", error.message, true);
    }
}


// ==========================================
// USER - DEPOSIT
// ==========================================

document.getElementById("depositForm").addEventListener("submit", async (event) => {

    event.preventDefault();

    const amount = Number(document.getElementById("depositAmount").value);

    if (amount <= 0) {
        showMessage("appMessage", "Enter an amount greater than zero.", true);
        return;
    }

    try {

        const result = await apiRequest(
            "/api/user/deposit/" + amount,
            "POST"
        );

        document.getElementById("depositForm").reset();

        showMessage(
            "appMessage",
            "Money deposited successfully. Updated balance: ₹ " +
            Number(result).toLocaleString("en-IN")
        );

        await loadBalance();

    } catch (error) {

        showMessage("appMessage", error.message, true);
    }
});


// ==========================================
// USER - WITHDRAW
// ==========================================

document.getElementById("withdrawForm").addEventListener("submit", async (event) => {

    event.preventDefault();

    const amount = Number(document.getElementById("withdrawAmount").value);

    if (amount <= 0) {
        showMessage("appMessage", "Enter an amount greater than zero.", true);
        return;
    }

    try {

        const result = await apiRequest(
            "/api/user/withdraw/" + amount,
            "POST"
        );

        document.getElementById("withdrawForm").reset();

        showMessage(
            "appMessage",
            "Withdrawal successful. Updated balance: ₹ " +
            Number(result).toLocaleString("en-IN")
        );

        await loadBalance();

    } catch (error) {

        showMessage("appMessage", error.message, true);
    }
});


// ==========================================
// USER - TRANSFER MONEY
// ==========================================

document.getElementById("transferForm").addEventListener("submit", async (event) => {

    event.preventDefault();

    const fromId = Number(document.getElementById("fromAccountId").value);
    const toId = Number(document.getElementById("toAccountId").value);
    const amount = Number(document.getElementById("transferAmount").value);

    if (fromId <= 0 || toId <= 0 || amount <= 0) {
        showMessage("appMessage", "Enter valid account IDs and amount.", true);
        return;
    }

    if (fromId === toId) {
        showMessage("appMessage", "Sender and receiver cannot be the same account.", true);
        return;
    }

    try {

        const result = await apiRequest(
            `/api/user/transfer/${fromId}/${toId}/${amount}`,
            "POST"
        );

        document.getElementById("transferForm").reset();

        showMessage(
            "appMessage",
            "Transfer successful! ₹ " +
            Number(result.amount).toLocaleString("en-IN") +
            " sent to account " + result.toAccountId
        );

        await loadBalance();

    } catch (error) {

        showMessage("appMessage", error.message, true);
    }
});


// ==========================================
// USER - TRANSACTION HISTORY
// ==========================================

async function loadHistory() {

    const tableBody = document.getElementById("historyTableBody");

    tableBody.innerHTML =
        '<tr><td colspan="5" class="empty-cell">Loading transactions...</td></tr>';

    try {

        const history = await apiRequest("/api/user/history");

        tableBody.innerHTML = "";

        if (!Array.isArray(history) || history.length === 0) {

            tableBody.innerHTML =
                '<tr><td colspan="5" class="empty-cell">No transfer transactions found.</td></tr>';

            return;
        }

        history.forEach(transaction => {

            const row = document.createElement("tr");

            addCell(row, transaction.fromAccountId);
            addCell(row, transaction.toAccountId);

            addCell(
                row,
                "₹ " + Number(transaction.amount).toLocaleString("en-IN")
            );

            addCell(row, transaction.localDate || "-");
            addCell(row, transaction.localTime || "-");

            tableBody.appendChild(row);
        });

    } catch (error) {

        tableBody.innerHTML =
            '<tr><td colspan="5" class="empty-cell">Unable to load transactions.</td></tr>';

        showMessage("appMessage", error.message, true);
    }
}


function addCell(row, value) {

    const cell = document.createElement("td");
    cell.textContent = value ?? "-";

    row.appendChild(cell);
}


document.getElementById("refreshHistoryBtn").addEventListener("click", loadHistory);


// ==========================================
// ADMIN - LOAD ALL EMPLOYEES
// ==========================================

async function loadEmployees() {

    const tableBody = document.getElementById("employeesTableBody");

    tableBody.innerHTML =
        '<tr><td colspan="6" class="empty-cell">Loading employees...</td></tr>';

    try {

        const employees = await apiRequest("/api/admin/employees");

        tableBody.innerHTML = "";

        if (!Array.isArray(employees)) {
            throw new Error("Unexpected employee list response.");
        }

        document.getElementById("employeeCount").textContent = employees.length;

        if (employees.length === 0) {

            tableBody.innerHTML =
                '<tr><td colspan="6" class="empty-cell">No employees found.</td></tr>';

            return;
        }

        employees.forEach(employee => {

            const row = document.createElement("tr");

            addCell(row, employee.id);
            addCell(row, employee.empName);
            addCell(row, employee.empEmail);

            const roleCell = document.createElement("td");
            const badge = document.createElement("span");

            badge.className = "role-badge";
            badge.textContent = employee.role;

            roleCell.appendChild(badge);
            row.appendChild(roleCell);

            addCell(
                row,
                "₹ " + Number(employee.amount).toLocaleString("en-IN")
            );

            const actionCell = document.createElement("td");

            const editButton = document.createElement("button");
            editButton.className = "table-action edit-btn";
            editButton.textContent = "Edit";
            editButton.addEventListener("click", () => editEmployee(employee));

            const roleButton = document.createElement("button");
            roleButton.className = "table-action role-btn";
            roleButton.textContent = "Change Role";
            roleButton.addEventListener("click", () => changeEmployeeRole(employee));

            const deleteButton = document.createElement("button");
            deleteButton.className = "table-action delete-btn";
            deleteButton.textContent = "Delete";
            deleteButton.addEventListener("click", () => deleteEmployee(employee));

            actionCell.appendChild(editButton);
            actionCell.appendChild(roleButton);
            actionCell.appendChild(deleteButton);

            row.appendChild(actionCell);

            tableBody.appendChild(row);
        });

    } catch (error) {

        tableBody.innerHTML =
            '<tr><td colspan="6" class="empty-cell">Unable to load employees.</td></tr>';

        showMessage("appMessage", error.message, true);
    }
}


// ==========================================
// ADMIN - SHOW ADD EMPLOYEE FORM
// ==========================================

document.getElementById("showAddEmployeeBtn").addEventListener("click", () => {

    document.getElementById("addEmployeePanel").classList.remove("hidden");
});


document.getElementById("cancelAddEmployeeBtn").addEventListener("click", () => {

    document.getElementById("addEmployeePanel").classList.add("hidden");
    document.getElementById("addEmployeeForm").reset();
});


// ==========================================
// ADMIN - ADD EMPLOYEE
// ==========================================

document.getElementById("addEmployeeForm").addEventListener("submit", async (event) => {

    event.preventDefault();

    const employee = {
        empName: document.getElementById("newEmpName").value.trim(),
        empEmail: document.getElementById("newEmpEmail").value.trim(),
        password: document.getElementById("newEmpPassword").value,
        amount: Number(document.getElementById("newEmpAmount").value)
    };

    if (employee.amount < 0) {
        showMessage("appMessage", "Opening balance cannot be negative.", true);
        return;
    }

    try {

        await apiRequest(
            "/api/admin/employees",
            "POST",
            employee
        );

        document.getElementById("addEmployeeForm").reset();
        document.getElementById("addEmployeePanel").classList.add("hidden");

        showMessage("appMessage", "Employee created successfully.");

        await loadEmployees();

    } catch (error) {

        showMessage("appMessage", error.message, true);
    }
});


// ==========================================
// ADMIN - UPDATE EMPLOYEE
// ==========================================

async function editEmployee(employee) {

    const newName = prompt("Enter employee name:", employee.empName);

    if (newName === null) {
        return;
    }

    const newEmail = prompt("Enter employee email:", employee.empEmail);

    if (newEmail === null) {
        return;
    }

    if (!newName.trim() || !newEmail.trim()) {
        showMessage("appMessage", "Name and email cannot be empty.", true);
        return;
    }

    try {

        await apiRequest(
            "/api/admin/employees/" + employee.id,
            "PUT",
            {
                empName: newName.trim(),
                empEmail: newEmail.trim()
            }
        );

        showMessage("appMessage", "Employee updated successfully.");

        await loadEmployees();

    } catch (error) {

        showMessage("appMessage", error.message, true);
    }
}


// ==========================================
// ADMIN - CHANGE EMPLOYEE ROLE
// ==========================================

async function changeEmployeeRole(employee) {

    const newRole = prompt(
        "Enter new role (USER or ADMIN):",
        employee.role
    );

    if (newRole === null) {
        return;
    }

    const role = newRole.trim().toUpperCase();

    if (role !== "USER" && role !== "ADMIN") {
        showMessage("appMessage", "Role must be USER or ADMIN.", true);
        return;
    }

    try {

        await apiRequest(
            "/api/admin/employees/" + employee.id + "/role",
            "PUT",
            {
                role: role
            }
        );

        showMessage("appMessage", "Employee role updated successfully.");

        await loadEmployees();

    } catch (error) {

        showMessage("appMessage", error.message, true);
    }
}


// ==========================================
// ADMIN - DELETE EMPLOYEE
// ==========================================

async function deleteEmployee(employee) {

    const confirmDelete = confirm(
        "Are you sure you want to delete " + employee.empName + "?"
    );

    if (!confirmDelete) {
        return;
    }

    try {

        await apiRequest(
            "/api/admin/employees/" + employee.id,
            "DELETE"
        );

        showMessage("appMessage", "Employee deleted successfully.");

        await loadEmployees();

    } catch (error) {

        showMessage("appMessage", error.message, true);
    }
}


// ==========================================
// LOGOUT
// ==========================================

function logout() {

    localStorage.removeItem("monetra_token");
    localStorage.removeItem("monetra_username");

    token = null;
    username = null;
    currentRole = null;

    document.getElementById("appSection").classList.add("hidden");
    document.getElementById("authSection").classList.remove("hidden");

    document.getElementById("loginForm").reset();
    document.getElementById("registerForm").reset();

    showMessage("authMessage", "You have been logged out.");
}


document.getElementById("logoutBtn").addEventListener("click", logout);


// ==========================================
// AUTO LOGIN AFTER PAGE REFRESH
// ==========================================

window.addEventListener("DOMContentLoaded", async () => {

    if (token && username) {
        await openApplication();
    }

});


// ==========================================
// PREMIUM UI - 3D HOVER EFFECTS
// ==========================================

function initialize3DEffects() {

    const cards = document.querySelectorAll(
        ".stat-card, .action-card, .form-card"
    );

    cards.forEach(card => {

        card.addEventListener("mousemove", (event) => {

            if (window.innerWidth <= 760) {
                return;
            }

            const rect = card.getBoundingClientRect();

            const x = event.clientX - rect.left;
            const y = event.clientY - rect.top;

            const centerX = rect.width / 2;
            const centerY = rect.height / 2;

            const rotateX = ((y - centerY) / centerY) * -5;
            const rotateY = ((x - centerX) / centerX) * 5;

            card.style.transform =
                `perspective(1000px) rotateX(${rotateX}deg) rotateY(${rotateY}deg) translateY(-4px)`;
        });

        card.addEventListener("mouseleave", () => {

            card.style.transform =
                "perspective(1000px) rotateX(0deg) rotateY(0deg)";
        });
    });
}


// ==========================================
// INITIALIZE PREMIUM EFFECTS
// ==========================================

document.addEventListener("DOMContentLoaded", () => {

    initialize3DEffects();

});
