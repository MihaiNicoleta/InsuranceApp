import { useEffect, useState } from "react";
import { getClients } from "../services/clientService.js";
import { getBuildingsForClient } from "../services/buildingService.js";
import BuildingForm from "../components/BuildingForm.jsx";
import EditBuildingForm from "../components/EditBuildingForm.jsx";

const PAGE_SIZE = 20;

const formatBuildingType = (type) => {
    switch (type) {
        case "HOUSE":
            return "Casă";
        case "APARTMENT_BUILDING":
            return "Bloc";
        case "COMMERCIAL":
            return "Clădire comercială";
        case "INDUSTRIAL":
            return "Clădire industrială";
        default:
            return type || "-";
    }
};

const BuildingsPage = () => {
    const [clients, setClients] = useState([]);
    const [selectedClientId, setSelectedClientId] = useState("");

    const [buildings, setBuildings] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const [page, setPage] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const [isCreateOpen, setIsCreateOpen] = useState(false);
    const [isEditOpen, setIsEditOpen] = useState(false);
    const [selectedBuilding, setSelectedBuilding] = useState(null);

    const loadClients = async () => {
        try {
            const response = await getClients({ page: 0, size: 100 });
            setClients(response.content || []);
        } catch (err) {
            console.error(err);
        }
    };

    const loadBuildings = async (clientId, requestedPage = 0) => {
        if (!clientId) {
            setBuildings([]);
            setTotalElements(0);
            setTotalPages(0);
            return;
        }

        try {
            setLoading(true);
            setError("");

            const response = await getBuildingsForClient(clientId, {
                page: requestedPage,
                size: PAGE_SIZE,
            });

            setBuildings(response.content || []);
            setTotalElements(response.totalElements || 0);
            setTotalPages(response.totalPages || 0);
        } catch (err) {
            setError(err.generalMessage || err.message || "Nu s-a putut încărca lista de clădiri.");
            setBuildings([]);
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
        loadBuildings(selectedClientId, page);
    }, [selectedClientId, page]);

    const handleClientChange = (e) => {
        setSelectedClientId(e.target.value);
        setPage(0);
    };

    const handleCreateSuccess = async () => {
        setIsCreateOpen(false);
        await loadBuildings(selectedClientId, 0);
        setPage(0);
    };

    const handleEditSuccess = async () => {
        setIsEditOpen(false);
        setSelectedBuilding(null);
        await loadBuildings(selectedClientId, page);
    };

    const handleOpenEdit = (building) => {
        setSelectedBuilding(building);
        setIsEditOpen(true);
    };

    return (
        <div className="space-y-6">
            <div className="flex items-center justify-between">
                <div>
                    <h1 className="text-3xl font-bold tracking-tight text-slate-900">
                        Clădiri asigurate
                    </h1>
                    <p className="text-lg text-slate-500">
                        Gestionează clădirile asigurate
                    </p>
                </div>

                <button
                    type="button"
                    onClick={() => setIsCreateOpen(true)}
                    disabled={!selectedClientId}
                    className="rounded-lg bg-slate-900 px-4 py-2 text-white disabled:opacity-50"
                >
                    + Adaugă clădire
                </button>
            </div>

            <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
                <div className="mb-6">
                    <h2 className="text-2xl font-semibold text-slate-900">
                        Lista clădirilor
                    </h2>
                    <p className="mt-1 text-slate-500">
                        Total: {totalElements} clădiri
                    </p>
                </div>

                <div className="mb-6">
                    <label className="mb-2 block text-sm font-medium text-slate-700">
                        Selectează clientul
                    </label>
                    <select
                        value={selectedClientId}
                        onChange={handleClientChange}
                        className="w-full rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm outline-none"
                    >
                        <option value="">Selectează un client</option>
                        {clients.map((client) => (
                            <option key={client.id} value={client.id}>
                                {client.name}
                            </option>
                        ))}
                    </select>
                </div>

                {error && (
                    <div className="mb-6 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-red-600">
                        {error}
                    </div>
                )}

                {!selectedClientId ? (
                    <div className="py-12 text-center text-slate-500">
                        Selectează un client pentru a vedea clădirile.
                    </div>
                ) : loading ? (
                    <div className="py-12 text-center text-slate-500">
                        Se încarcă clădirile...
                    </div>
                ) : buildings.length === 0 ? (
                    <div className="py-12 text-center text-slate-500">
                        Nu există clădiri pentru clientul selectat.
                    </div>
                ) : (
                    <div className="rounded-xl">
                        <div className="grid grid-cols-5 border-b border-slate-200 px-6 py-3 text-sm font-semibold text-slate-900">
                            <div>Adresă</div>
                            <div>Locație</div>
                            <div>Detalii</div>
                            <div>Valoare</div>
                            <div>Acțiuni</div>
                        </div>

                        <div>
                            {buildings.map((building) => (
                                <div
                                    key={building.id}
                                    className="grid grid-cols-5 border-b border-slate-200 px-6 py-4 last:border-b-0"
                                >
                                    <div>
                                        <p className="font-semibold text-slate-900">
                                            {building.street} nr. {building.number}
                                        </p>
                                    </div>

                                    <div>
                                        <p className="font-semibold text-slate-900">{building.cityName}</p>
                                        <p className="mt-1 text-sm text-slate-500">
                                            {building.countyName}, {building.countryName}
                                        </p>
                                    </div>

                                    <div>
                                        <p className="text-slate-900">{formatBuildingType(building.buildingType)}</p>
                                        <p className="mt-1 text-sm text-slate-500">
                                            {building.surfaceArea} m² • {building.constructionYear}
                                        </p>
                                    </div>

                                    <div>
                                        <p className="text-slate-900">{building.insuredValue}</p>
                                    </div>

                                    <div>
                                        <button
                                            type="button"
                                            onClick={() => handleOpenEdit(building)}
                                            className="rounded-lg border px-4 py-2"
                                        >
                                            Editează
                                        </button>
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
                            disabled={page === 0 || loading || !selectedClientId}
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
                            disabled={loading || totalPages === 0 || page >= totalPages - 1 || !selectedClientId}
                            className="rounded-lg border px-4 py-2 disabled:opacity-50"
                        >
                            Următoare
                        </button>
                    </div>
                </div>
            </section>

            <BuildingForm
                open={isCreateOpen}
                onClose={() => setIsCreateOpen(false)}
                onSuccess={handleCreateSuccess}
                clientId={selectedClientId}
            />

            <EditBuildingForm
                open={isEditOpen}
                onClose={() => {
                    setIsEditOpen(false);
                    setSelectedBuilding(null);
                }}
                building={selectedBuilding}
                onSuccess={handleEditSuccess}
            />
        </div>
    );
};

export default BuildingsPage;