import { Link } from "react-router-dom"

const Sidebar = () => {
    return (
        <aside className="sidebar">
            <h3 className="sidebar-title">Menu</h3>

            <nav className="sidebar-menu">
                <Link to="/dashboard" className="menu-link">Dashboard</Link>
                <Link to="/brokers" className="menu-link">Brokers</Link>
                <Link to="/clients" className="menu-link">Clients</Link>
                <Link to="/buildings" className="menu-link">Buildings</Link>
                <Link to="/policies" className="menu-link">Policies</Link>
                <Link to="/reports" className="menu-link">Reports</Link>
            </nav>
        </aside>
    )
}

export default Sidebar