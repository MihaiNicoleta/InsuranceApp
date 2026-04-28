import { useEffect, useState } from "react";
import { updateBuilding } from "../services/buildingService.js";
import {
    getCountries,
    getCountiesByCountry,
    getCitiesByCounty,
} from "../services/geographyService.js";

const RISK_OPTIONS = [
    "EARTHQUAKE",
    "FLOOD",
    "FIRE",
    "LANDSLIDE",
];

const BUILDING_TYPE_OPTIONS = [
    { value: "HOUSE", label: "Casă" },
    { value: "APARTMENT_BUILDING", label: "Bloc" },
    { value: "COMMERCIAL", label: "Clădire comercială" },
    { value: "INDUSTRIAL", label: "Clădire industrială" },
];

const getInitialData = (building) => ({
    countryId: building?.countryId?.toString() || "",
    countyId: building?.countyId?.toString() || "",
    cityId: building?.cityId?.toString() || "",
    street: building?.street || "",
    number: building?.number || "",
    constructionYear: building?.constructionYear?.toString() || "",
    buildingType: building?.buildingType || "",
    floors: building?.floors?.toString() || "",
    surfaceArea: building?.surfaceArea?.toString() || "",
    insuredValue: building?.insuredValue?.toString() || "",
    riskIndicators: building?.riskIndicators || [],
});

const EditBuildingForm = ({ open, onClose, building, onSuccess }) => {
    const [formData, setFormData] = useState(getInitialData(building));
    const [loading, setLoading] = useState(false);
    const [loadingGeo, setLoadingGeo] = useState(false);
    const [error, setError] = useState("");
    const [fieldErrors, setFieldErrors] = useState({});

    const [countries, setCountries] = useState([]);
    const [counties, setCounties] = useState([]);
    const [cities, setCities] = useState([]);

    useEffect(() => {
        if (!open || !building) return;

        setFormData(getInitialData(building));
        setFieldErrors({});
        setError("");
    }, [open, building]);

    useEffect(() => {
        if (!open) return;

        const loadCountries = async () => {
            try {
                setLoadingGeo(true);
                const response = await getCountries({ page: 0, size: 200 });
                setCountries(response.content || []);
            } catch (err) {
                setError(err.message || "Nu s-au putut încărca țările.");
            } finally {
                setLoadingGeo(false);
            }
        };

        loadCountries();
    }, [open]);

    useEffect(() => {
        if (!open || !formData.countryId) {
            setCounties([]);
            return;
        }

        const loadCounties = async () => {
            try {
                setLoadingGeo(true);
                const response = await getCountiesByCountry(formData.countryId, { page: 0, size: 500 });
                setCounties(response.content || []);
            } catch (err) {
                setError(err.message || "Nu s-au putut încărca județele.");
            } finally {
                setLoadingGeo(false);
            }
        };

        loadCounties();
    }, [open, formData.countryId]);

    useEffect(() => {
        if (!open || !formData.countyId) {
            setCities([]);
            return;
        }

        const loadCities = async () => {
            try {
                setLoadingGeo(true);
                const response = await getCitiesByCounty(formData.countyId, { page: 0, size: 500 });
                setCities(response.content || []);
            } catch (err) {
                setError(err.message || "Nu s-au putut încărca orașele.");
            } finally {
                setLoadingGeo(false);
            }
        };

        loadCities();
    }, [open, formData.countyId]);

    if (!open || !building) return null;

    const handleChange = (e) => {
        const { name, value } = e.target;

        if (name === "countryId") {
            setFormData((prev) => ({
                ...prev,
                countryId: value,
                countyId: "",
                cityId: "",
            }));
        } else if (name === "countyId") {
            setFormData((prev) => ({
                ...prev,
                countyId: value,
                cityId: "",
            }));
        } else {
            setFormData((prev) => ({
                ...prev,
                [name]: value,
            }));
        }

        setFieldErrors((prev) => ({
            ...prev,
            [name]: "",
        }));

        setError("");
    };

    const handleRiskChange = (risk) => {
        setFormData((prev) => {
            const exists = prev.riskIndicators.includes(risk);

            return {
                ...prev,
                riskIndicators: exists
                    ? prev.riskIndicators.filter((item) => item !== risk)
                    : [...prev.riskIndicators, risk],
            };
        });

        setError("");
    };

    const validateForm = () => {
        const errors = {};

        if (!formData.countryId) errors.countryId = "Țara este obligatorie.";
        if (!formData.countyId) errors.countyId = "Județul este obligatoriu.";
        if (!formData.cityId) errors.cityId = "Orașul este obligatoriu.";
        if (!formData.street.trim()) errors.street = "Strada este obligatorie.";
        if (!formData.number.trim()) errors.number = "Numărul este obligatoriu.";
        if (!formData.constructionYear) errors.constructionYear = "Anul construcției este obligatoriu.";
        if (!formData.buildingType) errors.buildingType = "Tipul clădirii este obligatoriu.";
        if (!formData.surfaceArea) errors.surfaceArea = "Suprafața este obligatorie.";
        if (!formData.insuredValue) errors.insuredValue = "Valoarea asigurată este obligatorie.";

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
                cityId: Number(formData.cityId),
                street: formData.street.trim(),
                number: formData.number.trim(),
                constructionYear: Number(formData.constructionYear),
                buildingType: formData.buildingType,
                floors: formData.floors === "" ? 0 : Number(formData.floors),
                surfaceArea: Number(formData.surfaceArea),
                insuredValue: Number(formData.insuredValue),
                riskIndicators: formData.riskIndicators,
            };

            const updated = await updateBuilding(building.id, payload);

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
                setError(err.generalMessage || "Nu s-a putut actualiza clădirea.");
            }
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-full max-w-4xl rounded-2xl bg-white p-6 shadow-lg">
                <div className="mb-6 flex justify-between">
                    <div>
                        <h2 className="text-xl font-semibold">Editează clădire</h2>
                        <p className="text-sm text-slate-500">Actualizează informațiile clădirii</p>
                    </div>
                    <button type="button" onClick={onClose}>✕</button>
                </div>

                <form onSubmit={handleSubmit} className="space-y-4">
                    <div className="grid grid-cols-3 gap-3">
                        <div>
                            <label className="text-sm font-medium">Țară *</label>
                            <select
                                name="countryId"
                                value={formData.countryId}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            >
                                <option value="">Selectează țara</option>
                                {countries.map((country) => (
                                    <option key={country.id} value={country.id}>
                                        {country.name}
                                    </option>
                                ))}
                            </select>
                            {fieldErrors.countryId && <p className="mt-1 text-sm text-red-500">{fieldErrors.countryId}</p>}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Județ *</label>
                            <select
                                name="countyId"
                                value={formData.countyId}
                                onChange={handleChange}
                                disabled={!formData.countryId}
                                className="mt-1 w-full rounded-lg border px-3 py-2 disabled:bg-slate-100"
                            >
                                <option value="">Selectează județul</option>
                                {counties.map((county) => (
                                    <option key={county.id} value={county.id}>
                                        {county.name}
                                    </option>
                                ))}
                            </select>
                            {fieldErrors.countyId && <p className="mt-1 text-sm text-red-500">{fieldErrors.countyId}</p>}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Oraș *</label>
                            <select
                                name="cityId"
                                value={formData.cityId}
                                onChange={handleChange}
                                disabled={!formData.countyId}
                                className="mt-1 w-full rounded-lg border px-3 py-2 disabled:bg-slate-100"
                            >
                                <option value="">Selectează orașul</option>
                                {cities.map((city) => (
                                    <option key={city.id} value={city.id}>
                                        {city.name}
                                    </option>
                                ))}
                            </select>
                            {fieldErrors.cityId && <p className="mt-1 text-sm text-red-500">{fieldErrors.cityId}</p>}
                        </div>
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                        <div>
                            <label className="text-sm font-medium">Stradă *</label>
                            <input
                                name="street"
                                value={formData.street}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.street && <p className="mt-1 text-sm text-red-500">{fieldErrors.street}</p>}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Număr *</label>
                            <input
                                name="number"
                                value={formData.number}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.number && <p className="mt-1 text-sm text-red-500">{fieldErrors.number}</p>}
                        </div>
                    </div>

                    <div className="grid grid-cols-3 gap-3">
                        <div>
                            <label className="text-sm font-medium">An construcție *</label>
                            <input
                                name="constructionYear"
                                value={formData.constructionYear}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.constructionYear && <p className="mt-1 text-sm text-red-500">{fieldErrors.constructionYear}</p>}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Tip clădire *</label>
                            <select
                                name="buildingType"
                                value={formData.buildingType}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            >
                                <option value="">Selectează</option>
                                {BUILDING_TYPE_OPTIONS.map((option) => (
                                    <option key={option.value} value={option.value}>
                                        {option.label}
                                    </option>
                                ))}
                            </select>
                            {fieldErrors.buildingType && <p className="mt-1 text-sm text-red-500">{fieldErrors.buildingType}</p>}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Etaje</label>
                            <input
                                name="floors"
                                value={formData.floors}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.floors && <p className="mt-1 text-sm text-red-500">{fieldErrors.floors}</p>}
                        </div>
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                        <div>
                            <label className="text-sm font-medium">Suprafață *</label>
                            <input
                                name="surfaceArea"
                                value={formData.surfaceArea}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.surfaceArea && <p className="mt-1 text-sm text-red-500">{fieldErrors.surfaceArea}</p>}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Valoare asigurată *</label>
                            <input
                                name="insuredValue"
                                value={formData.insuredValue}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.insuredValue && <p className="mt-1 text-sm text-red-500">{fieldErrors.insuredValue}</p>}
                        </div>
                    </div>

                    <div>
                        <label className="text-sm font-medium">Indicatori de risc</label>
                        <div className="mt-2 flex flex-wrap gap-3">
                            {RISK_OPTIONS.map((risk) => (
                                <label key={risk} className="flex items-center gap-2">
                                    <input
                                        type="checkbox"
                                        checked={formData.riskIndicators.includes(risk)}
                                        onChange={() => handleRiskChange(risk)}
                                    />
                                    <span>{risk}</span>
                                </label>
                            ))}
                        </div>
                    </div>

                    {(loadingGeo || loading) && (
                        <p className="text-sm text-slate-500">Se procesează...</p>
                    )}

                    {error && <p className="text-sm text-red-500">{error}</p>}

                    <div className="flex justify-end gap-3 pt-4">
                        <button type="button" onClick={onClose} className="rounded-lg border px-4 py-2">
                            Anulează
                        </button>
                        <button type="submit" disabled={loading} className="rounded-lg bg-slate-900 px-4 py-2 text-white">
                            {loading ? "Se salvează..." : "Salvează"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default EditBuildingForm;