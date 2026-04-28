const API_BASE_URL = "http://localhost:8080/api/auth";

async function parseApiError(response, fallbackMessage) {
    let data = null;

    try {
        data = await response.json();
    } catch {
        throw new Error(fallbackMessage);
    }

    throw new Error(data?.message || fallbackMessage);
}

export async function login(email, password) {
    const response = await fetch(`${API_BASE_URL}/login`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({email, password}),
    });

    if (!response.ok) {
        await parseApiError(response, "Email sau parolă incorectă.");
    }

    return response.json();
}

export function saveAuthToken(token) {
    localStorage.setItem("token", token);
}

export function getAuthToken() {
    return localStorage.getItem("token");
}

export function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("firstName");
    localStorage.removeItem("lastName");
    localStorage.removeItem("role");
}

export function isAuthenticated() {
    return !!getAuthToken();
}