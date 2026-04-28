const API_BASE_URL = "http://localhost:8080/api/brokers";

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
        throw new Error(fallbackMessage);
    }

    if (Array.isArray(data) && data.length > 0) {
        throw new Error(data[0].message || fallbackMessage);
    }

    if (data?.message) {
        throw new Error(data.message);
    }

    throw new Error(fallbackMessage);
}

export async function getCountries(params = {}) {
    const searchParams = new URLSearchParams();

    if (params.page !== undefined) {
        searchParams.append("page", params.page);
    }

    if (params.size !== undefined) {
        searchParams.append("size", params.size);
    }

    const url = searchParams.toString()
        ? `${API_BASE_URL}/countries?${searchParams.toString()}`
        : `${API_BASE_URL}/countries`;

    const response = await fetch(url, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut încărca lista de țări.");
    }

    return response.json();
}

export async function getCountiesByCountry(countryId, params = {}) {
    const searchParams = new URLSearchParams();

    if (params.page !== undefined) {
        searchParams.append("page", params.page);
    }

    if (params.size !== undefined) {
        searchParams.append("size", params.size);
    }

    const url = searchParams.toString()
        ? `${API_BASE_URL}/countries/${countryId}/counties?${searchParams.toString()}`
        : `${API_BASE_URL}/countries/${countryId}/counties`;

    const response = await fetch(url, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut încărca lista de județe.");
    }

    return response.json();
}

export async function getCitiesByCounty(countyId, params = {}) {
    const searchParams = new URLSearchParams();

    if (params.page !== undefined) {
        searchParams.append("page", params.page);
    }

    if (params.size !== undefined) {
        searchParams.append("size", params.size);
    }

    const url = searchParams.toString()
        ? `${API_BASE_URL}/counties/${countyId}/cities?${searchParams.toString()}`
        : `${API_BASE_URL}/counties/${countyId}/cities`;

    const response = await fetch(url, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut încărca lista de orașe.");
    }

    return response.json();
}