import { useEffect, useState } from "react";
import { getPolicyById } from "../services/policyService.js";

const formatStatusLabel = (status) => {
    switch (status) {
        case "DRAFT":
            return "Draft";
        case "ACTIVE":
            return "Activă";
        case "CANCELLED":
            return "Anulată";
        case "EXPIRED":
            return "Expirată";
        default:
            return status || "-";
    }
};

const PolicyDetailsModal = ({ open, onClose, policyId }) => {
    const [details, setDetails] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    useEffect(() => {
        if (!open || !policyId) return;

        const loadDetails = async () => {
            try {
                setLoading(true);
                setError("");

                const response = await getPolicyById(policyId);
                setDetails(response);
            } catch (err) {
                setError(err.generalMessage || err.message || "Nu s-au putut încărca detaliile poliței.");
                setDetails(null);
            } finally {
                setLoading(false);
            }
        };

        loadDetails();
    }, [open, policyId]);

    if (!open || !policyId) return null;

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-full max-w-4xl rounded-2xl bg-white p-6 shadow-lg">
                <div className="mb-6 flex justify-between">
                    <div>
                        <h2 className="text-xl font-semibold">Detalii poliță</h2>
                        <p className="text-sm text-slate-500">
                            Informații complete despre poliță
                        </p>
                    </div>

                    <button type="button" onClick={onClose}>✕</button>
                </div>

                {loading ? (
                    <div className="py-10 text-center text-slate-500">
                        Se încarcă detaliile...
                    </div>
                ) : error ? (
                    <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-red-600">
                        {error}
                    </div>
                ) : !details ? (
                    <div className="py-10 text-center text-slate-500">
                        Nu există detalii disponibile.
                    </div>
                ) : (
                    <div className="space-y-6">
                        <div className="grid grid-cols-3 gap-4">
                            <div className="rounded-xl border p-4">
                                <p className="text-sm text-slate-500">Număr poliță</p>
                                <p className="mt-1 font-semibold text-slate-900">{details.policyNumber}</p>
                            </div>

                            <div className="rounded-xl border p-4">
                                <p className="text-sm text-slate-500">Status</p>
                                <p className="mt-1 font-semibold text-slate-900">
                                    {formatStatusLabel(details.status)}
                                </p>
                            </div>

                            <div className="rounded-xl border p-4">
                                <p className="text-sm text-slate-500">Monedă</p>
                                <p className="mt-1 font-semibold text-slate-900">{details.currencyCode}</p>
                            </div>
                        </div>

                        <div className="grid grid-cols-2 gap-4">
                            <div className="rounded-xl border p-4">
                                <h3 className="font-semibold text-slate-900">Client</h3>
                                <p className="mt-2 text-slate-700">{details.clientName}</p>
                                <p className="text-sm text-slate-500">ID client: {details.clientId}</p>
                            </div>

                            <div className="rounded-xl border p-4">
                                <h3 className="font-semibold text-slate-900">Broker</h3>
                                <p className="mt-2 text-slate-700">{details.brokerName}</p>
                                <p className="text-sm text-slate-500">
                                    Cod broker: {details.brokerCode}
                                </p>
                            </div>
                        </div>

                        <div className="rounded-xl border p-4">
                            <h3 className="font-semibold text-slate-900">Clădire asigurată</h3>
                            <p className="mt-2 text-slate-700">
                                {details.street} nr. {details.number}
                            </p>
                            <p className="text-sm text-slate-500">
                                {details.cityName}, {details.countyName}, {details.countryName}
                            </p>
                            <p className="mt-1 text-sm text-slate-500">
                                Tip: {details.buildingType}
                            </p>
                        </div>

                        <div className="grid grid-cols-2 gap-4">
                            <div className="rounded-xl border p-4">
                                <p className="text-sm text-slate-500">Prima de bază</p>
                                <p className="mt-1 font-semibold text-slate-900">{details.basePremium}</p>
                            </div>

                            <div className="rounded-xl border p-4">
                                <p className="text-sm text-slate-500">Prima finală</p>
                                <p className="mt-1 font-semibold text-slate-900">{details.finalPremium}</p>
                            </div>
                        </div>

                        <div className="grid grid-cols-2 gap-4">
                            <div className="rounded-xl border p-4">
                                <p className="text-sm text-slate-500">Data început</p>
                                <p className="mt-1 font-semibold text-slate-900">{details.startDate}</p>
                            </div>

                            <div className="rounded-xl border p-4">
                                <p className="text-sm text-slate-500">Data sfârșit</p>
                                <p className="mt-1 font-semibold text-slate-900">{details.endDate}</p>
                            </div>
                        </div>

                        {details.cancellationReason && (
                            <div className="rounded-xl border border-red-200 bg-red-50 p-4">
                                <h3 className="font-semibold text-red-700">Anulare</h3>
                                <p className="mt-2 text-red-700">
                                    Motiv: {details.cancellationReason}
                                </p>
                                {details.cancellationDate && (
                                    <p className="text-sm text-red-600">
                                        Data anulării: {details.cancellationDate}
                                    </p>
                                )}
                            </div>
                        )}

                        <div className="rounded-xl border p-4">
                            <h3 className="font-semibold text-slate-900">Ajustări aplicate</h3>

                            {details.appliedAdjustments?.length ? (
                                <div className="mt-3 space-y-2">
                                    {details.appliedAdjustments.map((adj, index) => (
                                        <div
                                            key={`${adj.code}-${index}`}
                                            className="flex items-center justify-between rounded-lg bg-slate-50 px-3 py-2"
                                        >
                                            <div>
                                                <p className="font-medium text-slate-900">{adj.source}</p>
                                                <p className="text-sm text-slate-500">{adj.code}</p>
                                            </div>
                                            <p className="font-semibold text-slate-900">
                                                {adj.percentage}%
                                            </p>
                                        </div>
                                    ))}
                                </div>
                            ) : (
                                <p className="mt-2 text-sm text-slate-500">
                                    Nu există ajustări aplicate.
                                </p>
                            )}
                        </div>

                        <div className="flex justify-end pt-2">
                            <button
                                type="button"
                                onClick={onClose}
                                className="rounded-lg border px-4 py-2"
                            >
                                Închide
                            </button>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
};

export default PolicyDetailsModal;