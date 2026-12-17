import React, { useEffect, useMemo, useState } from "react";
import { Link, useParams } from "react-router";
import {
    Box,
    Button,
    Chip,
    List,
    ListItemButton,
    ListItemText,
    Paper,
    Tab,
    Tabs,
    Typography,
} from "@mui/material";
import ArrowBackIcon from "@mui/icons-material/ArrowBack";
import PublicIcon from "@mui/icons-material/Public";
import api from "../../services/api";
import AuthTopbar from "../Auth/AuthTopbar";
import AlbumPlatno from "./AlbumPlatno";
import { CasovnicaPrikaz } from "./Casovnica";
import "./Albumi.css";

// Poglavja v vrstnem redu za seznam: vrhnje poglavje, takoj pod njim njegova podpoglavja.
const urediPoVrstnemRedu = (seznam) => [...seznam].sort((a, b) => a.vrstniRed - b.vrstniRed || a.id - b.id);

const seznamPoglavij = (poglavja) =>
    urediPoVrstnemRedu(poglavja.filter((p) => !p.nadrejenoId)).flatMap((p) => [
        { p, globina: 0 },
        ...urediPoVrstnemRedu(poglavja.filter((x) => x.nadrejenoId === p.id)).map((x) => ({ p: x, globina: 1 })),
    ]);

// Javni ogled enega objavljenega albuma (samo branje, brez prijave).
// Če ima album poglavja, sta na voljo zavihka »Album« (seznam poglavij in platno) in »Časovnica«.
export default function ObjavljenAlbum() {
    const { id } = useParams();
    const [album, setAlbum] = useState(null);
    const [stanje, setStanje] = useState("nalaganje"); // nalaganje | ok | ni | napaka
    const [poglavja, setPoglavja] = useState([]);
    const [strani, setStrani] = useState([]);
    const [zavihek, setZavihek] = useState("album"); // album | casovnica
    const [skokNaStran, setSkokNaStran] = useState(null);

    useEffect(() => {
        let preklicano = false;
        setStanje("nalaganje");
        setPoglavja([]);
        setStrani([]);
        setZavihek("album");
        setSkokNaStran(null);
        api.get(`/javno/albumi/${id}`)
            .then((odgovor) => {
                if (preklicano) return;
                setAlbum(odgovor.data);
                setStanje("ok");
            })
            .catch((error) => {
                if (preklicano) return;
                setStanje(error.response?.status === 404 ? "ni" : "napaka");
            });
        // Poglavja in strani so dodatek: če se ne naložijo, se album prikaže kot doslej (brez poglavij).
        Promise.all([api.get(`/javno/albumi/${id}/poglavja`), api.get(`/javno/albumi/${id}/strani`)])
            .then(([odgovorPoglavja, odgovorStrani]) => {
                if (preklicano) return;
                setPoglavja(odgovorPoglavja.data || []);
                setStrani(odgovorStrani.data || []);
            })
            .catch((error) => console.error("Napaka pri nalaganju poglavij:", error));
        return () => {
            preklicano = true;
        };
    }, [id]);

    const seznam = useMemo(() => seznamPoglavij(poglavja), [poglavja]);

    // Stran, na kateri se poglavje začne (null, če ni na nobeni strani).
    const zacetnaStran = (poglavjeId) => {
        const i = strani.findIndex((s) => s.poglavjeId === poglavjeId);
        return i >= 0 ? { stranId: strani[i].id, stevilka: i + 1 } : null;
    };

    const imaPoglavja = poglavja.length > 0;

    return (
        <Box className="album-page">
            <AuthTopbar aktivna="objavljeni" />
            <Box className="album-content">
                <Button component={Link} to="/objavljeni" startIcon={<ArrowBackIcon />} className="back-button">
                    Nazaj na objavljene albume
                </Button>

                {stanje === "nalaganje" && <Typography color="text.secondary">Nalaganje ...</Typography>}

                {(stanje === "ni" || stanje === "napaka") && (
                    <Paper className="no-albums" elevation={0}>
                        <Typography variant="h6">
                            {stanje === "ni" ? "Album ni na voljo" : "Albuma ni bilo mogoče naložiti"}
                        </Typography>
                        <Typography color="text.secondary">
                            {stanje === "ni"
                                ? "Album ne obstaja ali ni (več) objavljen."
                                : "Preveri, ali backend deluje, in poskusi znova."}
                        </Typography>
                    </Paper>
                )}

                {stanje === "ok" && album && (
                    <>
                        <Box className="detail-heading">
                            <Box>
                                <Typography variant="h4" className="album-title">{album.name}</Typography>
                                <Typography color="text.secondary">{album.description || "Brez opisa"}</Typography>
                            </Box>
                            <Chip icon={<PublicIcon />} label="Objavljen" color="success" />
                        </Box>

                        {imaPoglavja && (
                            <Tabs value={zavihek} onChange={(e, v) => setZavihek(v)} sx={{ mt: 2 }}>
                                <Tab value="album" label="Album" />
                                <Tab value="casovnica" label="Časovnica" />
                            </Tabs>
                        )}

                        {/* Platno ostane naloženo tudi na zavihku Časovnica, da se ob vrnitvi ohrani odprta stran. */}
                        <Box
                            sx={{
                                mt: 3,
                                display: zavihek === "album" ? "flex" : "none",
                                gap: 3,
                                alignItems: "flex-start",
                                flexDirection: { xs: "column", md: "row" },
                            }}
                        >
                            {imaPoglavja && (
                                <Paper
                                    elevation={0}
                                    sx={{
                                        width: { xs: "100%", md: 260 },
                                        flexShrink: 0,
                                        border: "1px solid",
                                        borderColor: "divider",
                                    }}
                                >
                                    <Typography variant="subtitle1" sx={{ px: 2, pt: 1.5, fontWeight: 600 }}>
                                        Poglavja
                                    </Typography>
                                    <List dense>
                                        {seznam.map(({ p, globina }) => {
                                            const stran = zacetnaStran(p.id);
                                            return (
                                                <ListItemButton
                                                    key={p.id}
                                                    disabled={!stran}
                                                    sx={{ pl: 2 + globina * 2 }}
                                                    onClick={() => setSkokNaStran({ stranId: stran.stranId })}
                                                >
                                                    <ListItemText
                                                        primary={p.naslov}
                                                        secondary={stran ? `stran ${stran.stevilka}` : "ni na nobeni strani"}
                                                        primaryTypographyProps={{ sx: { wordBreak: "break-word" } }}
                                                    />
                                                </ListItemButton>
                                            );
                                        })}
                                    </List>
                                </Paper>
                            )}
                            <Box sx={{ flexGrow: 1, minWidth: 0, width: "100%" }}>
                                <AlbumPlatno albumId={album.id} javno skokNaStran={skokNaStran} />
                            </Box>
                        </Box>

                        {zavihek === "casovnica" && (
                            <Box sx={{ mt: 3, maxWidth: 800 }}>
                                <CasovnicaPrikaz poglavja={poglavja} javno />
                            </Box>
                        )}
                    </>
                )}
            </Box>
        </Box>
    );
}
