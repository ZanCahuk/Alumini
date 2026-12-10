import { Link } from "react-router";
import { Avatar, Box, Button, Stack, Typography } from "@mui/material";
import CollectionsOutlinedIcon from "@mui/icons-material/CollectionsOutlined";
import AuthButton from "./AuthButton";
import { useAuth } from "../../context/AuthContext";

// aktivna: "slike" | "albumi" | "objavljeni" | "admin" | "profil" (privzeto profil, kot prej na straneh Prijava/Profil)
export default function AuthTopbar({ aktivna = "profil" }) {
    const { jeAdmin } = useAuth();
    const zavihek = (kljuc, pot, naslov) => (
        <Button
            component={Link}
            to={pot}
            color="inherit"
            variant={aktivna === kljuc ? "contained" : "text"}
            disableElevation
        >
            {naslov}
        </Button>
    );
    return (
        <Box className="album-topbar">
            <Box className="album-brand">
                <Avatar className="album-brand-icon"><CollectionsOutlinedIcon /></Avatar>
                <Typography variant="h6">Alumini</Typography>
            </Box>
            <Stack direction="row" spacing={1}>
                {zavihek("slike", "/slike", "Slike")}
                {zavihek("albumi", "/albumi", "Albumi")}
                {zavihek("objavljeni", "/objavljeni", "Objavljeni")}
                {jeAdmin && zavihek("admin", "/admin/uporabniki", "Administracija")}
                <AuthButton aktiven={aktivna === "profil"} />
            </Stack>
        </Box>
    );
}
