const TOKEN_KEY = "clinic_token";
const ROLE_KEY = "clinic_role";

function getCookie(name) {
    return document.cookie
        .split("; ")
        .find((row) => row.startsWith(name + "="))
        ?.split("=")[1] || "";
}

function getToken() {
    return sessionStorage.getItem(TOKEN_KEY) || decodeURIComponent(getCookie(TOKEN_KEY) || "");
}

function saveSession(auth) {
    sessionStorage.setItem(TOKEN_KEY, auth.token);
    sessionStorage.setItem(ROLE_KEY, auth.role);
    document.cookie = TOKEN_KEY + "=" + encodeURIComponent(auth.token) + "; Path=/; SameSite=Lax";
}

function clearSession() {
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(ROLE_KEY);
    document.cookie = TOKEN_KEY + "=; Path=/; Max-Age=0; SameSite=Lax";
}

function dashboardPath(role) {
    if (role === "ADMIN") return "/admin/dashboard";
    if (role === "DOCTOR") return "/doctor/dashboard";
    return "/patient/dashboard";
}

function showToast(message, type) {
    const toast = document.getElementById("toast");
    if (!toast) {
        window.alert(message);
        return;
    }
    toast.textContent = message;
    toast.className = "toast show " + (type || "success");
    window.setTimeout(() => {
        toast.className = "toast";
    }, 3200);
}

function formatDateTime(value) {
    if (!value) return "—";
    return new Date(value).toLocaleString();
}

function statusBadge(status) {
    return '<span class="badge ' + status + '">' + status + "</span>";
}

async function api(path, options) {
    const headers = Object.assign({ "Content-Type": "application/json" }, (options && options.headers) || {});
    const token = getToken();
    if (token) {
        headers.Authorization = "Bearer " + token;
    }
    const response = await fetch(path, Object.assign({}, options, { headers }));
    if (response.status === 401 && path !== "/api/auth/login" && path !== "/api/auth/register") {
        clearSession();
        window.location.href = "/login";
        throw new Error("Authentication is required");
    }
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
        const message = data && (data.message || (data.fieldErrors && Object.values(data.fieldErrors)[0])) || "Request failed";
        throw new Error(message);
    }
    return data;
}

function logout() {
    clearSession();
    window.location.href = "/login";
}
