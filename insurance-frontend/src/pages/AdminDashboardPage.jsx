import {useEffect, useMemo, useState} from "react";
import {getAdminDashboard} from "../services/adminDashboardService";

const AdminDashboardPage = () => {
        const [data, setData] = useState(null);
        const [loading, setLoading] = useState(true);
        const [error, setError] = useState("");

        useEffect(() => {
            const load = async () => {
                try {
                    setLoading(true);
                    setError("");
                    const res = await getAdminDashboard();
                    console.log(res)
                    setData(res);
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

            load();
        }, []);

        const adminName = useMemo(() => {
            const firstName = localStorage.getItem("firstName") || "";
            const lastName = localStorage.getItem("lastName") || "";
            return `${firstName} ${lastName}`.trim() || "Admin";
        }, []);

        const stats = useMemo(() => {
            if (!data) return [];

            return [
                {
                    title: "Brokeri activi",
                    value: data.activeBrokers ?? 0,
                    subtitle: `Din ${data.totalBrokers} total`,
                },
                {
                    title: "Polite active",
                    value: data.activePolicies ?? 0,
                    subtitle: `Din ${data.totalPolicies ?? 0} total`,
                },
                {
                    title: "Prime anuale totale",
                    value: data.totalPremiums ?? 0,
                    subtitle: "Polite active",
                },
                {
                    title: "Acoperire toatala",
                    value: data.totalInsuredValue ?? 0,
                    subtitle: "Valoare asigurata",
                }
            ]
        }, [data]);

        const topBrokers = data?.topBrokers || [];
        const countries = data?.countryDistribution || [];
        if (loading) {
            return (
                <div className="py-12 text-center text-lg text-slate-500">
                    Se incarca dashboard-ul...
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
        if (!data) return <div>Loading...</div>;

        return (
            <div className="space-y-8">
                <div>
                    <h1 className="text-4xl font-bolt tracking-tight text-slate-900">
                        Bine ai venit, {adminName}!
                    </h1>
                    <p className="mt-2 text-lg text-slate-600">
                        Panou de administrare - statistici generale
                    </p>

                </div>
                <div className="grid gap-6 md:grid-cols-2 xl:grid-cols-4">
                    {stats.map((item) => (
                            <div key={item.title}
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
                        )
                    )

                    }
                </div>
                <div className="grid gap-6 md:grid-cols-1 xl:grid-cols-2">
                    <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
                        <div className="mb-6">
                            <h2 className="text-2xl font-semibold text-slate-900">
                                Performanta brokeri
                            </h2>
                            <p className="mt-1 text-slate-500">
                                Top brokeri dupa prime anuale
                            </p>
                        </div>
                        <div className="space-y-5">
                            {
                                topBrokers.length === 0 ? (
                                    <div className="py-8 text-center text-slate-500">
                                        Nu exista brokeri.
                                    </div>
                                ) : (
                                    topBrokers.map((broker, index) => {
                                        return (
                                            <div className="flex items-start justify-between gap-4" key={broker.brokerName}>
                                                <div>
                                                    <p className="text-2xl font-semibold text-slate-900">
                                                        {broker.brokerName || "-"}
                                                    </p>
                                                    <p className="mt-1 text-lg text-slate-600">
                                                        {broker.activePolicies || "-"}
                                                    </p>
                                                </div>
                                                <div>
                                                    <p className="text-2xl font-semibold text-slate-900">
                                                        {broker.totalPremium || "-"} lei
                                                    </p>
                                                </div>
                                            </div>);
                                    })
                                )
                            }
                        </div>

                    </section>
                    <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
                        <div className="mb-6">
                            <h2 className="text-2xl font-semibold text-slate-900">
                                Distributie pe tari
                            </h2>
                            <p className="mt-1 text-slate-500">
                                Statistici cladiri asigurate
                            </p>
                        </div>
                        <div>
                            {
                                countries.length === 0 ? (
                                    <div>
                                        Nu exista cladiri asigurate.
                                    </div>
                                ) : (
                                    countries.map((country) => (
                                        <div key={country.country} className="space-y-1">
                                            <div className="flex justify-between items-start">
                                                <div>
                                                    <p className="text-lg font-semibold text-slate-900">
                                                        {country.country}
                                                    </p>
                                                    <p className="text-sm text-slate-500">
                                                        {country.buildings} clădiri
                                                    </p>
                                                </div>

                                                <div className="text-right">
                                                    <p className="text-lg font-semibold text-slate-900">
                                                        {country.totalValue} lei
                                                    </p>
                                                    <p className="text-sm text-slate-500">
                                                        Valoare totală
                                                    </p>
                                                </div>
                                            </div>

                                            <div className="border-b border-slate-200 mt-4"/>
                                        </div>
                                    ))
                                )
                            }

                        </div>
                    </section>
                </div>

            </div>
        );
    }
;

export default AdminDashboardPage;