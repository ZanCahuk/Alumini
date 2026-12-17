import React, { useEffect, useMemo, useRef, useState } from "react";
import { Box, IconButton, Paper, Stack, Typography } from "@mui/material";
import ChevronLeftIcon from "@mui/icons-material/ChevronLeft";
import ChevronRightIcon from "@mui/icons-material/ChevronRight";
import api from "../../services/api";
import { slikaUrl } from "../../services/api";

// Isti logični dimenziji kot v urejevalniku (UrediAlbum.js).
const PLATNO_W = 1200;
const PLATNO_H = 800;

// Album ima strani (vsaka ima svoje platno); poglavje se začne na strani, ki ga ima nastavljenega.
// javno: bere iz javnega naslova, ki vrne samo objavljene albume (za zavihek "Objavljeni").
// skokNaStran (neobvezno): { stranId } odpre to stran, npr. ob kliku na poglavje. Vsak nov objekt sproži skok.
export default function AlbumPlatno({ albumId, javno = false, skokNaStran = null }) {
    const okvirRef = useRef(null);
    const [merilo, setMerilo] = useState(1);
    const [elementi, setElementi] = useState([]);
    const [nalaganje, setNalaganje] = useState(true);
    const [napaka, setNapaka] = useState(false);
    const [strani, setStrani] = useState(null); // null = še se nalaga
    const [poglavja, setPoglavja] = useState([]);
    const [indeks, setIndeks] = useState(0);

    const osnova = javno ? `/javno/albumi/${albumId}` : `/albumi/${albumId}`;

    // Strani in poglavja (poglavja so samo za oznako; če jih ni mogoče naložiti, se stran še vedno prikaže).
    useEffect(() => {
        let preklicano = false;
        setStrani(null);
        setIndeks(0);
        setNapaka(false);
        Promise.all([
            api.get(`${osnova}/strani`),
            api.get(`${osnova}/poglavja`).catch(() => ({ data: [] })),
        ])
            .then(([odgovorStrani, odgovorPoglavja]) => {
                if (preklicano) return;
                setPoglavja(odgovorPoglavja.data || []);
                setStrani(odgovorStrani.data || []);
            })
            .catch((error) => {
                console.error("Napaka pri nalaganju strani albuma:", error);
                if (preklicano) return;
                setStrani([]);
                setNapaka(true);
                setNalaganje(false);
            });
        return () => {
            preklicano = true;
        };
    }, [osnova]);

    // Skok na izbrano stran (npr. začetek poglavja), ko so strani naložene.
    useEffect(() => {
        if (!skokNaStran || !strani) return;
        const i = strani.findIndex((s) => s.id === skokNaStran.stranId);
        if (i >= 0) setIndeks(i);
    }, [skokNaStran, strani]);

    // Poglavje, v katerem je trenutna stran: zadnje, ki se je začelo na tej ali prejšnji strani.
    const oznakaPoglavja = useMemo(() => {
        if (!strani || poglavja.length === 0) return null;
        let poglavje = null;
        for (let i = 0; i <= indeks && i < strani.length; i++) {
            poglavje = poglavja.find((p) => p.id === strani[i].poglavjeId) || poglavje;
        }
        if (!poglavje) return { naslov: "Uvod", opis: null };
        const stars = poglavje.nadrejenoId ? poglavja.find((p) => p.id === poglavje.nadrejenoId) : null;
        return {
            naslov: stars ? `${stars.naslov} › ${poglavje.naslov}` : poglavje.naslov,
            opis: poglavje.opis || null,
        };
    }, [strani, poglavja, indeks]);

    // Merilo = širina okvirja / logična širina platna.
    useEffect(() => {
        const okvir = okvirRef.current;
        if (!okvir) return undefined;
        const opazovalec = new ResizeObserver(([vnos]) => {
            setMerilo(vnos.contentRect.width / PLATNO_W);
        });
        opazovalec.observe(okvir);
        return () => opazovalec.disconnect();
    }, []);

    useEffect(() => {
        if (strani === null || strani.length === 0) return undefined;
        let preklicano = false;
        setNalaganje(true);
        setNapaka(false);
        // Slike se naložijo prek slikaUrl(slikaId), zato seznam vseh slik ni potreben.
        api.get(`${osnova}/slike`, { params: { stranId: strani[indeks].id } })
            .then((odgovor) => {
                if (preklicano) return;
                setElementi(
                    (odgovor.data || []).map((p, i) => ({
                        key: i,
                        slikaId: p.slikaId,
                        x: p.x,
                        y: p.y,
                        w: p.width,
                        h: p.height,
                        rotation: p.rotation || 0,
                        z: p.zIndex,
                    }))
                );
            })
            .catch((error) => {
                console.error("Napaka pri nalaganju postavitve albuma:", error);
                if (!preklicano) setNapaka(true);
            })
            .finally(() => {
                if (!preklicano) setNalaganje(false);
            });
        return () => {
            preklicano = true;
        };
    }, [osnova, strani, indeks]);

    const sporocilo = nalaganje || strani === null
        ? "Nalaganje ..."
        : napaka
            ? "Postavitve albuma ni bilo mogoče naložiti."
            : elementi.length === 0
                ? (javno
                    ? "V tem albumu še ni slik."
                    : "V tem albumu še ni slik. Dodaj jih z gumbom »Uredi album«.")
                : null;

    return (
        <Box>
            {strani && strani.length > 0 && (
                <Stack direction="row" spacing={1} sx={{ mb: 1, alignItems: "center", flexWrap: "wrap" }}>
                    {strani.length > 1 && (
                        <IconButton size="small" aria-label="Prejšnja stran"
                            disabled={indeks <= 0} onClick={() => setIndeks(indeks - 1)}>
                            <ChevronLeftIcon />
                        </IconButton>
                    )}
                    <Typography variant="subtitle2">
                        Stran {indeks + 1} od {strani.length}
                    </Typography>
                    {strani.length > 1 && (
                        <IconButton size="small" aria-label="Naslednja stran"
                            disabled={indeks >= strani.length - 1} onClick={() => setIndeks(indeks + 1)}>
                            <ChevronRightIcon />
                        </IconButton>
                    )}
                                        {oznakaPoglavja && (
                        <Typography variant="subtitle2" color="text.secondary">
                            · {oznakaPoglavja.naslov}
                        </Typography>
                    )}
                </Stack>
            )}
            {oznakaPoglavja?.opis && (
                <Typography
                    variant="body2"
                    color="text.secondary"
                    sx={{ mb: 1, whiteSpace: "pre-wrap", wordBreak: "break-word" }}
                >
                    {oznakaPoglavja.opis}
                </Typography>
            )}
        <Paper
            ref={okvirRef}
            elevation={0}
            sx={{
                position: "relative",
                width: "100%",
                height: PLATNO_H * merilo,
                border: "1px solid",
                borderColor: "divider",
                overflow: "hidden",
            }}
        >
            <Box
                sx={{
                    position: "absolute",
                    top: 0,
                    left: 0,
                    width: PLATNO_W,
                    height: PLATNO_H,
                    transformOrigin: "0 0",
                    transform: `scale(${merilo})`,
                }}
            >
                {elementi.map((el) => (
                    <Box
                        key={el.key}
                        sx={{
                            position: "absolute",
                            left: el.x,
                            top: el.y,
                            width: el.w,
                            height: el.h,
                            zIndex: el.z,
                            transform: `rotate(${el.rotation}deg)`,
                            bgcolor: "background.paper",
                            borderRadius: 1,
                            boxShadow: 2,
                            overflow: "hidden",
                            userSelect: "none",
                        }}
                    >
                        <img
                            src={slikaUrl(el.slikaId)}
                            alt="Slika"
                            draggable={false}
                            style={{ width: "100%", height: "100%", objectFit: "cover", display: "block" }}
                        />
                    </Box>
                ))}
            </Box>

            {sporocilo && (
                <Box
                    sx={{
                        position: "absolute",
                        inset: 0,
                        display: "flex",
                        alignItems: "center",
                        justifyContent: "center",
                        p: 2,
                    }}
                >
                    <Typography color="text.secondary" sx={{ textAlign: "center" }}>
                        {sporocilo}
                    </Typography>
                </Box>
            )}
        </Paper>
        </Box>
    );
}