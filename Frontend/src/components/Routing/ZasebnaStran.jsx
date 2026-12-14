import { Navigate } from "react-router";
import { useAuth } from "../../context/AuthContext";

// Osebne strani (slike in albumi) so samo za prijavljene. Prava zaščita je na backendu.
export default function ZasebnaStran({ children }) {
    const { user, loading } = useAuth();
    if (loading) return null;
    return user ? children : <Navigate to="/prijava" replace />;
}
