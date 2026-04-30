import { NavLink, useNavigate } from "react-router-dom";
import { LayoutDashboard, Users, Building2, FileText, LogOut, User } from "lucide-react";
import { logout } from "../services/authService.js";

const Navbar = () => {
    const navigate = useNavigate();

    const navClass = ({ isActive }) =>
        `flex items-center gap-2 rounded-xl px-4 py-2 text-sm font-medium transition ${
            isActive
                ? "bg-slate-950 text-white"
                : "text-slate-900 hover:bg-slate-100"
        }`;

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    return (
        <header className="border-b border-slate-200 bg-white">
            <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-6">
                <div className="flex items-center gap-8">
                    <h1 className="text-2xl font-semibold text-slate-900">
                        Asigurări Clădiri
                    </h1>

                    <nav className="flex items-center gap-2">
                        <NavLink to="/broker/dashboard" className={navClass}>
                            <LayoutDashboard size={16} />
                            Dashboard
                        </NavLink>

                        <NavLink to="/broker/clients" className={navClass}>
                            <Users size={16} />
                            Clienți
                        </NavLink>

                        <NavLink to="/broker/buildings" className={navClass}>
                            <Building2 size={16} />
                            Clădiri
                        </NavLink>

                        <NavLink to="/broker/policies" className={navClass}>
                            <FileText size={16} />
                            Polițe
                        </NavLink>
                    </nav>
                </div>

                <div className="flex items-center gap-4">
                    <div className="flex items-center gap-2 text-sm text-slate-700">
                        <User size={16} />
                        <span>Ion Popescu</span>
                        <span className="rounded-md bg-blue-100 px-2 py-1 text-xs font-medium text-blue-700">
                            Broker
                        </span>
                    </div>

                    <button
                        type="button"
                        onClick={handleLogout}
                        className="flex items-center gap-2 rounded-xl border border-slate-300 px-4 py-2 text-sm font-medium text-slate-900 transition hover:bg-slate-50"
                    >
                        <LogOut size={16} />
                        Deconectare
                    </button>
                </div>
            </div>
        </header>
    );
};

export default Navbar;