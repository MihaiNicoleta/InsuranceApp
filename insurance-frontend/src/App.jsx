import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import ProtectedRoute from "./components/ProtectedRoute.jsx";

import LoginPage from "./pages/LoginPage.jsx";
import DashboardPage from "./pages/DashboardPage.jsx";
import ClientsPage from "./pages/ClientsPage.jsx";
import BuildingsPage from "./pages/BuildingsPage.jsx";
import PoliciesPage from "./pages/PoliciesPage.jsx";
import ReportsPage from "./pages/ReportsPage.jsx";
import BrokersPage from "./pages/BrokersPage.jsx";
import MainLayout from "./components/MainLayout.jsx";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/login" element={<LoginPage />} />

                <Route
                    path="/"
                    element={
                        <ProtectedRoute>
                            <MainLayout />
                        </ProtectedRoute>
                    }
                >
                    <Route index element={<Navigate to="/dashboard" replace />} />
                    <Route path="dashboard" element={<DashboardPage />} />
                    <Route path="clients" element={<ClientsPage />} />
                    <Route path="buildings" element={<BuildingsPage />} />
                    <Route path="policies" element={<PoliciesPage />} />
                    <Route path="reports" element={<ReportsPage />} />
                    <Route path="brokers" element={<BrokersPage />} />
                </Route>
            </Routes>
        </BrowserRouter>
    );
}

export default App;