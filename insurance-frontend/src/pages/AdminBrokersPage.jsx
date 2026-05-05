import { useEffect, useMemo, useState } from "react";
import { Mail, Phone } from "lucide-react";
import {
    activateAdminBroker,
    createAdminBroker,
    deactivateAdminBroker,
    getAdminBrokers,
} from "../services/adminBrokerService.js";
import CreateBrokerModal from "../components/CreateBrokerModal.jsx";

const PAGE_SIZE = 20;

const AdminBrokersPage = () => {
    const [brokers, setBrokers] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [isCreateOpen, setIsCreateOpen] = useState(false);

    const loadBrokers = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await getAdminBrokers({
                page: 0,
                size: PAGE_SIZE,
            });

            setBrokers(response.content || []);
        } catch (err) {
            setError(err.message || "Nu s-au putut încărca brokerii.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadBrokers();
    }, []);

    const stats = useMemo(() => {
        const total = brokers.length;
        const active = brokers.filter((b) => b.status === "ACTIVE").length;
        const inactive = brokers.filter((b) => b.status === "INACTIVE").length;

        return { total, active, inactive };
    }, [brokers]);

    const handleCreateBroker = async (data) => {
        try {
            setLoading(true);
            setError("");

            await createAdminBroker(data);
            setIsCreateOpen(false);
            await loadBrokers();
        } catch (err) {
            setError(err.message || "Nu s-a putut crea brokerul.");
        } finally {
            setLoading(false);
        }
    };

    const handleToggleBroker = async (broker) => {
        try {
            setLoading(true);
            setError("");

            if (broker.status === "ACTIVE") {
                await deactivateAdminBroker(broker.id);
            } else {
                await activateAdminBroker(broker.id);
            }

            await loadBrokers();
        } catch (err) {
            setError(err.message || "Nu s-a putut schimba statusul brokerului.");
        } finally {
            setLoading(false);
        }
    };

    const formatStatus = (status) => {
        if (status === "ACTIVE") return "Activ";
        if (status === "INACTIVE") return "Inactiv";
        return status || "-";
    };

    const statusClass = (status) => {
        if (status === "ACTIVE") {
            return "bg-green-100 text-green-700";
        }

        return "bg-slate-100 text-slate-600";
    };

    return (
        <div className="space-y-8">
            <div className="flex items-start justify-between gap-4">
                <div>
                    <h1 className="text-4xl font-bold tracking-tight text-slate-900">
                        Gestionare brokeri
                    </h1>
                    <p className="mt-2 text-lg text-slate-600">
                        Administrează brokerii și statusul lor
                    </p>
                </div>

                <button
                    type="button"
                    onClick={() => setIsCreateOpen(true)}
                    className="flex items-center gap-3 rounded-2xl bg-slate-950 px-6 py-4 text-base font-semibold text-white"
                >
                    + Adaugă broker
                </button>
            </div>

            {error && (
                <div className="rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-red-600">
                    {error}
                </div>
            )}

            <div className="grid gap-6 md:grid-cols-3">
                <div className="rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
                    <p className="text-lg font-semibold text-slate-900">Total brokeri</p>
                    <p className="mt-10 text-4xl text-slate-900">{stats.total}</p>
                </div>

                <div className="rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
                    <p className="text-lg font-semibold text-slate-900">Brokeri activi</p>
                    <p className="mt-10 text-4xl text-green-600">{stats.active}</p>
                </div>

                <div className="rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
                    <p className="text-lg font-semibold text-slate-900">Brokeri inactivi</p>
                    <p className="mt-10 text-4xl text-slate-400">{stats.inactive}</p>
                </div>
            </div>

            <section className="rounded-3xl border border-slate-200 bg-white p-8 shadow-sm">
                <div className="mb-8">
                    <h2 className="text-2xl font-semibold text-slate-900">
                        Lista brokerilor
                    </h2>
                    <p className="mt-2 text-lg text-slate-500">
                        Gestionează statusul și informațiile brokerilor
                    </p>
                </div>

                {loading ? (
                    <div className="py-12 text-center text-slate-500">
                        Se încarcă brokerii...
                    </div>
                ) : brokers.length === 0 ? (
                    <div className="py-12 text-center text-slate-500">
                        Nu există brokeri.
                    </div>
                ) : (
                    <table className="w-full border-collapse">
                        <thead>
                        <tr className="border-b text-left">
                            <th className="px-3 py-4 text-lg font-semibold">Broker</th>
                            <th className="px-3 py-4 text-lg font-semibold">Contact</th>
                            <th className="px-3 py-4 text-lg font-semibold">Licență</th>
                            <th className="px-3 py-4 text-lg font-semibold">Comision</th>
                            <th className="px-3 py-4 text-lg font-semibold">Status</th>
                            <th className="px-3 py-4 text-lg font-semibold">Activ</th>
                        </tr>
                        </thead>

                        <tbody>
                        {brokers.map((broker) => (
                            <tr key={broker.id} className="border-b last:border-b-0">
                                <td className="px-3 py-5">
                                    <p className="text-lg font-semibold text-slate-900">
                                        {broker.name}
                                    </p>
                                    <p className="mt-1 text-sm text-slate-500">
                                        Membru din {broker.createdAt ? new Date(broker.createdAt).toLocaleDateString("ro-RO") : "-"}
                                    </p>
                                </td>

                                <td className="px-3 py-5">
                                    <div className="space-y-2">
                                        <p className="flex items-center gap-2 text-lg text-slate-900">
                                            <Mail size={16} className="text-slate-400" />
                                            {broker.email}
                                        </p>
                                        <p className="flex items-center gap-2 text-lg text-slate-900">
                                            <Phone size={16} className="text-slate-400" />
                                            {broker.phone}
                                        </p>
                                    </div>
                                </td>

                                <td className="px-3 py-5">
                                    <span className="rounded-xl border border-slate-200 px-4 py-2 text-sm font-semibold">
                                        {broker.brokerCode}
                                    </span>
                                </td>

                                <td className="px-3 py-5 text-lg">
                                    {broker.commissionPercentage ?? 0}%
                                </td>

                                <td className="px-3 py-5">
                                    <span className={`rounded-xl px-4 py-2 text-sm font-semibold ${statusClass(broker.status)}`}>
                                        {formatStatus(broker.status)}
                                    </span>
                                </td>

                                <td className="px-3 py-5">
                                    <button
                                        type="button"
                                        onClick={() => handleToggleBroker(broker)}
                                        className={`flex h-8 w-14 items-center rounded-full p-1 transition ${
                                            broker.status === "ACTIVE"
                                                ? "bg-slate-950"
                                                : "bg-slate-300"
                                        }`}
                                    >
                                        <span
                                            className={`h-6 w-6 rounded-full bg-white transition ${
                                                broker.status === "ACTIVE"
                                                    ? "translate-x-6"
                                                    : "translate-x-0"
                                            }`}
                                        />
                                    </button>
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </section>

            <CreateBrokerModal
                open={isCreateOpen}
                onClose={() => setIsCreateOpen(false)}
                onSubmit={handleCreateBroker}
            />
        </div>
    );
};

export default AdminBrokersPage;