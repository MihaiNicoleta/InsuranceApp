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
        throw {
            generalMessage: fallbackMessage,
            fieldErrors: {},
        };
    }

    const fieldErrors = {};
    let generalMessage = fallbackMessage;

    if (Array.isArray(data) && data.length > 0) {
        generalMessage = data[0].message || fallbackMessage;

        data.forEach((err) => {
            const code = err.code;
            const message = err.message;

            if (
                code === "cityId" ||
                code === "street" ||
                code === "number" ||
                code === "constructionYear" ||
                code === "buildingType" ||
                code === "floors" ||
                code === "surfaceArea" ||
                code === "insuredValue" ||
                code === "riskIndicators"
            ) {
                fieldErrors[code] = message;
            }

            if (code === "CLIENT_NOT_FOUND") {
                generalMessage = "Clientul nu a fost găsit.";
            }

            if (code === "CITY_NOT_FOUND") {
                fieldErrors.cityId = "Orașul selectat nu există.";
            }

            if (code === "BUILDING_NOT_FOUND") {
                generalMessage = "Clădirea nu a fost găsită.";
            }
        });
    } else if (data?.message) {
        generalMessage = data.message;
    }

    throw {
        generalMessage,
        fieldErrors,
    };
}

export async function getBuildingsForClient(clientId, params = {}) {
    const searchParams = new URLSearchParams();

    if (params.page !== undefined) {
        searchParams.append("page", params.page);
    }

    if (params.size !== undefined) {
        searchParams.append("size", params.size);
    }

    const url = searchParams.toString()
        ? `${API_BASE_URL}/clients/${clientId}/buildings?${searchParams.toString()}`
        : `${API_BASE_URL}/clients/${clientId}/buildings`;

    const response = await fetch(url, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut încărca lista de clădiri.");
    }

    return response.json();
}

export async function getBuildingById(buildingId) {
    const response = await fetch(`${API_BASE_URL}/buildings/${buildingId}`, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-au putut încărca detaliile clădirii.");
    }

    return response.json();
}

export async function createBuilding(clientId, buildingData) {
    const response = await fetch(`${API_BASE_URL}/clients/${clientId}/buildings`, {
        method: "POST",
        headers: getAuthHeaders(true),
        body: JSON.stringify(buildingData),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut crea clădirea.");
    }

    return response.json();
}

export async function updateBuilding(buildingId, buildingData) {
    const response = await fetch(`${API_BASE_URL}/buildings/${buildingId}`, {
        method: "PUT",
        headers: getAuthHeaders(true),
        body: JSON.stringify(buildingData),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut actualiza clădirea.");
    }

    return response.json();
}