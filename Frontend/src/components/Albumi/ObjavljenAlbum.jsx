import React, { useEffect, useState } from "react";
import { Link, useParams } from "react-router";
import { Box, Button, Chip, Paper, Typography } from "@mui/material";
import ArrowBackIcon from "@mui/icons-material/ArrowBack";
import PublicIcon from "@mui/icons-material/Public";
import api from "../../services/api";
import AuthTopbar from "../Auth/AuthTopbar";
import AlbumPlatno from "./AlbumPlatno";
import "./Albumi.css";

// Javni ogled enega objavljenega albuma (samo branje, brez prijave).
export default function ObjavljenAlbum() {
    const { id } = useParams();
    const [album, setAlbum] = useState(null);
    const [stanje, setStanje] = useState("nalaganje"); // nalaganje | ok | ni | napaka

    useEffect(() => {
        let preklicano = false;
        setStanje("nalaganje");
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
        return () => {
            preklicano = true;
        };
    }, [id]);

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
                            <Chip icon={<PublicIcon />} label="Objavljen" color="success" /><Chip icon={<PublicIcon />} label="Objavljen" color="success" />
                        </Box>
                        <Box sx={{ mt: 3 }}>
                            <AlbumPlatno albumId={album.id} javno />
                        </Box>
                    </>
                )}
            </Box>
        </Box>
    );
}
