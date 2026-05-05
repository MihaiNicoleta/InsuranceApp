import { useState } from "react";

const CreateBrokerModal = ({ open, onClose, onSubmit }) => {
    const [form, setForm] = useState({
        brokerCode: "",
        name: "",
        email: "",
        phone: "",
        status: "ACTIVE",
        commissionPercentage: "",
        password: "",
    });

    if (!open) return null;

    const handleChange = (e) => {
        const { name, value } = e.target;

        setForm((prev) => ({
            ...prev,
            [name]: value,
        }));
    };

    const handleSubmit = (e) => {
        e.preventDefault();

        onSubmit({
            brokerCode: form.brokerCode,
            name: form.name,
            email: form.email,
            phone: form.phone,
            status: form.status,
            commissionPercentage: Number(form.commissionPercentage),
            password: form.password,
        });

        setForm({
            brokerCode: "",
            name: "",
            email: "",
            phone: "",
            status: "ACTIVE",
            commissionPercentage: "",
            password: "",
        });
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 px-4">
            <div className="w-full max-w-lg rounded-3xl bg-white p-8 shadow-lg">
                <h2 className="text-2xl font-semibold text-slate-900">
                    Adaugă broker
                </h2>
                <p className="mt-1 text-slate-500">
                    Creează brokerul și contul lui de autentificare.
                </p>

                <form onSubmit={handleSubmit} className="mt-6 space-y-4">
                    <input
                        name="brokerCode"
                        value={form.brokerCode}
                        onChange={handleChange}
                        placeholder="Cod broker: BRK001"
                        className="w-full rounded-2xl border px-4 py-3"
                        required
                    />

                    <input
                        name="name"
                        value={form.name}
                        onChange={handleChange}
                        placeholder="Nume broker"
                        className="w-full rounded-2xl border px-4 py-3"
                        required
                    />

                    <input
                        name="email"
                        type="email"
                        value={form.email}
                        onChange={handleChange}
                        placeholder="Email"
                        className="w-full rounded-2xl border px-4 py-3"
                        required
                    />

                    <input
                        name="phone"
                        value={form.phone}
                        onChange={handleChange}
                        placeholder="Telefon"
                        className="w-full rounded-2xl border px-4 py-3"
                        required
                    />

                    <input
                        name="commissionPercentage"
                        type="number"
                        step="0.01"
                        value={form.commissionPercentage}
                        onChange={handleChange}
                        placeholder="Comision %"
                        className="w-full rounded-2xl border px-4 py-3"
                        required
                    />

                    <input
                        name="password"
                        type="password"
                        value={form.password}
                        onChange={handleChange}
                        placeholder="Parolă cont"
                        className="w-full rounded-2xl border px-4 py-3"
                        required
                    />

                    <select
                        name="status"
                        value={form.status}
                        onChange={handleChange}
                        className="w-full rounded-2xl border px-4 py-3"
                    >
                        <option value="ACTIVE">Activ</option>
                        <option value="INACTIVE">Inactiv</option>
                    </select>

                    <div className="flex justify-end gap-3 pt-4">
                        <button
                            type="button"
                            onClick={onClose}
                            className="rounded-2xl border px-5 py-3 font-semibold"
                        >
                            Anulează
                        </button>

                        <button
                            type="submit"
                            className="rounded-2xl bg-slate-950 px-5 py-3 font-semibold text-white"
                        >
                            Salvează
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CreateBrokerModal;