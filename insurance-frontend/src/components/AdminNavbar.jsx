import {NavLink, useNavigate} from "react-router-dom";
import {logout} from "../services/authService.js";
import {LayoutDashboard, Settings2, Users, ChartBar, User, LogOut} from "lucide-react";

const AdminNavbar = () => {
    const navigate = useNavigate();

    const navClass = ({isActive}) =>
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
                    <h1 className={"text-2xl font-semibold text-slate-900"}>
                        Asigurari cladiri
                    </h1>
                    <nav className="flex items-center gap-2">
                        <NavLink to="/admin/dashboard" className={navClass}>
                            <LayoutDashboard size={16}/>
                            Dashboard
                        </NavLink>
                        <NavLink to="/admin/metadata" className={navClass}>
                            <Settings2 size={16}/>
                            Metadata
                        </NavLink>
                        <NavLink to="/admin/brokers" className={navClass}>
                            <Users size={16}/>
                            Brokers
                        </NavLink>
                        <NavLink to="/admin/reports" className={navClass}>
                            <ChartBar size={16}/>
                            Rapoarte
                        </NavLink>
                    </nav>
                </div>
                <div className="flex items-center gap-4">
                    <div className="flex items-center gap-2 text-sm text-slate-700">
                        <User size={16}/>
                        <span> Ion Popescu</span>
                        <span
                            className="rounded-md bg-blue-100 px-2 py-1 text-xs font-medium text-blue-700"> Admin </span>
                    </div>
                    <button type="button" onClick={handleLogout}
                            className="flex items-center gap-2 rounded-xl border border-slate-300 px-4 py-2 text-sm font-medium text-slate-900 transition hover:bg-slate-50">
                        <LogOut size={16}/>
                        Deconectare
                    </button>


                </div>

            </div>
        </header>

    );


};
export default AdminNavbar;