const API_BASE_URL = "http://localhost:8080/api/admin/brokers";

function getAuthHeaders(includeJson = false) {
    const token = localStorage.getItem("token");

    const headers = {};

    if (includeJson) {
        headers["Content-Type"] = "application/json";
    }

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    return headers;
}

async function handleResponse(response, message) {
    if (!response.ok) {
        throw new Error(message);
    }

    return response.json();
}

export async function getAdminBrokers(params = {}) {
    const searchParams = new URLSearchParams();

    if (params.page !== undefined) searchParams.append("page", params.page);
    if (params.size !== undefined) searchParams.append("size", params.size);

    const url = searchParams.toString()
        ? `${API_BASE_URL}?${searchParams.toString()}`
        : API_BASE_URL;

    const response = await fetch(url, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    return handleResponse(response, "Nu s-au putut încărca brokerii.");
}

export async function createAdminBroker(data) {
    const response = await fetch(API_BASE_URL, {
        method: "POST",
        headers: getAuthHeaders(true),
        body: JSON.stringify(data),
    });

    return handleResponse(response, "Nu s-a putut crea brokerul.");
}

export async function activateAdminBroker(id) {
    const response = await fetch(`${API_BASE_URL}/${id}/activate`, {
        method: "POST",
        headers: getAuthHeaders(),
    });

    return handleResponse(response, "Nu s-a putut activa brokerul.");
}

export async function deactivateAdminBroker(id) {
    const response = await fetch(`${API_BASE_URL}/${id}/deactivate`, {
        method: "POST",
        headers: getAuthHeaders(),
    });

    return handleResponse(response, "Nu s-a putut dezactiva brokerul.");
}