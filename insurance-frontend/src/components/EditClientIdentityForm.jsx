import { useEffect, useState } from "react";
import { patchClientIdentity } from "../services/clientService.js";

const getInitialData = (client) => ({
    clientType: client?.clientType || "",
    identifier: client?.identifier || "",
    reason: "",
});

const EditClientIdentityForm = ({ open, onClose, client, onSuccess, changedBy }) => {
    const [formData, setFormData] = useState(getInitialData(client));
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [fieldErrors, setFieldErrors] = useState({});

    useEffect(() => {
        if (client) {
            setFormData(getInitialData(client));
            setError("");
            setFieldErrors({});
        }
    }, [client]);

    if (!open || !client) return null;

    const handleChange = (e) => {
        const { name, value } = e.target;

        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));

        setFieldErrors((prev) => ({
            ...prev,
            [name]: "",
        }));

        setError("");
    };

    const validateForm = () => {
        const errors = {};

        if (!formData.clientType) {
            errors.clientType = "Tipul clientului este obligatoriu.";
        }

        if (!formData.identifier.trim()) {
            errors.identifier = "CNP / CUI este obligatoriu.";
        } else if (formData.identifier.trim().length > 30) {
            errors.identifier = "Identificatorul poate avea maxim 30 caractere.";
        }

        if (!formData.reason.trim()) {
            errors.reason = "Motivul modificării este obligatoriu.";
        } else if (formData.reason.trim().length > 500) {
            errors.reason = "Motivul poate avea maxim 500 caractere.";
        }

        setFieldErrors(errors);
        return Object.keys(errors).length === 0;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (!validateForm()) {
            return;
        }

        try {
            setLoading(true);
            setError("");

            const payload = {
                clientType: formData.clientType,
                identifier: formData.identifier.trim(),
                reason: formData.reason.trim(),
            };

            const updatedClient = await patchClientIdentity(client.id, payload, changedBy);

            if (onSuccess) {
                onSuccess(updatedClient);
            }

            onClose();
        } catch (err) {
            const apiFieldErrors = err.fieldErrors || {};
            setFieldErrors(apiFieldErrors);

            if (Object.keys(apiFieldErrors).length > 0) {
                setError("");
            } else {
                setError(err.generalMessage || "Nu s-a putut actualiza identitatea clientului.");
            }
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-full max-w-2xl rounded-2xl bg-white p-8 shadow-lg">
                <div className="mb-6 flex items-start justify-between">
                    <div>
                        <h2 className="text-3xl font-semibold">Actualizează identitatea</h2>
                        <p className="mt-2 text-lg text-slate-500">
                            Modifică tipul clientului și/sau CNP-ul / CUI-ul
                        </p>
                    </div>

                    <button type="button" onClick={onClose} className="text-3xl text-slate-500">
                        ×
                    </button>
                </div>

                <form onSubmit={handleSubmit} className="space-y-5">
                    <div>
                        <label className="mb-2 block text-sm font-medium">Tip client *</label>
                        <select
                            name="clientType"
                            value={formData.clientType}
                            onChange={handleChange}
                            className="w-full rounded-2xl border px-4 py-3"
                        >
                            <option value="">Selectează</option>
                            <option value="INDIVIDUAL">Persoană fizică</option>
                            <option value="COMPANY">Firmă</option>
                        </select>
                        {fieldErrors.clientType && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.clientType}</p>
                        )}
                    </div>

                    <div>
                        <label className="mb-2 block text-sm font-medium">CNP / CUI *</label>
                        <input
                            name="identifier"
                            value={formData.identifier}
                            onChange={handleChange}
                            className="w-full rounded-2xl border px-4 py-3"
                        />
                        {fieldErrors.identifier && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.identifier}</p>
                        )}
                    </div>

                    <div>
                        <label className="mb-2 block text-sm font-medium">Motiv modificare *</label>
                        <textarea
                            name="reason"
                            value={formData.reason}
                            onChange={handleChange}
                            rows={4}
                            className="w-full rounded-2xl border px-4 py-3"
                        />
                        {fieldErrors.reason && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.reason}</p>
                        )}
                    </div>

                    {error && <p className="text-sm text-red-500">{error}</p>}

                    <div className="flex justify-end gap-3 pt-4">
                        <button
                            type="button"
                            onClick={onClose}
                            className="rounded-2xl border px-6 py-3"
                        >
                            Anulează
                        </button>

                        <button
                            type="submit"
                            disabled={loading}
                            className="rounded-2xl bg-slate-950 px-6 py-3 text-white"
                        >
                            {loading ? "Se salvează..." : "Salvează"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default EditClientIdentityForm;