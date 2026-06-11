const token = localStorage.getItem("token");
const username = localStorage.getItem("username");
const uploadForm = document.getElementById("uploadForm");
const fileInput = document.getElementById("fileInput");
const fileList = document.getElementById("fileList");
const messageBox = document.getElementById("message");
const welcomeText = document.getElementById("welcomeText");
const logoutBtn = document.getElementById("logoutBtn");
const refreshBtn = document.getElementById("refreshBtn");

if (!token) {
    window.location.href = "login.html";
}

if (username) {
    welcomeText.textContent = "Welcome, " + username;
}

function showMessage(text, type) {
    messageBox.textContent = text;
    messageBox.className = "message " + type;
}

function authHeaders() {
    return {
        Authorization: "Bearer " + token
    };
}

async function loadFiles() {
    fileList.innerHTML = "<p class=\"empty-state\">Loading files...</p>";

    try {
        const response = await fetch("/api/files", {
            headers: authHeaders()
        });

        const files = await response.json();

        if (!response.ok) {
            showMessage(files.message || "Could not load files", "error");
            return;
        }

        renderFiles(files);
    } catch (error) {
        fileList.innerHTML = "<p class=\"empty-state\">Could not connect to server</p>";
    }
}

function renderFiles(files) {
    fileList.innerHTML = "";

    if (files.length === 0) {
        fileList.innerHTML = "<p class=\"empty-state\">No files uploaded yet</p>";
        return;
    }

    files.forEach(function (file) {
        const item = document.createElement("div");
        item.className = "file-item";

        const name = document.createElement("p");
        name.className = "file-name";
        name.textContent = file.filename;

        const actions = document.createElement("div");
        actions.className = "file-actions";

        const downloadButton = document.createElement("button");
        downloadButton.className = "secondary-btn";
        downloadButton.textContent = "Download";
        downloadButton.addEventListener("click", function () {
            downloadFile(file.id);
        });

        const deleteButton = document.createElement("button");
        deleteButton.className = "danger-btn";
        deleteButton.textContent = "Delete";
        deleteButton.addEventListener("click", function () {
            deleteFile(file.id);
        });

        actions.appendChild(downloadButton);
        actions.appendChild(deleteButton);
        item.appendChild(name);
        item.appendChild(actions);
        fileList.appendChild(item);
    });
}

uploadForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    if (!fileInput.files.length) {
        showMessage("Please choose a file", "error");
        return;
    }

    const formData = new FormData();
    formData.append("file", fileInput.files[0]);

    try {
        const response = await fetch("/api/files/upload", {
            method: "POST",
            headers: authHeaders(),
            body: formData
        });

        const result = await response.json();

        if (!response.ok) {
            showMessage(result.message || "Upload failed", "error");
            return;
        }

        showMessage("File uploaded successfully", "success");
        uploadForm.reset();
        loadFiles();
    } catch (error) {
        showMessage("Upload failed. Please try again", "error");
    }
});

async function downloadFile(fileId) {
    try {
        const response = await fetch("/api/files/download/" + fileId, {
            headers: authHeaders()
        });

        if (!response.ok) {
            showMessage("Download failed", "error");
            return;
        }

        const blob = await response.blob();
        const fileName = getFileNameFromHeader(response.headers.get("Content-Disposition"));
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.download = fileName;
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.URL.revokeObjectURL(url);
    } catch (error) {
        showMessage("Download failed", "error");
    }
}

function getFileNameFromHeader(headerValue) {
    if (!headerValue) {
        return "downloaded-file";
    }

    const match = headerValue.match(/filename="(.+)"/);
    return match ? match[1] : "downloaded-file";
}

async function deleteFile(fileId) {
    const confirmed = confirm("Delete this file?");
    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch("/api/files/" + fileId, {
            method: "DELETE",
            headers: authHeaders()
        });

        const result = await response.json();

        if (!response.ok) {
            showMessage(result.message || "Delete failed", "error");
            return;
        }

        showMessage(result.message, "success");
        loadFiles();
    } catch (error) {
        showMessage("Delete failed", "error");
    }
}

logoutBtn.addEventListener("click", function () {
    localStorage.removeItem("token");
    localStorage.removeItem("username");
    window.location.href = "login.html";
});

refreshBtn.addEventListener("click", function () {
    loadFiles();
});

loadFiles();
