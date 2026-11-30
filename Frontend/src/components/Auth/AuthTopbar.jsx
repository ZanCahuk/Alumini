import { Link } from "react-router";
import { Avatar, Box, Button, Stack, Typography } from "@mui/material";
import CollectionsOutlinedIcon from "@mui/icons-material/CollectionsOutlined";
import AuthButton from "./AuthButton";

// aktivna: "slike" | "albumi" | "objavljeni" | "profil" (privzeto profil, kot prej na straneh Prijava/Profil)
export default function AuthTopbar({ aktivna = "profil" }) {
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
                <AuthButton aktiven={aktivna === "profil"} />
            </Stack>
        </Box>
    );
}
