const API_BASE_URL = "http://localhost:8080/api/admin/dashboard";

function getAuthHeaders(includeJson = false, extraHeaders = {}) {
    const token = localStorage.getItem("token");

    const headers = {
        ...extraHeaders,
    };

    if (includeJson) {
        headers["Content-Type"] = "application/json";
    }

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    return headers;
}

async function parseApiError(response, fallbackMessage) {
    let data = null;

    try {
        data = await response.json();
    } catch {
        throw {
            generalMessage: fallbackMessage,
        };
    }

    throw {
        generalMessage: data?.message || fallbackMessage,
    };
}

export async function getAdminDashboard() {
    const response = await fetch(API_BASE_URL, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-au putut încărca datele dashboard-ului.");
    }

    return response.json();
}