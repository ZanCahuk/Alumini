import { Link, Navigate } from "react-router";
import { Alert, Box, Tab, Tabs, Typography } from "@mui/material";
import { useAuth } from "../../context/AuthContext";
import AuthTopbar from "../Auth/AuthTopbar";
import "../Albumi/Albumi.css";

// Sporočilo z backenda ({ message }) ali privzeto besedilo.
export const sporociloNapake = (err, privzeto) =>
    err?.response?.data?.message || err?.response?.data?.detail || privzeto;

// Skupni okvir admin strani: meni, zavihka Uporabniki / Albumi in preverjanje vloge.
// To je le prijaznost do uporabnika - prava zaščita je na backendu (/api/admin/** samo ADMIN).
export default function AdminOkvir({ zavihek, children }) {
    const { user, loading, jeAdmin } = useAuth();

    if (loading) return null;
    if (!user) return <Navigate to="/prijava" replace />;

    return (
        <Box className="album-page">
            <AuthTopbar aktivna="admin" />
            <Box className="album-content">
                {!jeAdmin ? (
                    <Alert severity="warning">Ni dostopa. Stran je namenjena samo administratorjem.</Alert>
                ) : (
                    <>
                        <Typography variant="h4" className="album-title">Administracija</Typography>
                        <Tabs value={zavihek} sx={{ mb: 3, mt: 1 }}>
                            <Tab value="uporabniki" label="Uporabniki" component={Link} to="/admin/uporabniki" />
                            <Tab value="albumi" label="Albumi" component={Link} to="/admin/albumi" />
                        </Tabs>
                        {children}
                    </>
                )}
            </Box>
        </Box>
    );
}
