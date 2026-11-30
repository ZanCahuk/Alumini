import React, { useEffect, useRef, useState } from "react";
import { Box, Paper, Typography } from "@mui/material";
import api from "../../services/api";
import { slikaUrl } from "../../services/api";

// Isti logični dimenziji kot v urejevalniku (UrediAlbum.js).
const PLATNO_W = 1200;
const PLATNO_H = 800;

// javno: bere iz javnega naslova, ki vrne samo objavljene albume (za zavihek "Objavljeni").
export default function AlbumPlatno({ albumId, javno = false }) {
    const okvirRef = useRef(null);
    const [merilo, setMerilo] = useState(1);
    const [elementi, setElementi] = useState([]);
    const [nalaganje, setNalaganje] = useState(true);
    const [napaka, setNapaka] = useState(false);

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
        let preklicano = false;
        setNalaganje(true);
        setNapaka(false);
        // Slike se naložijo prek slikaUrl(slikaId), zato seznam vseh slik ni potreben.
        const pot = javno ? `/javno/albumi/${albumId}/slike` : `/albumi/${albumId}/slike`;
        api.get(pot)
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
    }, [albumId, javno]);

    const sporocilo = nalaganje
        ? "Nalaganje ..."
        : napaka
            ? "Postavitve albuma ni bilo mogoče naložiti."
            : elementi.length === 0
                ? (javno
                    ? "V tem albumu še ni slik."
                    : "V tem albumu še ni slik. Dodaj jih z gumbom »Uredi album«.")
                : null;

    return (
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
    );
}