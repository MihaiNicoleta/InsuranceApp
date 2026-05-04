import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";

import LoginPage from "./pages/LoginPage.jsx";

import MainLayout from "./components/MainLayout.jsx";
import AdminLayout from "./components/AdminLayout.jsx";
import RoleProtectedRoute from "./components/RoleProtectedRoute.jsx";

import DashboardPage from "./pages/DashboardPage.jsx";
import ClientsPage from "./pages/ClientsPage.jsx";
import BuildingsPage from "./pages/BuildingsPage.jsx";
import PoliciesPage from "./pages/PoliciesPage.jsx";
import ReportsPage from "./pages/ReportsPage.jsx";
import BrokersPage from "./pages/BrokersPage.jsx";
import AdminDashboardPage from "./pages/AdminDashboardPage.jsx";
import AdminMetadataPage from "./pages/AdminMetadataPage.jsx"

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/login" element={<LoginPage />} />

                <Route
                    path="/broker"
                    element={
                        <RoleProtectedRoute allowedRoles={["ROLE_BROKER", "ROLE_ADMIN"]}>
                            <MainLayout />
                        </RoleProtectedRoute>
                    }
                >
                    <Route index element={<Navigate to="/broker/dashboard" replace />} />
                    <Route path="dashboard" element={<DashboardPage />} />
                    <Route path="clients" element={<ClientsPage />} />
                    <Route path="buildings" element={<BuildingsPage />} />
                    <Route path="policies" element={<PoliciesPage />} />
                    <Route path="reports" element={<ReportsPage />} />
                </Route>

                <Route
                    path="/admin"
                    element={
                        <RoleProtectedRoute allowedRoles={["ROLE_ADMIN"]}>
                            <AdminLayout />
                        </RoleProtectedRoute>
                    }
                >
                    <Route index element={<Navigate to="/admin/dashboard" replace />} />
                    <Route path="dashboard" element={<AdminDashboardPage />} />
                    <Route path="metadata" element={<AdminMetadataPage />} />
                    <Route path="reports" element={<ReportsPage />} />
                    <Route path="brokers" element={<BrokersPage />} />
                </Route>

                <Route path="/" element={<Navigate to="/login" replace />} />
                <Route path="*" element={<Navigate to="/login" replace />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;