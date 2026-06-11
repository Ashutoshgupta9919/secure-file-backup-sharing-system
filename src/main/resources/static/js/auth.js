const loginForm = document.getElementById("loginForm");
const signupForm = document.getElementById("signupForm");
const messageBox = document.getElementById("message");

function showMessage(text, type) {
    messageBox.textContent = text;
    messageBox.className = "message " + type;
}

function getInputValues() {
    return {
        username: document.getElementById("username").value.trim(),
        password: document.getElementById("password").value
    };
}

function validateForm(username, password) {
    if (!username || !password) {
        showMessage("Please enter username and password", "error");
        return false;
    }

    return true;
}

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const data = getInputValues();
        if (!validateForm(data.username, data.password)) {
            return;
        }

        try {
            const response = await fetch("/api/auth/login", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (!response.ok) {
                showMessage(result.message || "Login failed", "error");
                return;
            }

            localStorage.setItem("token", result.token);
            localStorage.setItem("username", result.username);
            window.location.href = "dashboard.html";
        } catch (error) {
            showMessage("Server error. Please try again", "error");
        }
    });
}

if (signupForm) {
    signupForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const data = getInputValues();
        if (!validateForm(data.username, data.password)) {
            return;
        }

        try {
            const response = await fetch("/api/auth/signup", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (!response.ok) {
                showMessage(result.message || "Signup failed", "error");
                return;
            }

            showMessage("Account created. You can login now", "success");
            signupForm.reset();
        } catch (error) {
            showMessage("Server error. Please try again", "error");
        }
    });
}
