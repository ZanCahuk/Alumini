import React, { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router";
import {
    Alert,
    Button,
    Chip,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    InputAdornment,
    Pagination,
    Paper,
    Stack,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    TextField,
} from "@mui/material";
import DeleteIcon from "@mui/icons-material/Delete";
import EditOutlinedIcon from "@mui/icons-material/EditOutlined";
import LockOutlinedIcon from "@mui/icons-material/LockOutlined";
import PhotoOutlinedIcon from "@mui/icons-material/PhotoOutlined";
import SearchIcon from "@mui/icons-material/Search";
import api from "../../services/api";
import { useAuth } from "../../context/AuthContext";
import AdminOkvir, { sporociloNapake } from "./AdminOkvir";

const VELIKOST_STRANI = 10;
const jeObjavljen = (status) => String(status || "").toUpperCase() === "PUBLIC";

// PU17: albumi vseh uporabnikov - urejanje, umik iz objave in brisanje.
// Urejanje in brisanje gresta prek /albumi/{id}, kjer backend adminu dovoli tuje albume.
export default function AdminAlbumi() {
    const { jeAdmin } = useAuth();
    const navigate = useNavigate();
    const [albumi, setAlbumi] = useState([]);
    const [iskanje, setIskanje] = useState("");
    const [stran, setStran] = useState(0);
    const [steviloStrani, setSteviloStrani] = useState(0);
    const [nalaganje, setNalaganje] = useState(false);
    const [napaka, setNapaka] = useState("");
    const [uspeh, setUspeh] = useState("");
    const [obrazec, setObrazec] = useState(null);
    const [napakaObrazca, setNapakaObrazca] = useState("");

    const pridobiAlbume = useCallback(async () => {
        if (!jeAdmin) return;
        setNalaganje(true);
        setNapaka("");
        try {
            const odgovor = await api.get("/api/admin/albumi", {
                params: { q: iskanje, page: stran, size: VELIKOST_STRANI },
            });
            const vsebina = odgovor.data.content || [];
            if (vsebina.length === 0 && stran > 0) {
                setStran((s) => Math.max(0, s - 1));
                return;
            }
            setAlbumi(vsebina);
            setSteviloStrani(odgovor.data.page?.totalPages || 0);
        } catch (err) {
            setNapaka(sporociloNapake(err, "Albumov ni bilo mogoče naložiti."));
        } finally {
            setNalaganje(false);
        }
    }, [iskanje, stran, jeAdmin]);

    useEffect(() => {
        pridobiAlbume();
    }, [pridobiAlbume]);

    // Album je vmes izbrisal lastnik: obvesti in osveži seznam.
    const obravnavajNapako = async (err, privzeto) => {
        if (err.response?.status === 404) {
            setNapaka("Album ne obstaja več. Seznam je osvežen.");
            await pridobiAlbume();
        } else {
            setNapaka(sporociloNapake(err, privzeto));
        }
    };

    // PUT /albumi/{id} zamenja vse podatke albuma, zato vedno pošljemo ime, opis in status.
    const posodobi = (album, spremembe) =>
        api.put(`/albumi/${album.id}`, {
            name: album.name,
            description: album.description,
            status: album.status,
            ...spremembe,
        });

    const odpriUrejanje = (album) => {
        setObrazec({ album, name: album.name || "", description: album.description || "" });
        setNapakaObrazca("");
        setUspeh("");
    };

    const shrani = async () => {
        const name = obrazec.name.trim();
        if (!name) return setNapakaObrazca("Ime albuma ne sme biti prazno.");
        try {
            await posodobi(obrazec.album, { name, description: obrazec.description.trim() });
            setObrazec(null);
            setUspeh(`Album »${name}« je posodobljen.`);
            await pridobiAlbume();
        } catch (err) {
            if (err.response?.status === 404) {
                setObrazec(null);
                await obravnavajNapako(err);
            } else {
                setNapakaObrazca(sporociloNapake(err, "Albuma ni bilo mogoče shraniti."));
            }
        }
    };

    const umakniIzObjave = async (album) => {
        if (!window.confirm(`Umaknem album »${album.name}« iz objave? Ne bo več viden v zavihku Objavljeni.`)) return;
        setUspeh("");
        try {
            await posodobi(album, { status: "PRIVATE" });
            setUspeh(`Album »${album.name}« je umaknjen iz objave.`);
            await pridobiAlbume();
        } catch (err) {
            await obravnavajNapako(err, "Albuma ni bilo mogoče umakniti iz objave.");
        }
    };

    const izbrisi = async (album) => {
        if (!window.confirm(`Res izbrišem album »${album.name}« uporabnika ${album.lastnikUsername || "(brez lastnika)"}? Slike ostanejo med slikami lastnika.`)) return;
        setUspeh("");
        try {
            await api.delete(`/albumi/${album.id}`);
            setUspeh(`Album »${album.name}« je izbrisan.`);
            await pridobiAlbume();
        } catch (err) {
            await obravnavajNapako(err, "Albuma ni bilo mogoče izbrisati.");
        }
    };

    return (
        <AdminOkvir zavihek="albumi">
            {napaka && <Alert severity="error" sx={{ mb: 2 }} onClose={() => setNapaka("")}>{napaka}</Alert>}
            {uspeh && <Alert severity="success" sx={{ mb: 2 }} onClose={() => setUspeh("")}>{uspeh}</Alert>}

            <Paper className="album-toolbar" elevation={0}>
                <TextField
                    fullWidth
                    size="small"
                    placeholder="Išči po imenu albuma ali lastnika ..."
                    value={iskanje}
                    onChange={(e) => { setIskanje(e.target.value); setStran(0); }}
                    InputProps={{
                        startAdornment: (
                            <InputAdornment position="start"><SearchIcon color="action" /></InputAdornment>
                        ),
                    }}
                />
            </Paper>

            <TableContainer component={Paper} elevation={0} sx={{ border: "1px solid", borderColor: "divider" }}>
                <Table size="small">
                    <TableHead>
                        <TableRow>
                            <TableCell>ID</TableCell>
                            <TableCell>Ime</TableCell>
                            <TableCell>Lastnik</TableCell>
                            <TableCell>Status</TableCell>
                            <TableCell align="right">Dejanja</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {nalaganje ? (
                            <TableRow><TableCell colSpan={5}>Nalaganje ...</TableCell></TableRow>
                        ) : albumi.length === 0 ? (
                            <TableRow><TableCell colSpan={5}>Ni najdenih albumov.</TableCell></TableRow>
                        ) : albumi.map((a) => (
                            <TableRow key={a.id} hover>
                                <TableCell>{a.id}</TableCell>
                                <TableCell>{a.name}</TableCell>
                                <TableCell>{a.lastnikUsername || "—"}</TableCell>
                                <TableCell>
                                    {jeObjavljen(a.status)
                                        ? <Chip size="small" label="Objavljen" color="success" />
                                        : <Chip size="small" label="Zaseben" />}
                                </TableCell>
                                <TableCell align="right">
                                    <Stack direction="row" spacing={1} sx={{ justifyContent: "flex-end" }}>
                                        <Button size="small" startIcon={<EditOutlinedIcon />} onClick={() => odpriUrejanje(a)}>
                                            Uredi
                                        </Button>
                                        <Button size="small" startIcon={<PhotoOutlinedIcon />}
                                                onClick={() => navigate(`/albumi/uredi/${a.id}`)}>
                                            Slike
                                        </Button>
                                        {jeObjavljen(a.status) && (
                                            <Button size="small" color="warning" startIcon={<LockOutlinedIcon />}
                                                    onClick={() => umakniIzObjave(a)}>
                                                Umakni iz objave
                                            </Button>
                                        )}
                                        <Button size="small" color="error" startIcon={<DeleteIcon />} onClick={() => izbrisi(a)}>
                                            Izbriši
                                        </Button>
                                    </Stack>
                                </TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                </Table>
            </TableContainer>

            {steviloStrani > 1 && (
                <Stack sx={{ mt: 3, alignItems: "center" }}>
                    <Pagination count={steviloStrani} page={stran + 1}
                                onChange={(e, v) => setStran(v - 1)} color="primary" />
                </Stack>
            )}

            <Dialog open={Boolean(obrazec)} onClose={() => setObrazec(null)} fullWidth maxWidth="sm">
                <DialogTitle>Uredi album</DialogTitle>
                {obrazec && (
                    <DialogContent>
                        <Stack spacing={2} sx={{ pt: 1 }}>
                            {napakaObrazca && <Alert severity="error">{napakaObrazca}</Alert>}
                            <TextField label="Lastnik" value={obrazec.album.lastnikUsername || "—"} disabled fullWidth />
                            <TextField label="Ime albuma" value={obrazec.name} required fullWidth
                                       onChange={(e) => setObrazec({ ...obrazec, name: e.target.value })} />
                            <TextField label="Opis" value={obrazec.description} fullWidth multiline minRows={3}
                                       onChange={(e) => setObrazec({ ...obrazec, description: e.target.value })} />
                        </Stack>
                    </DialogContent>
                )}
                <DialogActions sx={{ p: 2 }}>
                    <Button onClick={() => setObrazec(null)}>Prekliči</Button>
                    <Button variant="contained" onClick={shrani}>Shrani</Button>
                </DialogActions>
            </Dialog>
        </AdminOkvir>
    );
}
