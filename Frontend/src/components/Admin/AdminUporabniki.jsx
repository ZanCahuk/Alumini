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
    FormControlLabel,
    InputAdornment,
    MenuItem,
    Pagination,
    Paper,
    Stack,
    Switch,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    TextField,
    Tooltip,
    Typography,
} from "@mui/material";
import EditOutlinedIcon from "@mui/icons-material/EditOutlined";
import SearchIcon from "@mui/icons-material/Search";
import api from "../../services/api";
import { useAuth } from "../../context/AuthContext";
import AdminOkvir, { sporociloNapake } from "./AdminOkvir";

const VELIKOST_STRANI = 10;
const EMAIL_VZOREC = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

// PU16: seznam uporabnikov z iskanjem in stranmi, urejanje profila in blokada računa.
export default function AdminUporabniki() {
    const { user: prijavljen, jeAdmin, logout } = useAuth();
    const navigate = useNavigate();
    const [uporabniki, setUporabniki] = useState([]);
    const [iskanje, setIskanje] = useState("");
    const [stran, setStran] = useState(0);
    const [steviloStrani, setSteviloStrani] = useState(0);
    const [nalaganje, setNalaganje] = useState(false);
    const [napaka, setNapaka] = useState("");
    const [uspeh, setUspeh] = useState("");
    const [obrazec, setObrazec] = useState(null);
    const [napakaObrazca, setNapakaObrazca] = useState("");
    const [shranjevanje, setShranjevanje] = useState(false);

    const pridobiUporabnike = useCallback(async () => {
        if (!jeAdmin) return;
        setNalaganje(true);
        setNapaka("");
        try {
            const odgovor = await api.get("/api/admin/uporabniki", {
                params: { q: iskanje, page: stran, size: VELIKOST_STRANI },
            });
            setUporabniki(odgovor.data.content || []);
            setSteviloStrani(odgovor.data.page?.totalPages || 0);
        } catch (err) {
            setNapaka(sporociloNapake(err, "Uporabnikov ni bilo mogoče naložiti."));
        } finally {
            setNalaganje(false);
        }
    }, [iskanje, stran, jeAdmin]);

    useEffect(() => {
        pridobiUporabnike();
    }, [pridobiUporabnike]);

    const odpriUrejanje = (u) => {
        setObrazec({
            id: u.id,
            username: u.username || "",
            email: u.email || "",
            vloga: u.vloga || "USER",
            blokiran: Boolean(u.blokiran),
            razlogBlokade: u.razlogBlokade || "",
            prvotnoIme: u.username,
        });
        setNapakaObrazca("");
        setUspeh("");
    };

    const spremeni = (polje) => (event) =>
        setObrazec({ ...obrazec, [polje]: event.target.value });

    const shrani = async () => {
        const username = obrazec.username.trim();
        const email = obrazec.email.trim();
        const razlogBlokade = obrazec.razlogBlokade.trim();
        if (!username) return setNapakaObrazca("Ime ne sme biti prazno.");
        if (!EMAIL_VZOREC.test(email)) return setNapakaObrazca("E-pošta ni veljavna.");
        if (obrazec.blokiran && !razlogBlokade) return setNapakaObrazca("Vnesi razlog blokade.");

        setShranjevanje(true);
        setNapakaObrazca("");
        try {
            await api.put(`/api/admin/uporabniki/${obrazec.id}`, {
                username,
                email,
                vloga: obrazec.vloga,
                blokiran: obrazec.blokiran,
                razlogBlokade: obrazec.blokiran ? razlogBlokade : null,
            });

            // Prijava je vezana na uporabniško ime: ob preimenovanju samega sebe je treba znova prijaviti.
            if (obrazec.id === prijavljen?.id && username !== obrazec.prvotnoIme) {
                logout();
                navigate("/prijava");
                return;
            }

            setObrazec(null);
            setUspeh(`Uporabnik ${username} je posodobljen.`);
            await pridobiUporabnike();
        } catch (err) {
            if (err.response?.status === 404) {
                setObrazec(null);
                setNapaka("Uporabnik ne obstaja več. Seznam je osvežen.");
                await pridobiUporabnike();
            } else {
                setNapakaObrazca(sporociloNapake(err, "Sprememb ni bilo mogoče shraniti."));
            }
        } finally {
            setShranjevanje(false);
        }
    };

    const jazSam = obrazec && obrazec.id === prijavljen?.id;

    return (
        <AdminOkvir zavihek="uporabniki">
            {napaka && <Alert severity="error" sx={{ mb: 2 }}>{napaka}</Alert>}
            {uspeh && <Alert severity="success" sx={{ mb: 2 }} onClose={() => setUspeh("")}>{uspeh}</Alert>}

            <Paper className="album-toolbar" elevation={0}>
                <TextField
                    fullWidth
                    size="small"
                    placeholder="Išči po uporabniškem imenu ali e-pošti ..."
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
                            <TableCell>Uporabniško ime</TableCell>
                            <TableCell>E-pošta</TableCell>
                            <TableCell>Vloga</TableCell>
                            <TableCell>Stanje</TableCell>
                            <TableCell align="right">Dejanja</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {nalaganje ? (
                            <TableRow><TableCell colSpan={6}>Nalaganje ...</TableCell></TableRow>
                        ) : uporabniki.length === 0 ? (
                            <TableRow><TableCell colSpan={6}>Ni najdenih uporabnikov.</TableCell></TableRow>
                        ) : uporabniki.map((u) => (
                            <TableRow key={u.id} hover>
                                <TableCell>{u.id}</TableCell>
                                <TableCell>{u.username}</TableCell>
                                <TableCell>{u.email}</TableCell>
                                <TableCell>
                                    <Chip size="small" label={u.vloga === "ADMIN" ? "Administrator" : "Uporabnik"}
                                          color={u.vloga === "ADMIN" ? "primary" : "default"} />
                                </TableCell>
                                <TableCell>
                                    {u.blokiran ? (
                                        <Tooltip title={u.razlogBlokade || ""}>
                                            <Chip size="small" label="Blokiran" color="error" />
                                        </Tooltip>
                                    ) : (
                                        <Chip size="small" label="Aktiven" color="success" variant="outlined" />
                                    )}
                                </TableCell>
                                <TableCell align="right">
                                    <Button size="small" startIcon={<EditOutlinedIcon />} onClick={() => odpriUrejanje(u)}>
                                        Uredi
                                    </Button>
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
                <DialogTitle>Uredi uporabnika</DialogTitle>
                {obrazec && (
                    <DialogContent>
                        <Stack spacing={2} sx={{ pt: 1 }}>
                            {napakaObrazca && <Alert severity="error">{napakaObrazca}</Alert>}
                            <TextField label="Uporabniško ime" value={obrazec.username}
                                       onChange={spremeni("username")} required fullWidth />
                            <TextField label="E-pošta" type="email" value={obrazec.email}
                                       onChange={spremeni("email")} required fullWidth />
                            <TextField select label="Vloga" value={obrazec.vloga} onChange={spremeni("vloga")} fullWidth>
                                <MenuItem value="USER">Uporabnik</MenuItem>
                                <MenuItem value="ADMIN">Administrator</MenuItem>
                            </TextField>
                            <FormControlLabel
                                control={
                                    <Switch
                                        checked={obrazec.blokiran}
                                        disabled={jazSam}
                                        onChange={(e) => setObrazec({ ...obrazec, blokiran: e.target.checked })}
                                        color="error"
                                    />
                                }
                                label={jazSam ? "Blokiran (samega sebe ni mogoče blokirati)" : "Blokiran"}
                            />
                            {obrazec.blokiran && (
                                <TextField label="Razlog blokade" value={obrazec.razlogBlokade}
                                           onChange={spremeni("razlogBlokade")} required fullWidth multiline minRows={2} />
                            )}
                            {obrazec.blokiran && (
                                <Typography variant="body2" color="text.secondary">
                                    Blokiran uporabnik se ne more prijaviti, njegovi objavljeni albumi pa niso več vidni.
                                </Typography>
                            )}
                        </Stack>
                    </DialogContent>
                )}
                <DialogActions sx={{ p: 2 }}>
                    <Button onClick={() => setObrazec(null)}>Prekliči</Button>
                    <Button variant="contained" onClick={shrani} disabled={shranjevanje}>Shrani</Button>
                </DialogActions>
            </Dialog>
        </AdminOkvir>
    );
}
