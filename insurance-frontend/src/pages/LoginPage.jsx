import {useState} from "react";
import {useNavigate} from "react-router-dom";
import {Building2} from "lucide-react";
import {login, saveAuthToken} from "../services/authService.js";

const LoginPage = () => {
    const navigate = useNavigate();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleSubmit = async (e) => {
        e.preventDefault();

        try {
            setLoading(true);
            setError("");

            const response = await login(email, password);

            saveAuthToken(response.token);

            localStorage.setItem("email", response.email);
            localStorage.setItem("role", response.role);
            localStorage.setItem("firstName", response.firstName);
            localStorage.setItem("lastName", response.lastName);

            if (response.role === "ROLE_ADMIN") {
                navigate("/admin/dashboard");
            } else {
                navigate("/broker/dashboard");
            }
        } catch (err) {
            setError(err.message || "Autentificarea a eșuat.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="flex min-h-screen items-center justify-center bg-slate-100 px-4">
            <div className="w-full max-w-md rounded-3xl border border-slate-200 bg-white p-8 shadow-sm">
                <div className="mb-8 flex flex-col items-center text-center">
                    <div
                        className="mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-blue-600 text-white">
                        <Building2 size={30}/>
                    </div>

                    <h1 className="text-4xl font-bold text-slate-900">
                        Asigurări Clădiri
                    </h1>
                    <p className="mt-3 text-lg text-slate-500">
                        Autentificare în sistemul de management
                    </p>
                </div>

                <form onSubmit={handleSubmit} className="space-y-5">
                    <div>
                        <label className="mb-2 block text-sm font-semibold text-slate-900">
                            Email
                        </label>
                        <input
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder="exemplu@insurance.ro"
                            className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3 outline-none transition focus:border-slate-400"
                            disabled={loading}
                        />
                    </div>

                    <div>
                        <label className="mb-2 block text-sm font-semibold text-slate-900">
                            Parolă
                        </label>
                        <input
                            type="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            placeholder="Introdu parola"
                            className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3 outline-none transition focus:border-slate-400"
                            disabled={loading}
                        />
                    </div>

                    {error && (
                        <div className="rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-600">
                            {error}
                        </div>
                    )}

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full rounded-2xl bg-slate-950 px-4 py-3 text-base font-semibold text-white transition hover:bg-slate-800 disabled:opacity-50"
                    >
                        {loading ? "Se autentifică..." : "Autentificare"}
                    </button>
                </form>

                <div className="mt-6 rounded-2xl bg-slate-100 p-4 text-sm text-slate-700">
                    <p className="font-semibold text-slate-900">Conturi demo:</p>
                    <p className="mt-3">
                        <span className="font-semibold">Broker:</span>{" "}
                        broker@insurance.ro / broker123
                    </p>
                    <p className="mt-1">
                        <span className="font-semibold">Administrator:</span>{" "}
                        admin@test.com / admin123
                    </p>
                </div>
            </div>
        </div>
    );
};

export default LoginPage;