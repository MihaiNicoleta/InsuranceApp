import {Outlet} from "react-router-dom";

import Navbar from "./Navbar.jsx";
import AdminNavbar from "./AdminNavbar.jsx";

const AdminLayout = () => {
    return (
        <div className="min-h-screen bg-gray-50">
            <AdminNavbar/>

            <main className="mx-auto max-w-7xl px-6 py-10">
                <Outlet/>
            </main>

        </div>
    )

}

export default AdminLayout;