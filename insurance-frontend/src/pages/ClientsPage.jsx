import { useEffect, useMemo, useState } from "react";
import {
    getClients,
} from "../services/clientService.js";

import ClientForm from "../components/ClientForm.jsx";
import EditClientForm from "../components/EditClientForm.jsx";
import EditClientIdentityForm from "../components/EditClientIdentityForm.jsx";

const PAGE_SIZE = 20;

const formatClientType = (clientType) => {
    if (clientType === "INDIVIDUAL") return "Persoană fizică";
    if (clientType === "COMPANY") return "Firmă";
    return "-";
};

const ClientsPage = () => {
    const [clients, setClients] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const [searchInput, setSearchInput] = useState("");
    const [debouncedSearch, setDebouncedSearch] = useState("");

    const [page, setPage] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const [isCreateOpen, setIsCreateOpen] = useState(false);
    const [isEditOpen, setIsEditOpen] = useState(false);
    const [isIdentityOpen, setIsIdentityOpen] = useState(false);

    const [selectedClient, setSelectedClient] = useState(null);

    useEffect(() => {
        const timeout = setTimeout(() => {
            setDebouncedSearch(searchInput.trim());
            setPage(0);
        }, 400);

        return () => clearTimeout(timeout);
    }, [searchInput]);

    const loadClients = async (requestedPage = page, requestedSearch = debouncedSearch) => {
        try {
            setLoading(true);
            setError("");

            const response = await getClients({
                name: requestedSearch || undefined,
                page: requestedPage,
                size: PAGE_SIZE,
            });

            setClients(response.content || []);
            setTotalElements(response.totalElements || 0);
            setTotalPages(response.totalPages || 0);
        } catch (err) {
            setError(err.generalMessage || err.message || "Nu s-a putut încărca lista de clienți.");
            setClients([]);
            setTotalElements(0);
            setTotalPages(0);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadClients(page, debouncedSearch);
    }, [page, debouncedSearch]);

    const handleOpenCreate = () => {
        setIsCreateOpen(true);
    };

    const handleCloseCreate = () => {
        setIsCreateOpen(false);
    };

    const handleOpenEdit = (client) => {
        setSelectedClient(client);
        setIsEditOpen(true);
    };

    const handleCloseEdit = () => {
        setIsEditOpen(false);
        setSelectedClient(null);
    };

    const handleOpenIdentityEdit = (client) => {
        setSelectedClient(client);
        setIsIdentityOpen(true);
    };

    const handleCloseIdentityEdit = () => {
        setIsIdentityOpen(false);
        setSelectedClient(null);
    };

    const handleCreateSuccess = async () => {
        setIsCreateOpen(false);
        await loadClients(0, debouncedSearch);
        setPage(0);
    };

    const handleEditSuccess = async () => {
        await loadClients(page, debouncedSearch);
        handleCloseEdit();
    };

    const handleIdentitySuccess = async () => {
        await loadClients(page, debouncedSearch);
        handleCloseIdentityEdit();
    };

    const changedBy = useMemo(() => {
        const firstName = localStorage.getItem("firstName") || "";
        const lastName = localStorage.getItem("lastName") || "";
        const fullName = `${firstName} ${lastName}`.trim();

        return fullName || "broker";
    }, []);

    return (
        <div className="min-h-screen bg-slate-50 p-6">
            <div className="mx-auto max-w-7xl">
                <div className="mb-8 flex items-start justify-between gap-4">
                    <div>
                        <h1 className="text-4xl font-bold text-slate-900">Clienți</h1>
                        <p className="mt-2 text-2xl text-slate-500">
                            Gestionează baza de clienți
                        </p>
                    </div>

                    <button
                        type="button"
                        onClick={handleOpenCreate}
                        className="rounded-2xl bg-slate-950 px-6 py-4 text-lg font-semibold text-white shadow-sm"
                    >
                        + Adaugă client
                    </button>
                </div>

                <div className="rounded-3xl border bg-white p-8 shadow-sm">
                    <div className="mb-6">
                        <h2 className="text-2xl font-semibold text-slate-900">Lista clienților</h2>
                        <p className="mt-2 text-xl text-slate-500">
                            Total: {totalElements} clienți
                        </p>
                    </div>

                    <div className="mb-8">
                        <input
                            type="text"
                            placeholder="Caută după nume..."
                            value={searchInput}
                            onChange={(e) => setSearchInput(e.target.value)}
                            className="w-full rounded-2xl border bg-slate-50 px-5 py-4 text-lg outline-none"
                        />
                    </div>

                    {error && (
                        <div className="mb-6 rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-red-600">
                            {error}
                        </div>
                    )}

                    {loading ? (
                        <div className="py-12 text-center text-lg text-slate-500">
                            Se încarcă clienții...
                        </div>
                    ) : clients.length === 0 ? (
                        <div className="py-12 text-center text-lg text-slate-500">
                            Nu există clienți pentru criteriul de căutare selectat.
                        </div>
                    ) : (
                        <div className="overflow-x-auto">
                            <table className="w-full border-collapse">
                                <thead>
                                <tr className="border-b text-left">
                                    <th className="px-4 py-4 text-lg font-semibold text-slate-900">Nume</th>
                                    <th className="px-4 py-4 text-lg font-semibold text-slate-900">Tip client</th>
                                    <th className="px-4 py-4 text-lg font-semibold text-slate-900">CNP / CUI</th>
                                    <th className="px-4 py-4 text-lg font-semibold text-slate-900">Contact</th>
                                    <th className="px-4 py-4 text-lg font-semibold text-slate-900">Adresă</th>
                                    <th className="px-4 py-4 text-lg font-semibold text-slate-900">Acțiuni</th>
                                </tr>
                                </thead>

                                <tbody>
                                {clients.map((client) => (
                                    <tr key={client.id} className="border-b align-top">
                                        <td className="px-4 py-5">
                                            <div className="text-xl font-semibold text-slate-900">
                                                {client.name}
                                            </div>
                                        </td>

                                        <td className="px-4 py-5 text-lg text-slate-700">
                                            {formatClientType(client.clientType)}
                                        </td>

                                        <td className="px-4 py-5 text-lg text-slate-700">
                                            {client.identifier}
                                        </td>

                                        <td className="px-4 py-5">
                                            <div className="space-y-1">
                                                <div className="text-lg text-slate-900">{client.email}</div>
                                                <div className="text-lg text-slate-700">{client.phone}</div>
                                            </div>
                                        </td>

                                        <td className="px-4 py-5 text-lg text-slate-700">
                                            {client.addressLine || "-"}
                                        </td>

                                        <td className="px-4 py-5">
                                            <div className="flex flex-wrap gap-3">
                                                <button
                                                    type="button"
                                                    onClick={() => handleOpenEdit(client)}
                                                    className="rounded-2xl border px-4 py-2 text-base font-medium"
                                                >
                                                    Editează
                                                </button>

                                                <button
                                                    type="button"
                                                    onClick={() => handleOpenIdentityEdit(client)}
                                                    className="rounded-2xl border px-4 py-2 text-base font-medium"
                                                >
                                                    Identitate
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    )}

                    <div className="mt-8 flex items-center justify-between">
                        <p className="text-base text-slate-500">
                            Pagina {totalPages === 0 ? 0 : page + 1} din {totalPages}
                        </p>

                        <div className="flex gap-3">
                            <button
                                type="button"
                                onClick={() => setPage((prev) => Math.max(prev - 1, 0))}
                                disabled={page === 0 || loading}
                                className="rounded-2xl border px-4 py-2 disabled:opacity-50"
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
                                className="rounded-2xl border px-4 py-2 disabled:opacity-50"
                            >
                                Următoare
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            <ClientForm
                open={isCreateOpen}
                onClose={handleCloseCreate}
                onSuccess={handleCreateSuccess}
            />

            <EditClientForm
                open={isEditOpen}
                onClose={handleCloseEdit}
                client={selectedClient}
                onSuccess={handleEditSuccess}
            />

            <EditClientIdentityForm
                open={isIdentityOpen}
                onClose={handleCloseIdentityEdit}
                client={selectedClient}
                onSuccess={handleIdentitySuccess}
                changedBy={changedBy}
            />
        </div>
    );
};

export default ClientsPage;