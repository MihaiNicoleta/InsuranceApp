const API_BASE_URL = "http://localhost:8080/api/brokers/clients";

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
                code === "name" ||
                code === "identifier" ||
                code === "email" ||
                code === "phone" ||
                code === "addressLine" ||
                code === "clientType" ||
                code === "reason"
            ) {
                fieldErrors[code] = message;
            }

            if (code === "CLIENT_IDENTIFIER_ALREADY_EXISTS") {
                fieldErrors.identifier = "Există deja un client cu acest CNP/CUI.";
            }

            if (code === "CLIENT_EMAIL_ALREADY_EXISTS") {
                fieldErrors.email = "Există deja un client cu acest email.";
            }

            if (code === "CLIENT_PHONE_ALREADY_EXISTS") {
                fieldErrors.phone = "Există deja un client cu acest telefon.";
            }

            if (code === "INVALID_CNP_LENGTH") {
                fieldErrors.identifier = "CNP-ul trebuie să aibă exact 13 cifre.";
            }

            if (code === "INVALID_IDENTIFIER_FOR_CLIENT_TYPE") {
                fieldErrors.identifier = "Identificator invalid pentru tipul de client selectat.";
            }

            if (code === "IDENTIFIER_CANNOT_BE_CHANGED") {
                fieldErrors.identifier = "Identificatorul nu poate fi modificat din această secțiune.";
            }

            if (code === "IDENTITY_TYPE_CHANGE_REQUIRES_IDENTIFIER_CHANGE") {
                fieldErrors.identifier = "Dacă schimbi tipul clientului, trebuie să schimbi și identificatorul.";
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

export async function getClients(params = {}) {
    const searchParams = new URLSearchParams();

    if (params.name) {
        searchParams.append("name", params.name);
    }

    if (params.identifier) {
        searchParams.append("identifier", params.identifier);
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
        await parseApiError(response, "Nu s-a putut încărca lista de clienți.");
    }

    return response.json();
}

export async function getClientById(clientId) {
    const response = await fetch(`${API_BASE_URL}/${clientId}`, {
        method: "GET",
        headers: getAuthHeaders(),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut încărca clientul.");
    }

    return response.json();
}

export async function createClient(clientData) {
    const response = await fetch(API_BASE_URL, {
        method: "POST",
        headers: getAuthHeaders(true),
        body: JSON.stringify(clientData),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut crea clientul.");
    }

    return response.json();
}

export async function updateClient(clientId, clientData) {
    const response = await fetch(`${API_BASE_URL}/${clientId}`, {
        method: "PUT",
        headers: getAuthHeaders(true),
        body: JSON.stringify(clientData),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut actualiza clientul.");
    }

    return response.json();
}

export async function patchClientIdentity(clientId, identityData, changedBy) {
    const response = await fetch(`${API_BASE_URL}/${clientId}/identity`, {
        method: "PATCH",
        headers: getAuthHeaders(
            true,
            changedBy ? { "X-Changed-By": changedBy } : {}
        ),
        body: JSON.stringify(identityData),
    });

    if (!response.ok) {
        await parseApiError(response, "Nu s-a putut actualiza identitatea clientului.");
    }

    return response.json();
}