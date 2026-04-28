import {useEffect, useMemo, useState} from "react";
import {activatePolicy, getPolicies} from "../services/policyService.js";
import {getClients} from "../services/clientService.js";
import CreatePolicyForm from "../components/CreatePolicyForm.jsx";
import CancelPolicyForm from "../components/CancelPolicyForm.jsx";
import PolicyDetailsModal from "../components/PolicyDetailsModal.jsx";

const PAGE_SIZE = 20;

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

const getStatusClass = (status) => {
    if (status === "ACTIVE") return "bg-green-100 text-green-700";
    if (status === "DRAFT") return "bg-amber-100 text-amber-700";
    if (status === "CANCELLED") return "bg-red-100 text-red-700";
    return "bg-slate-100 text-slate-600";
};

const PoliciesPage = () => {
    const [policies, setPolicies] = useState([]);
    const [clients, setClients] = useState([]);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const [page, setPage] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const [selectedClientId, setSelectedClientId] = useState("");
    const [selectedStatus, setSelectedStatus] = useState("");

    const [isCreateOpen, setIsCreateOpen] = useState(false);
    const [isCancelOpen, setIsCancelOpen] = useState(false);
    const [isDetailsOpen, setIsDetailsOpen] = useState(false);

    const [selectedPolicy, setSelectedPolicy] = useState(null);
    const [detailsPolicyId, setDetailsPolicyId] = useState(null);

    const activeCount = useMemo(
        () => policies.filter((policy) => policy.status === "ACTIVE").length,
        [policies]
    );

    const loadClients = async () => {
        try {
            const response = await getClients({page: 0, size: 200});
            setClients(response.content || []);
        } catch (err) {
            console.error(err);
        }
    };

    const loadPolicies = async (requestedPage = page) => {
        try {
            setLoading(true);
            setError("");

            const response = await getPolicies({
                clientId: selectedClientId || undefined,
                status: selectedStatus || undefined,
                page: requestedPage,
                size: PAGE_SIZE,
            });

            setPolicies(response.content || []);
            setTotalElements(response.totalElements || 0);
            setTotalPages(response.totalPages || 0);
        } catch (err) {
            setError(err.generalMessage || err.message || "Nu s-a putut încărca lista de polițe.");
            setPolicies([]);
            setTotalElements(0);
            setTotalPages(0);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadClients();
    }, []);

    useEffect(() => {
        loadPolicies(page);
    }, [page, selectedClientId, selectedStatus]);

    const handleCreateSuccess = async () => {
        setIsCreateOpen(false);
        setPage(0);
        await loadPolicies(0);
    };

    const handleActivate = async (policyId) => {
        try {
            await activatePolicy(policyId);
            await loadPolicies(page);
        } catch (err) {
            alert(err.generalMessage || err.message || "Nu s-a putut activa polița.");
        }
    };

    const handleOpenCancel = (policy) => {
        setSelectedPolicy(policy);
        setIsCancelOpen(true);
    };

    const handleCancelSuccess = async () => {
        setIsCancelOpen(false);
        setSelectedPolicy(null);
        await loadPolicies(page);
    };

    const handleOpenDetails = (policyId) => {
        setDetailsPolicyId(policyId);
        setIsDetailsOpen(true);
    };

    return (
        <div className="space-y-6">
            <div className="flex items-center justify-between">
                <div>
                    <h1 className="text-3xl font-bold tracking-tight text-slate-900">
                        Polițe de asigurare
                    </h1>
                    <p className="text-lg text-slate-500">
                        Gestionează polițele de asigurare
                    </p>
                </div>

                <button
                    type="button"
                    onClick={() => setIsCreateOpen(true)}
                    className="rounded-lg bg-slate-900 px-4 py-2 text-white"
                >
                    + Creează poliță
                </button>
            </div>

            <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
                <div className="mb-6">
                    <h2 className="text-2xl font-semibold text-slate-900">
                        Lista polițelor
                    </h2>
                    <p className="text-slate-500">
                        Total: {totalElements} polițe ({activeCount} active în pagina curentă)
                    </p>
                </div>

                <div className="mb-6 grid grid-cols-2 gap-4">
                    <select
                        value={selectedClientId}
                        onChange={(e) => {
                            setSelectedClientId(e.target.value);
                            setPage(0);
                        }}
                        className="rounded-xl border border-slate-200 px-4 py-3"
                    >
                        <option value="">Toți clienții</option>
                        {clients.map((client) => (
                            <option key={client.id} value={client.id}>
                                {client.name}
                            </option>
                        ))}
                    </select>

                    <select
                        value={selectedStatus}
                        onChange={(e) => {
                            setSelectedStatus(e.target.value);
                            setPage(0);
                        }}
                        className="rounded-xl border border-slate-200 px-4 py-3"
                    >
                        <option value="">Toate statusurile</option>
                        <option value="DRAFT">Draft</option>
                        <option value="ACTIVE">Activă</option>
                        <option value="CANCELLED">Anulată</option>
                        <option value="EXPIRED">Expirată</option>
                    </select>
                </div>

                {error && (
                    <div className="mb-6 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-red-600">
                        {error}
                    </div>
                )}

                {loading ? (
                    <div className="py-12 text-center text-slate-500">
                        Se încarcă polițele...
                    </div>
                ) : policies.length === 0 ? (
                    <div className="py-12 text-center text-slate-500">
                        Nu există polițe pentru filtrul selectat.
                    </div>
                ) : (
                    <div className="rounded-xl">
                        <div
                            className="grid grid-cols-7 border-b border-slate-200 px-6 py-3 text-sm font-semibold text-slate-900">
                            <div>Număr poliță</div>
                            <div>Client ID</div>
                            <div>Clădire ID</div>
                            <div>Perioadă</div>
                            <div>Preț</div>
                            <div>Status</div>
                            <div>Acțiuni</div>
                        </div>

                        <div>
                            {policies.map((policy) => (
                                <div
                                    key={policy.id}
                                    className="grid grid-cols-7 border-b border-slate-200 px-6 py-4 last:border-b-0"
                                >
                                    <div>
                                        <p className="font-semibold text-slate-900">{policy.policyNumber}</p>
                                    </div>

                                    <div>
                                        <p className="text-slate-900">{policy.clientId}</p>
                                    </div>

                                    <div>
                                        <p className="text-slate-900">{policy.buildingId}</p>
                                    </div>

                                    <div>
                                        <p className="text-slate-900">{policy.startDate}</p>
                                        <p className="mt-1 text-sm text-slate-500">
                                            până la {policy.endDate}
                                        </p>
                                    </div>

                                    <div>
                                        <p className="text-slate-900">{policy.finalPremium}</p>
                                        <p className="mt-1 text-sm text-slate-500">
                                            bază: {policy.basePremium}
                                        </p>
                                    </div>

                                    <div>
                                        <span
                                            className={`inline-block rounded-md px-3 py-1 text-sm font-medium ${getStatusClass(policy.status)}`}
                                        >
                                            {formatStatusLabel(policy.status)}
                                        </span>
                                    </div>

                                    <div>
                                        <div className="flex flex-wrap gap-2">
                                            <button
                                                type="button"
                                                onClick={() => handleOpenDetails(policy.id)}
                                                className="rounded-lg border px-3 py-2 text-sm"
                                            >
                                                Detalii
                                            </button>

                                            {policy.status === "DRAFT" && (
                                                <button
                                                    type="button"
                                                    onClick={() => handleActivate(policy.id)}
                                                    className="rounded-lg border px-3 py-2 text-sm"
                                                >
                                                    Activează
                                                </button>
                                            )}

                                            {policy.status === "ACTIVE" && (
                                                <button
                                                    type="button"
                                                    onClick={() => handleOpenCancel(policy)}
                                                    className="rounded-lg border px-3 py-2 text-sm"
                                                >
                                                    Anulează
                                                </button>
                                            )}
                                        </div>
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                )}

                <div className="mt-6 flex items-center justify-between">
                    <p className="text-sm text-slate-500">
                        Pagina {totalPages === 0 ? 0 : page + 1} din {totalPages}
                    </p>

                    <div className="flex gap-3">
                        <button
                            type="button"
                            onClick={() => setPage((prev) => Math.max(prev - 1, 0))}
                            disabled={page === 0 || loading}
                            className="rounded-lg border px-4 py-2 disabled:opacity-50"
                        >
                            Anterioară
                        </button>

                        <button
                            type="button"
                            onClick={() =>
                                setPage((prev) =>
                                    totalPages > 0 ? Math.min(prev + 1, totalPages - 1) : prev
                                )
                            }
                            disabled={loading || totalPages === 0 || page >= totalPages - 1}
                            className="rounded-lg border px-4 py-2 disabled:opacity-50"
                        >
                            Următoare
                        </button>
                    </div>
                </div>
            </section>

            <CreatePolicyForm
                open={isCreateOpen}
                onClose={() => setIsCreateOpen(false)}
                onSuccess={handleCreateSuccess}
                clients={clients}
            />

            <CancelPolicyForm
                open={isCancelOpen}
                onClose={() => {
                    setIsCancelOpen(false);
                    setSelectedPolicy(null);
                }}
                policy={selectedPolicy}
                onSuccess={handleCancelSuccess}
            />

            <PolicyDetailsModal
                open={isDetailsOpen}
                onClose={() => {
                    setIsDetailsOpen(false);
                    setDetailsPolicyId(null);
                }}
                policyId={detailsPolicyId}
            />
        </div>
    );
};

export default PoliciesPage;