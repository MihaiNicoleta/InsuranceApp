const API_BASE_URL = "http://localhost:8080/api/brokers/policies";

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
                code === "clientId" ||
                code === "buildingId" ||
                code === "brokerId" ||
                code === "currencyId" ||
                code === "basePremium" ||
                code === "startDate" ||
                code === "endDate" ||
                code === "reason"
            ) {
                fieldErrors[code] = message;
            }

            if (code === "CLIENT_NOT_FOUND") {
                fieldErrors.clientId = "Clientul selectat nu există.";
            }

            if (code === "BUILDING_NOT_FOUND") {
                fieldErrors.buildingId = "Clădirea selectată nu există.";
            }

            if (code === "BROKER_NOT_FOUND") {
                fieldErrors.brokerId = "Brokerul selectat nu există.";
            }

            if (code === "CURRENCY_NOT_FOUND") {
                fieldErrors.currencyId = "Moneda selectată nu există.";
            }

            if (code === "BUILDING_NOT_OWNED_BY_CLIENT") {
                fieldErrors.buildingId = "Clădirea nu aparține clientului selectat.";
            }

            if (code === "BROKER_INACTIVE") {
                fieldErrors.brokerId = "Brokerul selectat este inactiv.";
            }

            if (code === "CURRENCY_INACTIVE") {
                fieldErrors.currencyId = "Moneda selectată este inactivă.";
            }

            if (code === "INVALID_POLICY_PERIOD") {
                fieldErrors.endDate = "Data de sfârșit trebuie să fie după data de început.";
            }

            if (code === "POLICY_NOT_FOUND") {
                generalMessage = "Polița nu a fost găsită.";
            }

            if (code === "INVALID_POLICY_STATUS_TRANSITION") {
                generalMessage = "Polița nu poate fi activată în starea curentă.";
            }

            if (code === "POLICY_START_DATE_IN_PAST") {
                fieldErrors.startDate = "Data de început nu poate fi în trecut la activare.";
            }

            if (code === "ONLY_ACTIVE_POLICY_CAN_BE_CANCELLED") {
                generalMessage = "Doar polițele active pot fi anulate.";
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

export async function getPolicies(params = {}) {
    const searchParams = new URLSearchParams();

    if (params.clientId) {
        searchParams.append("clientId", params.clientId);
    }

    if (params.brokerId) {
        searchParams.append("brokerId", params.brokerId);
    }

    if (params.status) {
        searchParams.append("status", params.status);
    }

    if (params.startDate) {
        searchParams.append("startDate", params.startDate);
    }

    if (params.endDate) {
        searchParams.append("endDate", params.endDate);
    }

    if (params.page !== undefined) {
        searchParams.append("page", params.page);
    }

    if (params.size !== undefined) {
        searchParams.append("size", params.size);
    }

    const url = searchParams.toString()
        ? `${API_BASE_URL}?${searchParams.toString()}`
        : API_BASE_URL;

    const response = await fetch(url, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut încărca lista de polițe.");
    }

    return response.json();
}

export async function getPolicyById(policyId) {
    const response = await fetch(`${API_BASE_URL}/${policyId}`, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-au putut încărca detaliile poliței.");
    }

    return response.json();
}

export async function createDraftPolicy(policyData) {
    const response = await fetch(API_BASE_URL, {
        method: "POST",
        headers: getAuthHeaders(true),
        body: JSON.stringify(policyData),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut crea draftul poliței.");
    }

    return response.json();
}

export async function activatePolicy(policyId) {
    const response = await fetch(`${API_BASE_URL}/${policyId}/activate`, {
        method: "POST",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut activa polița.");
    }

    return response.json();
}

export async function cancelPolicy(policyId, cancelData) {
    const response = await fetch(`${API_BASE_URL}/${policyId}/cancel`, {
        method: "POST",
        headers: getAuthHeaders(true),
        body: JSON.stringify(cancelData),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut anula polița.");
    }

    return response.json();
}