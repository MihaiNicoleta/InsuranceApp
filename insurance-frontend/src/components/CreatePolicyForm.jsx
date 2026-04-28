import {useEffect, useState} from "react";
import {createDraftPolicy} from "../services/policyService.js";
import {getBuildingsForClient} from "../services/buildingService.js";
import {getBrokers} from "../services/brokerService.js";
import {getCurrencies} from "../services/currencyService.js";

const initialFormData = {
    clientId: "",
    buildingId: "",
    brokerId: "",
    currencyId: "",
    basePremium: "",
    startDate: "",
    endDate: "",
};

const CreatePolicyForm = ({
                              open,
                              onClose,
                              onSuccess,
                              clients = [],
                          }) => {
    const [formData, setFormData] = useState(initialFormData);

    const [buildings, setBuildings] = useState([]);
    const [brokers, setBrokers] = useState([]);
    const [currencies, setCurrencies] = useState([]);

    const [loadingBuildings, setLoadingBuildings] = useState(false);
    const [loadingOptions, setLoadingOptions] = useState(false);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [fieldErrors, setFieldErrors] = useState({});

    useEffect(() => {
        if (!open) return;

        setFormData(initialFormData);
        setBuildings([]);
        setError("");
        setFieldErrors({});
    }, [open]);

    useEffect(() => {
        if (!open) return;

        const loadOptions = async () => {
            try {
                setLoadingOptions(true);
                setError("");

                const [brokersResponse, currenciesResponse] = await Promise.all([
                    getBrokers({page: 0, size: 200}),
                    getCurrencies({page: 0, size: 200}),
                ]);

                const brokerList = (brokersResponse.content || []).filter(
                    (broker) => broker.status === "ACTIVE"
                );

                const currencyList = (currenciesResponse.content || []).filter(
                    (currency) => currency.isActive
                );

                setBrokers(brokerList);
                setCurrencies(currencyList);
            } catch (err) {
                setError(err.message || "Nu s-au putut încărca brokerii și monedele.");
            } finally {
                setLoadingOptions(false);
            }
        };

        loadOptions();
    }, [open]);

    useEffect(() => {
        if (!formData.clientId) {
            setBuildings([]);
            return;
        }

        const loadBuildings = async () => {
            try {
                setLoadingBuildings(true);
                setError("");

                const response = await getBuildingsForClient(formData.clientId, {
                    page: 0,
                    size: 200,
                });

                setBuildings(response.content || []);
            } catch (err) {
                setError(err.generalMessage || err.message || "Nu s-au putut încărca clădirile clientului.");
                setBuildings([]);
            } finally {
                setLoadingBuildings(false);
            }
        };

        loadBuildings();
    }, [formData.clientId]);

    if (!open) return null;

    const handleChange = (e) => {
        const {name, value} = e.target;

        if (name === "clientId") {
            setFormData((prev) => ({
                ...prev,
                clientId: value,
                buildingId: "",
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

    const validateForm = () => {
        const errors = {};

        if (!formData.clientId) {
            errors.clientId = "Clientul este obligatoriu.";
        }

        if (!formData.buildingId) {
            errors.buildingId = "Clădirea este obligatorie.";
        }

        if (!formData.brokerId) {
            errors.brokerId = "Brokerul este obligatoriu.";
        }

        if (!formData.currencyId) {
            errors.currencyId = "Moneda este obligatorie.";
        }

        if (!formData.basePremium) {
            errors.basePremium = "Prima de bază este obligatorie.";
        } else {
            const premium = Number(formData.basePremium);
            if (Number.isNaN(premium) || premium <= 0) {
                errors.basePremium = "Prima de bază trebuie să fie mai mare decât 0.";
            }
        }

        if (!formData.startDate) {
            errors.startDate = "Data de început este obligatorie.";
        }

        if (!formData.endDate) {
            errors.endDate = "Data de sfârșit este obligatorie.";
        }

        if (
            formData.startDate &&
            formData.endDate &&
            new Date(formData.startDate) >= new Date(formData.endDate)
        ) {
            errors.endDate = "Data de sfârșit trebuie să fie după data de început.";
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
                clientId: Number(formData.clientId),
                buildingId: Number(formData.buildingId),
                brokerId: Number(formData.brokerId),
                currencyId: Number(formData.currencyId),
                basePremium: Number(formData.basePremium),
                startDate: formData.startDate,
                endDate: formData.endDate,
            };

            const created = await createDraftPolicy(payload);

            if (onSuccess) {
                onSuccess(created);
            }

            onClose();
        } catch (err) {
            const apiFieldErrors = err.fieldErrors || {};
            setFieldErrors(apiFieldErrors);

            if (Object.keys(apiFieldErrors).length > 0) {
                setError("");
            } else {
                setError(err.generalMessage || "Nu s-a putut crea draftul poliței.");
            }
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-full max-w-3xl rounded-2xl bg-white p-6 shadow-lg">
                <div className="mb-6 flex justify-between">
                    <div>
                        <h2 className="text-xl font-semibold">Creează poliță</h2>
                        <p className="text-sm text-slate-500">
                            Creează un draft de poliță
                        </p>
                    </div>

                    <button type="button" onClick={onClose}>✕</button>
                </div>

                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label className="text-sm font-medium">Client *</label>
                        <select
                            name="clientId"
                            value={formData.clientId}
                            onChange={handleChange}
                            className="mt-1 w-full rounded-lg border px-3 py-2"
                        >
                            <option value="">Selectează clientul</option>
                            {clients.map((client) => (
                                <option key={client.id} value={client.id}>
                                    {client.name}
                                </option>
                            ))}
                        </select>
                        {fieldErrors.clientId && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.clientId}</p>
                        )}
                    </div>

                    <div>
                        <label className="text-sm font-medium">Clădire *</label>
                        <select
                            name="buildingId"
                            value={formData.buildingId}
                            onChange={handleChange}
                            disabled={!formData.clientId || loadingBuildings}
                            className="mt-1 w-full rounded-lg border px-3 py-2 disabled:bg-slate-100"
                        >
                            <option value="">
                                {loadingBuildings ? "Se încarcă..." : "Selectează clădirea"}
                            </option>
                            {buildings.map((building) => (
                                <option key={building.id} value={building.id}>
                                    {building.street} nr. {building.number}, {building.cityName}
                                </option>
                            ))}
                        </select>
                        {fieldErrors.buildingId && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.buildingId}</p>
                        )}
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                        <div>
                            <label className="text-sm font-medium">Broker *</label>
                            <select
                                name="brokerId"
                                value={formData.brokerId}
                                onChange={handleChange}
                                disabled={loadingOptions}
                                className="mt-1 w-full rounded-lg border px-3 py-2 disabled:bg-slate-100"
                            >
                                <option value="">Selectează brokerul</option>
                                {brokers.map((broker) => (
                                    <option key={broker.id} value={broker.id}>
                                        {broker.name} ({broker.brokerCode})
                                    </option>
                                ))}
                            </select>
                            {fieldErrors.brokerId && (
                                <p className="mt-1 text-sm text-red-500">{fieldErrors.brokerId}</p>
                            )}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Monedă *</label>
                            <select
                                name="currencyId"
                                value={formData.currencyId}
                                onChange={handleChange}
                                disabled={loadingOptions}
                                className="mt-1 w-full rounded-lg border px-3 py-2 disabled:bg-slate-100"
                            >
                                <option value="">Selectează moneda</option>
                                {currencies.map((currency) => (
                                    <option key={currency.id} value={currency.id}>
                                        {currency.code} - {currency.name}
                                    </option>
                                ))}
                            </select>
                            {fieldErrors.currencyId && (
                                <p className="mt-1 text-sm text-red-500">{fieldErrors.currencyId}</p>
                            )}
                        </div>
                    </div>

                    <div>
                        <label className="text-sm font-medium">Prima de bază *</label>
                        <input
                            name="basePremium"
                            value={formData.basePremium}
                            onChange={handleChange}
                            className="mt-1 w-full rounded-lg border px-3 py-2"
                            placeholder="Ex: 2500"
                        />
                        {fieldErrors.basePremium && (
                            <p className="mt-1 text-sm text-red-500">{fieldErrors.basePremium}</p>
                        )}
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                        <div>
                            <label className="text-sm font-medium">Data de început *</label>
                            <input
                                type="date"
                                name="startDate"
                                value={formData.startDate}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.startDate && (
                                <p className="mt-1 text-sm text-red-500">{fieldErrors.startDate}</p>
                            )}
                        </div>

                        <div>
                            <label className="text-sm font-medium">Data de sfârșit *</label>
                            <input
                                type="date"
                                name="endDate"
                                value={formData.endDate}
                                onChange={handleChange}
                                className="mt-1 w-full rounded-lg border px-3 py-2"
                            />
                            {fieldErrors.endDate && (
                                <p className="mt-1 text-sm text-red-500">{fieldErrors.endDate}</p>
                            )}
                        </div>
                    </div>

                    {(loadingBuildings || loadingOptions) && (
                        <p className="text-sm text-slate-500">Se încarcă opțiunile...</p>
                    )}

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
                            {loading ? "Se salvează..." : "Creează draft"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CreatePolicyForm;