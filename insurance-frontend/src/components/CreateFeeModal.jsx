import { useState } from "react";

const CreateFeeModal = ({ open, onClose, onSubmit }) => {
    const [form, setForm] = useState({
        name: "",
        percentage: "",
        isActive: true,
    });

    if (!open) return null;

    const handleChange = (e) => {
        const { name, value, type, checked } = e.target;

        setForm((prev) => ({
            ...prev,
            [name]: type === "checkbox" ? checked : value,
        }));
    };

    const handleSubmit = (e) => {
        e.preventDefault();

        onSubmit({
            name: form.name,
            percentage: Number(form.percentage),
            isActive: form.isActive,
        });

        setForm({
            name: "",
            percentage: "",
            isActive: true,
        });
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 px-4">
            <div className="w-full max-w-lg rounded-3xl bg-white p-8 shadow-lg">
                <h2 className="text-2xl font-semibold text-slate-900">Adaugă taxă</h2>
                <p className="mt-1 text-slate-500">Completează configurația de comision.</p>

                <form onSubmit={handleSubmit} className="mt-6 space-y-4">
                    <input name="name" value={form.name} onChange={handleChange} placeholder="Nume taxă" className="w-full rounded-2xl border px-4 py-3" required />
                    <input name="percentage" type="number" step="0.0001" value={form.percentage} onChange={handleChange} placeholder="Procent" className="w-full rounded-2xl border px-4 py-3" required />

                    <label className="flex items-center gap-3">
                        <input name="isActive" type="checkbox" checked={form.isActive} onChange={handleChange} />
                        Activă
                    </label>

                    <div className="flex justify-end gap-3 pt-4">
                        <button type="button" onClick={onClose} className="rounded-2xl border px-5 py-3 font-semibold">
                            Anulează
                        </button>
                        <button type="submit" className="rounded-2xl bg-slate-950 px-5 py-3 font-semibold text-white">
                            Salvează
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CreateFeeModal;