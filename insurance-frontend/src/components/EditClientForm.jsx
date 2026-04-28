import {useEffect, useState} from "react";
import {updateClient} from "../services/clientService.js";

const getInitialData = (client) => ({
    clientType: client?.clientType || "",
    name: client?.name || "",
    identifier: client?.identifier || "",
    email: client?.email || "",
    phone: client?.phone || "",
    addressLine: client?.addressLine || "",
});

const EditClientForm = ({open, onClose, client, onSuccess}) => {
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
        const {name, value} = e.target;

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

        if (!formData.name.trim()) {
            errors.name = "Numele este obligatoriu.";
        } else if (formData.name.trim().length > 200) {
            errors.name = "Numele poate avea maxim 200 caractere.";
        }

        if (!formData.email.trim()) {
            errors.email = "Emailul este obligatoriu.";
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
            errors.email = "Email invalid.";
        } else if (formData.email.trim().length > 200) {
            errors.email = "Emailul poate avea maxim 200 caractere.";
        }

        if (!formData.phone.trim()) {
            errors.phone = "Telefonul este obligatoriu.";
        } else if (formData.phone.trim().length > 50) {
            errors.phone = "Telefonul poate avea maxim 50 caractere.";
        }

        if (formData.addressLine.trim().length > 255) {
            errors.addressLine = "Adresa poate avea maxim 255 caractere.";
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
                name: formData.name.trim(),
                identifier: formData.identifier.trim(),
                email: formData.email.trim(),
                phone: formData.phone.trim(),
                addressLine: formData.addressLine.trim(),
            };

            const updatedClient = await updateClient(client.id, payload);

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
                setError(err.generalMessage || "Nu s-a putut actualiza clientul.");
            }
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-full max-w-3xl rounded-2xl bg-white p-8 shadow-lg">
                <div className="mb-6 flex items-start justify-between">
                    <div>
                        <h2 className="text-3xl font-semibold">Editează client</h2>
                        <p className="mt-2 text-lg text-slate-500">
                            Modifică informațiile clientului
                        </p>
                    </div>

                    <button type="button" onClick={onClose} className="text-3xl text-slate-500">
                        ×
                    </button>
                </div>

                <form onSubmit={handleSubmit} className="space-y-5">
                    <div>
                        <label className="mb-2 block text-sm font-medium">
                            Nume complet / Companie *
                        </label>
                        <input
                            name="name"
                            value={formData.name}
                            onChange={handleChange}
                            className="w-full rounded-2xl border px-4 py-3"
                        />
                        {fieldErrors.name && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.name}</p>
                        )}
                    </div>

                    <div className="grid grid-cols-2 gap-4">
                        <div>
                            <label className="mb-2 block text-sm font-medium">Email *</label>
                            <input
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                className="w-full rounded-2xl border px-4 py-3"
                            />
                            {fieldErrors.email && (
                                <p className="mt-1 text-sm text-red-500">{fieldErrors.email}</p>
                            )}
                        </div>

                        <div>
                            <label className="mb-2 block text-sm font-medium">Telefon *</label>
                            <input
                                name="phone"
                                value={formData.phone}
                                onChange={handleChange}
                                className="w-full rounded-2xl border px-4 py-3"
                            />
                            {fieldErrors.phone && (
                                <p className="mt-1 text-sm text-red-500">{fieldErrors.phone}</p>
                            )}
                        </div>
                    </div>

                    <div>
                        <label className="mb-2 block text-sm font-medium">Adresă</label>
                        <input
                            name="addressLine"
                            value={formData.addressLine}
                            onChange={handleChange}
                            className="w-full rounded-2xl border px-4 py-3"
                        />
                        {fieldErrors.addressLine && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.addressLine}</p>
                        )}
                    </div>

                    <div className="grid grid-cols-2 gap-4">
                        <div>
                            <label className="mb-2 block text-sm font-medium">Tip client</label>
                            <input
                                value={formData.clientType === "INDIVIDUAL" ? "Persoană fizică" : "Firmă"}
                                disabled
                                className="w-full rounded-2xl border bg-slate-100 px-4 py-3 text-slate-500"
                            />
                        </div>

                        <div>
                            <label className="mb-2 block text-sm font-medium">CNP / CUI</label>
                            <input
                                value={formData.identifier}
                                disabled
                                className="w-full rounded-2xl border bg-slate-100 px-4 py-3 text-slate-500"
                            />
                        </div>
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
                            {loading ? "Se salvează..." : "Salvează modificările"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default EditClientForm;