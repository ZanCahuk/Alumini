import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import {
    Alert,
    Avatar,
    Box,
    Chip,
    InputAdornment,
    Pagination,
    Paper,
    Stack,
    TextField,
    Typography,
} from "@mui/material";
import CollectionsOutlinedIcon from "@mui/icons-material/CollectionsOutlined";
import PhotoOutlinedIcon from "@mui/icons-material/PhotoOutlined";
import SearchIcon from "@mui/icons-material/Search";
import api from "../../services/api";
import AuthTopbar from "../Auth/AuthTopbar";
import "./Albumi.css";

const VELIKOST_STRANI = 6;
const BARVE_NASLOVNIC = ["lavender", "peach", "blue", "green"];

// Javni zavihek: vsi objavljeni albumi, viden tudi neprijavljenim obiskovalcem.
export default function Objavljeni() {
    const navigate = useNavigate();
    const [albumi, setAlbumi] = useState([]);
    const [iskanje, setIskanje] = useState("");
    const [stran, setStran] = useState(0);
    const [steviloStrani, setSteviloStrani] = useState(0);
    const [skupaj, setSkupaj] = useState(0);
    const [nalaganje, setNalaganje] = useState(true);
    const [napaka, setNapaka] = useState("");

    useEffect(() => {
        let preklicano = false;
        setNalaganje(true);
        setNapaka("");
        api.get("/javno/albumi", { params: { q: iskanje, page: stran, size: VELIKOST_STRANI } })
            .then((odgovor) => {
                if (preklicano) return;
                const vsebina = odgovor.data.content || [];
                const podatkiStrani = odgovor.data.page || {};

                // Če je album medtem postal zaseben in trenutna stran ostane prazna, pojdi stran nazaj.
                if (vsebina.length === 0 && stran > 0) {
                    setStran((trenutna) => Math.max(0, trenutna - 1));
                    return;
                }

                setAlbumi(vsebina);
                setSteviloStrani(podatkiStrani.totalPages || 0);
                setSkupaj(podatkiStrani.totalElements ?? vsebina.length);
                setNalaganje(false);
            })
            .catch((error) => {
                console.error("Napaka pri pridobivanju objavljenih albumov:", error);
                if (preklicano) return;
                setNapaka("Objavljenih albumov ni bilo mogoče naložiti. Preveri, ali backend deluje.");
                setNalaganje(false);
            });
        return () => {
            preklicano = true;
        };
    }, [iskanje, stran]);

    const odpri = (id) => navigate(`/objavljeni/${id}`);

    return (
        <Box className="album-page">
            <AuthTopbar aktivna="objavljeni" />

            <Box className="album-content">
                <Box className="album-heading-row">
                    <Box>
                        <Typography variant="h4" className="album-title">Objavljeni albumi</Typography>
                        <Typography color="text.secondary" sx={{ mt: 0.5 }}>
                            Albumi, ki so jih objavili uporabniki. Vidni so vsem, tudi brez prijave.
                        </Typography>
                    </Box>
                </Box>

                {napaka && <Alert severity="error" sx={{ mb: 2 }}>{napaka}</Alert>}

                <Paper className="album-toolbar" elevation={0}>
                    <TextField
                        fullWidth
                        size="small"
                        placeholder="Išči objavljene albume po imenu ali opisu ..."
                        value={iskanje}
                        onChange={(event) => {
                            setIskanje(event.target.value);
                            setStran(0);
                        }}
                        slotProps={{
                            input: {
                                startAdornment: (
                                    <InputAdornment position="start">
                                        <SearchIcon color="action" />
                                    </InputAdornment>
                                ),
                            },
                        }}
                    />
                    <Chip label={`Skupaj: ${skupaj}`} variant="outlined" />
                </Paper>

                {nalaganje ? (
                    <Typography color="text.secondary">Nalaganje albumov ...</Typography>
                ) : albumi.length === 0 ? (
                    <Paper className="no-albums" elevation={0}>
                        <Avatar className="empty-album-icon"><CollectionsOutlinedIcon /></Avatar>
                        <Typography variant="h6">
                            {iskanje ? "Ni najdenih albumov" : "Še ni objavljenih albumov"}
                        </Typography>
                        <Typography color="text.secondary">
                            {iskanje
                                ? "Poskusi spremeniti iskalni niz."
                                : "Album objaviš z gumbom »Objavi« v pogledu albuma."}
                        </Typography>
                    </Paper>
                ) : (
                    <Box className="album-grid">
                        {albumi.map((album) => {
                            const barva = BARVE_NASLOVNIC[Math.abs(Number(album.id) || 0) % BARVE_NASLOVNIC.length];
                            return (
                                <Paper
                                    key={album.id}
                                    className="album-card"
                                    elevation={0}
                                    role="link"
                                    tabIndex={0}
                                    onClick={() => odpri(album.id)}
                                    onKeyDown={(event) => event.key === "Enter" && odpri(album.id)}
                                >
                                    <Box className={`album-cover ${barva}`}>
                                        <CollectionsOutlinedIcon />
                                    </Box>
                                    <Box className="album-card-info">
                                        <Typography variant="h6" noWrap>{album.name}</Typography>
                                        <Typography className="album-description" color="text.secondary" noWrap>
                                            {album.description || "Brez opisa"}
                                        </Typography>
                                        <Stack direction="row" sx={{ mt: 1.5, justifyContent: "space-between", alignItems: "center" }}>
                                            <Stack direction="row" spacing={0.7} sx={{ alignItems: "center" }}>
                                                <PhotoOutlinedIcon fontSize="small" color="action" />
                                                <Typography variant="body2" color="text.secondary">Album</Typography>
                                            </Stack>
                                            <Typography variant="caption" color="text.secondary">#{album.id}</Typography>
                                        </Stack>
                                    </Box>
                                </Paper>
                            );
                        })}
                    </Box>
                )}

                {steviloStrani > 1 && (
                    <Stack sx={{ mt: 4, alignItems: "center" }}>
                        <Pagination
                            count={steviloStrani}
                            page={stran + 1}
                            onChange={(event, vrednost) => setStran(vrednost - 1)}
                            color="primary"
                        />
                    </Stack>
                )}
            </Box>
        </Box>
    );
}
