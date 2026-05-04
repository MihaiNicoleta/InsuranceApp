const API_BASE_URL = "http://localhost:8080/api/admin";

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

export async function getCurrencies() {
    const response = await fetch(`${API_BASE_URL}/currencies?page=0&size=100`, {
        headers: getAuthHeaders(),
    });

    return handleResponse(response, "Nu s-au putut încărca monedele.");
}

export async function createCurrency(data) {
    const response = await fetch(`${API_BASE_URL}/currencies`, {
        method: "POST",
        headers: getAuthHeaders(true),
        body: JSON.stringify(data),
    });

    return handleResponse(response, "Nu s-a putut crea moneda.");
}

export async function updateCurrency(id, data) {
    const response = await fetch(`${API_BASE_URL}/currencies/${id}`, {
        method: "PUT",
        headers: getAuthHeaders(true),
        body: JSON.stringify(data),
    });

    return handleResponse(response, "Nu s-a putut actualiza moneda.");
}

export async function getFees() {
    const response = await fetch(`${API_BASE_URL}/fees?page=0&size=100`, {
        headers: getAuthHeaders(),
    });

    return handleResponse(response, "Nu s-au putut încărca taxele.");
}

export async function createFee(data) {
    const response = await fetch(`${API_BASE_URL}/fees`, {
        method: "POST",
        headers: getAuthHeaders(true),
        body: JSON.stringify(data),
    });

    return handleResponse(response, "Nu s-a putut crea taxa.");
}

export async function updateFee(id, data) {
    const response = await fetch(`${API_BASE_URL}/fees/${id}`, {
        method: "PUT",
        headers: getAuthHeaders(true),
        body: JSON.stringify(data),
    });

    return handleResponse(response, "Nu s-a putut actualiza taxa.");
}

export async function getRiskFactors() {
    const response = await fetch(`${API_BASE_URL}/risk-factors?page=0&size=100`, {
        headers: getAuthHeaders(),
    });

    return handleResponse(response, "Nu s-au putut încărca factorii de risc.");
}

export async function createRiskFactor(data) {
    const response = await fetch(`${API_BASE_URL}/risk-factors`, {
        method: "POST",
        headers: getAuthHeaders(true),
        body: JSON.stringify(data),
    });

    return handleResponse(response, "Nu s-a putut crea factorul de risc.");
}

export async function updateRiskFactor(id, data) {
    const response = await fetch(`${API_BASE_URL}/risk-factors/${id}`, {
        method: "PUT",
        headers: getAuthHeaders(true),
        body: JSON.stringify(data),
    });

    return handleResponse(response, "Nu s-a putut actualiza factorul de risc.");
}