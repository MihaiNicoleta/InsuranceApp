import { useState } from "react";

const CreateCurrencyModal = ({ open, onClose, onSubmit }) => {
    const [form, setForm] = useState({
        code: "",
        name: "",
        exchangeRateToBase: "",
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
            code: form.code,
            name: form.name,
            exchangeRateToBase: Number(form.exchangeRateToBase),
            isActive: form.isActive,
        });

        setForm({
            code: "",
            name: "",
            exchangeRateToBase: "",
            isActive: true,
        });
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 px-4">
            <div className="w-full max-w-lg rounded-3xl bg-white p-8 shadow-lg">
                <h2 className="text-2xl font-semibold text-slate-900">Adaugă monedă</h2>
                <p className="mt-1 text-slate-500">Completează datele monedei.</p>

                <form onSubmit={handleSubmit} className="mt-6 space-y-4">
                    <input name="code" value={form.code} onChange={handleChange} placeholder="Cod: EUR" className="w-full rounded-2xl border px-4 py-3" required />
                    <input name="name" value={form.name} onChange={handleChange} placeholder="Nume: Euro" className="w-full rounded-2xl border px-4 py-3" required />
                    <input name="exchangeRateToBase" type="number" step="0.000001" value={form.exchangeRateToBase} onChange={handleChange} placeholder="Curs: 4.890000" className="w-full rounded-2xl border px-4 py-3" required />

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

export default CreateCurrencyModal;