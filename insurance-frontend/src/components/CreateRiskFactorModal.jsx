import { useState } from "react";

const CreateRiskFactorModal = ({ open, onClose, onSubmit }) => {
    const [form, setForm] = useState({
        level: "BUILDING_TYPE",
        referenceId: "",
        buildingType: "",
        adjustmentPercentage: "",
        active: true,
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
            level: form.level,
            referenceId:
                form.level === "BUILDING_TYPE" ? null : Number(form.referenceId),
            buildingType:
                form.level === "BUILDING_TYPE" ? form.buildingType : null,
            adjustmentPercentage: Number(form.adjustmentPercentage),
            active: form.active,
        });
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-full max-w-md rounded-3xl bg-white p-6">
                <h2 className="text-xl font-semibold mb-4">
                    Adaugă factor de risc
                </h2>

                <form onSubmit={handleSubmit} className="space-y-4">

                    {/* LEVEL */}
                    <select
                        name="level"
                        value={form.level}
                        onChange={handleChange}
                        className="w-full border p-3 rounded-xl"
                    >
                        <option value="BUILDING_TYPE">Building Type</option>
                        <option value="COUNTRY">Country</option>
                        <option value="COUNTY">County</option>
                        <option value="CITY">City</option>
                    </select>

                    {/* BUILDING TYPE */}
                    {form.level === "BUILDING_TYPE" && (
                        <input
                            name="buildingType"
                            placeholder="Ex: INDUSTRIAL"
                            onChange={handleChange}
                            className="w-full border p-3 rounded-xl"
                        />
                    )}

                    {/* REFERENCE ID */}
                    {form.level !== "BUILDING_TYPE" && (
                        <input
                            name="referenceId"
                            placeholder="ID referință"
                            onChange={handleChange}
                            className="w-full border p-3 rounded-xl"
                        />
                    )}

                    {/* PERCENT */}
                    <input
                        name="adjustmentPercentage"
                        type="number"
                        placeholder="Procent"
                        onChange={handleChange}
                        className="w-full border p-3 rounded-xl"
                    />

                    <label className="flex gap-2">
                        <input
                            type="checkbox"
                            name="active"
                            checked={form.active}
                            onChange={handleChange}
                        />
                        Activ
                    </label>

                    <div className="flex justify-end gap-2">
                        <button type="button" onClick={onClose}>
                            Anulează
                        </button>
                        <button
                            type="submit"
                            className="bg-black text-white px-4 py-2 rounded-xl"
                        >
                            Salvează
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CreateRiskFactorModal;