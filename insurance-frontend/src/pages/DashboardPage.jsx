import { useEffect, useMemo, useState } from "react";
import { getDashboard } from "../services/dashboardService.js";

const formatCurrency = (value) => {
    if (value === null || value === undefined) return "0 lei";

    return (
        new Intl.NumberFormat("ro-RO", {
            minimumFractionDigits: 0,
            maximumFractionDigits: 2,
        }).format(value) + " lei"
    );
};

const formatPolicyStatus = (status) => {
    switch (status) {
        case "ACTIVE":
            return "Activă";
        case "EXPIRED":
            return "Expirată";
        case "DRAFT":
            return "Draft";
        case "CANCELLED":
            return "Anulată";
        default:
            return status || "-";
    }
};

const getStatusClass = (status) => {
    if (status === "Activă") {
        return "bg-green-100 text-green-700";
    }

    if (status === "Expirată") {
        return "bg-amber-100 text-amber-700";
    }

    if (status === "Anulată") {
        return "bg-red-100 text-red-700";
    }

    return "bg-slate-100 text-slate-600";
};

const DashboardPage = () => {
    const [dashboard, setDashboard] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        const loadDashboard = async () => {
            try {
                setLoading(true);
                setError("");

                const response = await getDashboard();
                setDashboard(response);
            } catch (err) {
                setError(
                    err.generalMessage ||
                    err.message ||
                    "Nu s-au putut încărca datele dashboard-ului."
                );
            } finally {
                setLoading(false);
            }
        };

        loadDashboard();
    }, []);

    const brokerName = useMemo(() => {
        const firstName = localStorage.getItem("firstName") || "";
        const lastName = localStorage.getItem("lastName") || "";
        return `${firstName} ${lastName}`.trim() || "Broker";
    }, []);

    const stats = useMemo(() => {
        if (!dashboard) return [];

        return [
            {
                title: "Clienți activi",
                value: dashboard.activeClients ?? 0,
                subtitle: "Total clienți gestionați",
            },
            {
                title: "Clădiri asigurate",
                value: dashboard.insuredBuildings ?? 0,
                subtitle: "Obiecte de asigurare",
            },
            {
                title: "Polițe active",
                value: dashboard.activePolicies ?? 0,
                subtitle: `Din ${dashboard.totalPolicies ?? 0} total`,
            },
            {
                title: "Prime anuale",
                value: formatCurrency(dashboard.annualPremiums),
                subtitle: "Polițe active",
            },
        ];
    }, [dashboard]);

    const recentPolicies = dashboard?.recentPolicies || [];
    const newClients = dashboard?.newClients || [];

    if (loading) {
        return (
            <div className="py-12 text-center text-lg text-slate-500">
                Se încarcă dashboard-ul...
            </div>
        );
    }

    if (error) {
        return (
            <div className="rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-red-600">
                {error}
            </div>
        );
    }

    return (
        <div className="space-y-8">
            <div>
                <h1 className="text-4xl font-bold tracking-tight text-slate-900">
                    Bine ai venit, {brokerName}!
                </h1>
                <p className="mt-2 text-lg text-slate-600">
                    Iată o privire de ansamblu asupra activității tale
                </p>
            </div>

            <div className="grid gap-6 md:grid-cols-2 xl:grid-cols-4">
                {stats.map((item) => (
                    <div
                        key={item.title}
                        className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
                    >
                        <p className="text-base font-semibold text-slate-900">
                            {item.title}
                        </p>
                        <p className="mt-8 text-4xl font-semibold text-slate-900">
                            {item.value}
                        </p>
                        <p className="mt-2 text-sm text-slate-500">
                            {item.subtitle}
                        </p>
                    </div>
                ))}
            </div>

            <div className="grid gap-6 xl:grid-cols-2">
                <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
                    <div className="mb-6">
                        <h2 className="text-2xl font-semibold text-slate-900">
                            Polițe recente
                        </h2>
                        <p className="mt-1 text-slate-500">
                            Ultimele 5 polițe create
                        </p>
                    </div>

                    <div className="space-y-5">
                        {recentPolicies.length === 0 ? (
                            <div className="py-8 text-center text-slate-500">
                                Nu există polițe.
                            </div>
                        ) : (
                            recentPolicies.map((policy, index) => {
                                const formattedStatus = formatPolicyStatus(policy.status);

                                return (
                                    <div key={policy.id}>
                                        <div className="flex items-start justify-between gap-4">
                                            <div>
                                                <p className="text-2xl font-semibold text-slate-900">
                                                    {policy.number || "-"}
                                                </p>
                                                <p className="mt-1 text-lg text-slate-600">
                                                    {policy.client || "-"}
                                                </p>
                                            </div>

                                            <div className="text-right">
                                                <p className="text-2xl font-semibold text-slate-900">
                                                    {formatCurrency(policy.amount)}
                                                </p>
                                                <span
                                                    className={`mt-2 inline-block rounded-md px-3 py-1 text-sm font-medium ${getStatusClass(formattedStatus)}`}
                                                >
                                                    {formattedStatus}
                                                </span>
                                            </div>
                                        </div>

                                        {index !== recentPolicies.length - 1 && (
                                            <div className="mt-5 border-b border-slate-200" />
                                        )}
                                    </div>
                                );
                            })
                        )}
                    </div>
                </section>

                <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
                    <div className="mb-6">
                        <h2 className="text-2xl font-semibold text-slate-900">
                            Clienți noi
                        </h2>
                        <p className="mt-1 text-slate-500">
                            Ultimii clienți adăugați
                        </p>
                    </div>

                    <div className="space-y-5">
                        {newClients.length === 0 ? (
                            <div className="py-8 text-center text-slate-500">
                                Nu există clienți.
                            </div>
                        ) : (
                            newClients.map((client, index) => (
                                <div key={client.id}>
                                    <div className="flex items-start justify-between gap-4">
                                        <div>
                                            <p className="text-2xl font-semibold text-slate-900">
                                                {client.name || "-"}
                                            </p>
                                            <p className="mt-1 text-lg text-slate-600">
                                                {client.location || "-"}
                                            </p>
                                        </div>
                                    </div>

                                    {index !== newClients.length - 1 && (
                                        <div className="mt-5 border-b border-slate-200" />
                                    )}
                                </div>
                            ))
                        )}
                    </div>
                </section>
            </div>
        </div>
    );
};

export default DashboardPage;