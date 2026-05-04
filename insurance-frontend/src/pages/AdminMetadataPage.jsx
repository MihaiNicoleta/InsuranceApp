import {useEffect, useState} from "react";
import {
    createCurrency,
    createFee,
    createRiskFactor,
    getCurrencies,
    getFees,
    getRiskFactors,
} from "../services/adminMetadataService.js";

import CreateCurrencyModal from "../components/CreateCurrencyModal.jsx";
import CreateFeeModal from "../components/CreateFeeModal.jsx";
import CreateRiskFactorModal from "../components/CreateRiskFactorModal.jsx";

const AdminMetadataPage = () => {
    const [activeTab, setActiveTab] = useState("currencies");

    const [currencies, setCurrencies] = useState([]);
    const [fees, setFees] = useState([]);
    const [riskFactors, setRiskFactors] = useState([]);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const [isCurrencyOpen, setIsCurrencyOpen] = useState(false);
    const [isFeeOpen, setIsFeeOpen] = useState(false);
    const [isRiskOpen, setIsRiskOpen] = useState(false);

    const getCurrencySymbol = (code) => {
        switch (code) {
            case "RON":
                return "lei";
            case "EUR":
                return "€";
            case "USD":
                return "$";
            case "GBP":
                return "£";
            default:
                return "-";
        }
    };

    const loadData = async () => {
        try {
            setLoading(true);
            setError("");

            const [currenciesRes, feesRes, riskRes] = await Promise.all([
                getCurrencies(),
                getFees(),
                getRiskFactors(),
            ]);

            setCurrencies(currenciesRes.content || []);
            setFees(feesRes.content || []);
            setRiskFactors(riskRes.content || []);
        } catch (err) {
            setError(err.message || "Nu s-au putut încărca datele.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadData();
    }, []);

    const handleCreateCurrency = async (data) => {
        try {
            setLoading(true);
            setError("");

            await createCurrency(data);
            setIsCurrencyOpen(false);
            await loadData();
        } catch (err) {
            setError(err.message || "Nu s-a putut crea moneda.");
        } finally {
            setLoading(false);
        }
    };

    const handleCreateFee = async (data) => {
        try {
            setLoading(true);
            setError("");

            await createFee(data);
            setIsFeeOpen(false);
            await loadData();
        } catch (err) {
            setError(err.message || "Nu s-a putut crea taxa.");
        } finally {
            setLoading(false);
        }
    };

    const handleCreateRiskFactor = async (data) => {
        try {
            setLoading(true);
            setError("");

            await createRiskFactor(data);
            setIsRiskOpen(false);
            await loadData();
        } catch (err) {
            setError(err.message || "Nu s-a putut crea factorul de risc.");
        } finally {
            setLoading(false);
        }
    };

    const tabClass = (tab) =>
        `rounded-2xl px-4 py-2 text-base font-semibold transition ${
            activeTab === tab
                ? "bg-white text-slate-950 shadow-sm"
                : "text-slate-900 hover:bg-white/60"
        }`;

    return (
        <div className="space-y-8">
            <div>
                <h1 className="text-4xl font-bold tracking-tight text-slate-900">
                    Administrare Metadata
                </h1>
                <p className="mt-2 text-lg text-slate-600">
                    Gestionează monede, taxe și factori de risc
                </p>
            </div>

            <div className="inline-flex rounded-2xl bg-slate-200 p-1">
                <button type="button" onClick={() => setActiveTab("currencies")} className={tabClass("currencies")}>
                    Monede
                </button>
                <button type="button" onClick={() => setActiveTab("fees")} className={tabClass("fees")}>
                    Taxe & Comisioane
                </button>
                <button type="button" onClick={() => setActiveTab("risk")} className={tabClass("risk")}>
                    Factori de risc
                </button>
            </div>

            {error && (
                <div className="rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-red-600">
                    {error}
                </div>
            )}

            {loading ? (
                <div className="py-12 text-center text-lg text-slate-500">
                    Se încarcă...
                </div>
            ) : (
                <>
                    {activeTab === "currencies" && (
                        <section className="rounded-3xl border border-slate-200 bg-white p-8 shadow-sm">
                            <div className="mb-8 flex items-start justify-between">
                                <div>
                                    <h2 className="text-2xl font-semibold text-slate-900">Monede</h2>
                                    <p className="mt-1 text-lg text-slate-500">
                                        Gestionează cursurile de schimb
                                    </p>
                                </div>

                                <button
                                    type="button"
                                    onClick={() => setIsCurrencyOpen(true)}
                                    className="rounded-2xl bg-slate-950 px-6 py-4 text-base font-semibold text-white"
                                >
                                    + Adaugă monedă
                                </button>
                            </div>

                            <table className="w-full border-collapse">
                                <thead>
                                <tr className="border-b text-left">
                                    <th className="px-3 py-4 text-lg font-semibold">Cod</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Nume</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Simbol</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Curs de schimb</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Activ</th>
                                </tr>
                                </thead>

                                <tbody>
                                {currencies.map((currency) => (
                                    <tr key={currency.id} className="border-b last:border-b-0">
                                        <td className="px-3 py-5 text-lg font-semibold">{currency.code}</td>
                                        <td className="px-3 py-5 text-lg">{currency.name}</td>
                                        <td className="px-3 py-5 text-lg">{getCurrencySymbol(currency.code)}</td>
                                        <td className="px-3 py-5 text-lg">{currency.exchangeRateToBase}</td>
                                        <td className="px-3 py-5 text-lg">
                                            {currency.isActive ? "Da" : "Nu"}
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </section>
                    )}

                    {activeTab === "fees" && (
                        <section className="rounded-3xl border border-slate-200 bg-white p-8 shadow-sm">
                            <div className="mb-8 flex items-start justify-between">
                                <div>
                                    <h2 className="text-2xl font-semibold text-slate-900">
                                        Taxe & Comisioane
                                    </h2>
                                    <p className="mt-1 text-lg text-slate-500">
                                        Gestionează configurațiile de comision
                                    </p>
                                </div>

                                <button
                                    type="button"
                                    onClick={() => setIsFeeOpen(true)}
                                    className="rounded-2xl bg-slate-950 px-6 py-4 text-base font-semibold text-white"
                                >
                                    + Adaugă taxă
                                </button>
                            </div>

                            <table className="w-full border-collapse">
                                <thead>
                                <tr className="border-b text-left">
                                    <th className="px-3 py-4 text-lg font-semibold">Nume</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Procent</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Activ</th>
                                </tr>
                                </thead>

                                <tbody>
                                {fees.map((fee) => (
                                    <tr key={fee.id} className="border-b last:border-b-0">
                                        <td className="px-3 py-5 text-lg">
                                            {fee.name || fee.feeType || "-"}
                                        </td>
                                        <td className="px-3 py-5 text-lg">
                                            {fee.percentage ?? fee.value ?? "-"}
                                        </td>
                                        <td className="px-3 py-5 text-lg">
                                            {(fee.isActive ?? fee.active) ? "Da" : "Nu"}
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </section>
                    )}

                    {activeTab === "risk" && (
                        <section className="rounded-3xl border border-slate-200 bg-white p-8 shadow-sm">
                            <div className="mb-8 flex items-start justify-between">
                                <div>
                                    <h2 className="text-2xl font-semibold text-slate-900">
                                        Factori de risc
                                    </h2>
                                    <p className="mt-1 text-lg text-slate-500">
                                        Gestionează factorii de risc pentru clădiri
                                    </p>
                                </div>

                                <button
                                    type="button"
                                    onClick={() => setIsRiskOpen(true)}
                                    className="rounded-2xl bg-slate-950 px-6 py-4 text-base font-semibold text-white"
                                >
                                    + Adaugă factor
                                </button>
                            </div>

                            <table className="w-full border-collapse">
                                <thead>
                                <tr className="border-b text-left">
                                    <th className="px-3 py-4 text-lg font-semibold">Cod</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Nume</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Factor</th>
                                    <th className="px-3 py-4 text-lg font-semibold">Activ</th>
                                </tr>
                                </thead>
                                <tbody>
                                {riskFactors.map((risk) => (
                                    <tr key={risk.id} className="border-b last:border-b-0">
                                        <td className="px-3 py-5 text-lg">
                                            {risk.level || "-"}
                                        </td>

                                        <td className="px-3 py-5 text-lg">
                                            {risk.referenceId ?? "-"}
                                        </td>

                                        <td className="px-3 py-5 text-lg">
                                            {risk.buildingType || "-"}
                                        </td>

                                        <td className="px-3 py-5 text-lg">
                                            {risk.adjustmentPercentage ?? "-"}%
                                        </td>

                                        <td className="px-3 py-5 text-lg">
                                            {(risk.isActive ?? risk.active) ? "Da" : "Nu"}
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </section>
                    )}
                </>
            )}

            <CreateCurrencyModal
                open={isCurrencyOpen}
                onClose={() => setIsCurrencyOpen(false)}
                onSubmit={handleCreateCurrency}
            />

            <CreateFeeModal
                open={isFeeOpen}
                onClose={() => setIsFeeOpen(false)}
                onSubmit={handleCreateFee}
            />

            <CreateRiskFactorModal
                open={isRiskOpen}
                onClose={() => setIsRiskOpen(false)}
                onSubmit={handleCreateRiskFactor}
            />
        </div>
    );
};

export default AdminMetadataPage;