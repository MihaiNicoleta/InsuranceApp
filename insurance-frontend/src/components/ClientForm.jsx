import {useState} from "react";
import {createClient} from "../services/clientService.js";

const initialFormData = {
    clientType: "",
    name: "",
    identifier: "",
    email: "",
    phone: "",
    addressLine: "",
};

const ClientForm = ({open, onClose, onSuccess}) => {
    const [formData, setFormData] = useState(initialFormData);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [fieldErrors, setFieldErrors] = useState({});

    if (!open) return null;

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

        if (!formData.clientType) {
            errors.clientType = "Tipul clientului este obligatoriu.";
        }

        if (!formData.name.trim()) {
            errors.name = "Numele este obligatoriu.";
        } else if (formData.name.length > 200) {
            errors.name = "Numele poate avea maxim 200 caractere.";
        }

        if (!formData.identifier.trim()) {
            errors.identifier = "CNP / CUI este obligatoriu.";
        } else if (formData.identifier.length > 30) {
            errors.identifier = "Identificatorul poate avea maxim 30 caractere.";
        }

        if (!formData.email.trim()) {
            errors.email = "Emailul este obligatoriu.";
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
            errors.email = "Email invalid.";
        } else if (formData.email.length > 200) {
            errors.email = "Emailul poate avea maxim 200 caractere.";
        }

        if (!formData.phone.trim()) {
            errors.phone = "Telefonul este obligatoriu.";
        } else if (formData.phone.length > 50) {
            errors.phone = "Telefonul poate avea maxim 50 caractere.";
        }

        if (formData.addressLine.length > 255) {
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

            await createClient(payload);

            setFormData(initialFormData);//after save the form is empty and no errors
            setFieldErrors({});

            if (onSuccess) {
                onSuccess();
            }
        } catch (err) {
            const apiFieldErrors = err.fieldErrors || {};
            setFieldErrors(apiFieldErrors);

            if (Object.keys(apiFieldErrors).length > 0) {
                setError("");
            } else {
                setError(err.generalMessage || "Nu s-a putut crea clientul.");
            }
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-full max-w-xl rounded-2xl bg-white p-6 shadow-lg">
                <div className="mb-6 flex justify-between">
                    <div>
                        <h2 className="text-xl font-semibold">Adaugă client nou</h2>
                        <p className="text-sm text-slate-500">
                            Introdu informațiile clientului
                        </p>
                    </div>

                    <button onClick={onClose}>✕</button>
                </div>

                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="text-sm font-medium">Tip client *</label>
                        <select
                            name="clientType"
                            value={formData.clientType}
                            onChange={handleChange}
                            className="mt-1 w-full rounded-lg border px-3 py-2"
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
                        <label className="text-sm font-medium">Nume *</label>
                        <input
                            name="name"
                            value={formData.name}
                            onChange={handleChange}
                            className="mt-1 w-full rounded-lg border px-3 py-2"
                        />
                        {fieldErrors.name && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.name}</p>
                        )}
                    </div>

                    <div>
                        <label className="text-sm font-medium">CNP / CUI *</label>
                        <input
                            name="identifier"
                            value={formData.identifier}
                            onChange={handleChange}
                            className="mt-1 w-full rounded-lg border px-3 py-2"
                        />
                        {fieldErrors.identifier && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.identifier}</p>
                        )}
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                        <div>
                            <label className="text-sm font-medium">Email *</label>
                            <input
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.email && (
                                <p className="mt-1 text-sm text-red-500">{fieldErrors.email}</p>
                            )}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Telefon *</label>
                            <input
                                name="phone"
                                value={formData.phone}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.phone && (
                                <p className="mt-1 text-sm text-red-500">{fieldErrors.phone}</p>
                            )}
                        </div>
                    </div>

                    <div>
                        <label className="text-sm font-medium">Adresă</label>
                        <input
                            name="addressLine"
                            value={formData.addressLine}
                            onChange={handleChange}
                            className="mt-1 w-full rounded-lg border px-3 py-2"
                        />
                        {fieldErrors.addressLine && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.addressLine}</p>
                        )}
                    </div>

                    {error && (
                        <p className="text-sm text-red-500">{error}</p>
                    )}

                    <div className="flex justify-end gap-3 pt-4">
                        <button
                            type="button"
                            onClick={onClose}
                            className="rounded-lg border px-4 py-2"
                        >
                            Anulează
                        </button>

                        <button
                            type="submit"
                            disabled={loading}
                            className="rounded-lg bg-slate-900 px-4 py-2 text-white"
                        >
                            {loading ? "Se salvează..." : "Adaugă client"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default ClientForm;