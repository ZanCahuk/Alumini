import React, { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router";
import { Alert, Box, Button, Paper, Stack, Typography } from "@mui/material";
import ArrowBackIcon from "@mui/icons-material/ArrowBack";
import api from "../../services/api";



const oblikujDatum = (iso) => {
    const[leto, mesec, dan] = String(iso).slice(0,10).split("-");
    return `${Number(dan)}. ${Number(mesec)}. ${leto}`;
}; 

const oblikujObdobje = (p) => {
    if (!p.datumOd) return "";
    if (!p.datumDo || p.datumDo === p.datumOd) return oblikujDatum(p.datumOd);
    return `${oblikujDatum(p.datumOd)} – ${oblikujDatum(p.datumDo)}`;
};

// ISO datumi (YYYY-MM-DD) se pravilno razvrstijo že kot nizi.
const poZacetnemDatumu = (a, b) =>
    a.datumOd.localeCompare(b.datumOd) || a.vrstniRed - b.vrstniRed || a.id - b.id;

// Brez datuma: ohranimo vrstni red iz urejevalnika (poglavje, nato njegova podpoglavja).
const poVrstnemRedu = (a, b) => {
    const korenA = a.nadrejeno ?? a;
    const korenB = b.nadrejeno ?? b;
    return (
        korenA.vrstniRed - korenB.vrstniRed ||
        korenA.id - korenB.id ||
        (a.nadrejeno ? 1 : 0) - (b.nadrejeno ? 1 : 0) ||
        a.vrstniRed - b.vrstniRed ||
        a.id - b.id
    );
};

function Vnos({ poglavje, zadnji }) {
    const imaDatum = Boolean(poglavje.datumOd);
    const podpoglavje = Boolean(poglavje.nadrejeno);
    return (
        <Box sx={{ display: "flex", gap: 2 }}>
            {/* Navpična črta s krožcem */}
            <Box sx={{ display: "flex", flexDirection: "column", alignItems: "center", width: 16, flexShrink: 0 }}>
                <Box
                    sx={{
                        width: podpoglavje ? 10 : 14,
                        height: podpoglavje ? 10 : 14,
                        mt: 0.7,
                        borderRadius: "50%",
                        border: "2px solid",
                        borderColor: "primary.main",
                        bgcolor: imaDatum && !podpoglavje ? "primary.main" : "background.paper",
                    }}
                />
                {!zadnji && <Box sx={{ flexGrow: 1, width: 2, bgcolor: "divider", mt: 0.5 }} />}
            </Box>

            <Box sx={{ pb: zadnji ? 0 : 3, minWidth: 0 }}>
                {imaDatum && (
                    <Typography variant="body2" color="primary" sx={{ fontWeight: 600 }}>
                        {oblikujObdobje(poglavje)}
                    </Typography>
                )}
                <Typography variant={podpoglavje ? "subtitle1" : "h6"} sx={{ wordBreak: "break-word" }}>
                    {poglavje.naslov}
                </Typography>
                {podpoglavje && (
                    <Typography variant="caption" color="text.secondary">
                        Podpoglavje poglavja »{poglavje.nadrejeno.naslov}«
                    </Typography>
                )}
                {poglavje.opis && (
                    <Typography color="text.secondary" sx={{ mt: 0.5, wordBreak: "break-word" }}>
                        {poglavje.opis}
                    </Typography>
                )}
            </Box>
        </Box>
    );
}

// Časovnica za podan seznam poglavij (samo prikaz). Uporabljata jo stran /albumi/:id/casovnica
// in javni ogled objavljenega albuma (ObjavljenAlbum), ki poglavja naloži z javnega naslova.
export function CasovnicaPrikaz({ poglavja, javno = false }) {
    const { zDatumom, brezDatuma } = useMemo(() => {
        const poId = new Map(poglavja.map((p) => [p.id, p]));
        const opremljena = poglavja.map((p) => ({
            ...p,
            nadrejeno: p.nadrejenoId ? poId.get(p.nadrejenoId) ?? null : null,
        }));
        return {
            zDatumom: opremljena.filter((p) => p.datumOd).sort(poZacetnemDatumu),
            brezDatuma: opremljena.filter((p) => !p.datumOd).sort(poVrstnemRedu),
        };
    }, [poglavja]);

    if (poglavja.length === 0) {
        return (
            <Paper elevation={0} sx={{ p: 4, textAlign: "center", border: "1px dashed", borderColor: "divider" }}>
                <Typography variant="h6">Album še nima poglavij</Typography>
                {!javno && (
                    <Typography color="text.secondary">
                        Poglavja dodaš v urejanju albuma, časovnica pa se bo prikazala tukaj.
                    </Typography>
                )}
            </Paper>
        );
    }

    return (
        <>
            {zDatumom.length > 0 && (
                <Paper elevation={0} sx={{ p: 3, border: "1px solid", borderColor: "divider" }}>
                    {zDatumom.map((p, i) => (
                        <Vnos key={p.id} poglavje={p} zadnji={i === zDatumom.length - 1} />
                    ))}
                </Paper>
            )}

            {brezDatuma.length > 0 && (
                <Paper
                    elevation={0}
                    sx={{ p: 3, mt: zDatumom.length > 0 ? 3 : 0, border: "1px solid", borderColor: "divider" }}
                >
                    <Typography variant="h6" sx={{ mb: 2 }}>Brez datuma</Typography>
                    {brezDatuma.map((p, i) => (
                        <Vnos key={p.id} poglavje={p} zadnji={i === brezDatuma.length - 1} />
                    ))}
                </Paper>
            )}
        </>
    );
}

export default function Casovnica() {
    const { id } = useParams();
    const navigate = useNavigate();
    const [album, setAlbum] = useState(null);
    const [poglavja, setPoglavja] = useState([]);
    const [nalaganje, setNalaganje] = useState(true);
    const [napaka, setNapaka] = useState("");

    useEffect(() => {
        let preklicano = false;
        setNalaganje(true);
        setNapaka("");
        Promise.all([api.get(`/albumi/${id}`), api.get(`/albumi/${id}/poglavja`)])
            .then(([odgovorAlbum, odgovorPoglavja]) => {
                if (preklicano) return;
                setAlbum(odgovorAlbum.data);
                setPoglavja(odgovorPoglavja.data || []);
            })
            .catch((error) => {
                if (preklicano) return;
                console.error("Napaka pri nalaganju časovnice:", error);
                setNapaka(error?.response?.data?.message || "Časovnice ni bilo mogoče naložiti.");
            })
            .finally(() => {
                if (!preklicano) setNalaganje(false);
            });
        return () => {
            preklicano = true;
        };
    }, [id]);

    return (
        <Box sx={{ p: 3, maxWidth: 800, mx: "auto" }}>
            <Button startIcon={<ArrowBackIcon />} onClick={() => navigate(`/albumi/uredi/${id}`)}>
                Nazaj na urejanje albuma
            </Button>

            <Typography variant="h4" sx={{ mt: 1, mb: 3 }}>
                Časovnica albuma{album ? `: ${album.name}` : ""}
            </Typography>

            {napaka && <Alert severity="error" sx={{ mb: 2 }}>{napaka}</Alert>}

            {nalaganje ? (
                <Typography color="text.secondary">Nalaganje časovnice ...</Typography>
            ) : (
                !napaka && <CasovnicaPrikaz poglavja={poglavja} />
            )}
        </Box>
    );
}