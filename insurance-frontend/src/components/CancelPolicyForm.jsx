import {useEffect, useState} from "react";
import {cancelPolicy} from "../services/policyService.js";

const initialFormData = {
    reason: "",
    cancellationDate: new Date().toISOString().split("T")[0],
};

const CancelPolicyForm = ({open, onClose, policy, onSuccess}) => {
    const [formData, setFormData] = useState(initialFormData);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [fieldErrors, setFieldErrors] = useState({});

    useEffect(() => {
        if (open) {
            setFormData(initialFormData);
            setError("");
            setFieldErrors({});
        }
    }, [open]);

    if (!open || !policy) return null;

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

        if (!formData.reason.trim()) {
            errors.reason = "Motivul anulării este obligatoriu.";
        } else if (formData.reason.trim().length > 500) {
            errors.reason = "Motivul poate avea maxim 500 caractere.";
        }

        setFieldErrors(errors);
        return Object.keys(errors).length === 0;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (!validateForm()) return;

        try {
            setLoading(true);
            setError("");

            const payload = {
                reason: formData.reason.trim(),
                cancellationDate: formData.cancellationDate || null,
            };

            const updated = await cancelPolicy(policy.id, payload);

            if (onSuccess) {
                onSuccess(updated);
            }

            onClose();
        } catch (err) {
            const apiFieldErrors = err.fieldErrors || {};
            setFieldErrors(apiFieldErrors);

            if (Object.keys(apiFieldErrors).length > 0) {
                setError("");
            } else {
                setError(err.generalMessage || "Nu s-a putut anula polița.");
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
                        <h2 className="text-xl font-semibold">Anulează polița</h2>
                        <p className="text-sm text-slate-500">
                            Confirmă anularea poliței {policy.policyNumber}
                        </p>
                    </div>

                    <button type="button" onClick={onClose}>✕</button>
                </div>

                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="text-sm font-medium">Data anulării</label>
                        <input
                            type="date"
                            name="cancellationDate"
                            value={formData.cancellationDate}
                            onChange={handleChange}
                            className="mt-1 w-full rounded-lg border px-3 py-2"
                        />
                    </div>

                    <div>
                        <label className="text-sm font-medium">Motiv *</label>
                        <textarea
                            name="reason"
                            value={formData.reason}
                            onChange={handleChange}
                            rows={4}
                            className="mt-1 w-full rounded-lg border px-3 py-2"
                        />
                        {fieldErrors.reason && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.reason}</p>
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
                            Renunță
                        </button>

                        <button
                            type="submit"
                            disabled={loading}
                            className="rounded-lg bg-red-600 px-4 py-2 text-white"
                        >
                            {loading ? "Se anulează..." : "Confirmă anularea"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CancelPolicyForm;