import React, { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router";
import {
    Alert,
    Box,
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogContentText,
    DialogTitle,
    FormControl,
    IconButton,
    InputLabel,
    MenuItem,
    Paper,
    Select,
    Stack,
    TextField,
    Typography,
} from "@mui/material";
import AddIcon from "@mui/icons-material/Add";
import ArrowDownwardIcon from "@mui/icons-material/ArrowDownward";
import ArrowUpwardIcon from "@mui/icons-material/ArrowUpward";
import ChevronLeftIcon from "@mui/icons-material/ChevronLeft";
import ChevronRightIcon from "@mui/icons-material/ChevronRight";
import DeleteIcon from "@mui/icons-material/Delete";
import EditIcon from "@mui/icons-material/Edit";
import ArrowBackIcon from "@mui/icons-material/ArrowBack";
import CloseIcon from "@mui/icons-material/Close";
import SaveIcon from "@mui/icons-material/Save";
import api from "../../services/api";
import { slikaUrl } from "../../services/api";
import TimelineIcon from "@mui/icons-material/Timeline";

// Logične dimenzije platna: shranjene koordinate so vedno v teh enotah,
// na zaslonu se platno samo skalira, zato je postavitev povsod enaka.
const PLATNO_W = 1200;
const PLATNO_H = 800;
// Najdaljša stranica slike, ko jo dodamo na platno (razmerje stranic ostane enako).
const PRIVZETA_VELIKOST = 240;
const MIN_VELIKOST = 60;

const omeji = (vrednost, min, max) => Math.min(Math.max(min, vrednost), max);

// Največja dolžina naslova poglavja (AC-01 / AC-02).
const NASLOV_MAX = 100;

const praznoPoglavje = (nadrejenoId = null) => ({
    id: null,
    nadrejenoId,
    naslov: "",
    opis: "",
    datumOd: "",
    datumDo: "",
    vrstniRed: null,
});

// Pretvori odgovor strežnika (postavitev ene površine) v elemente platna.
const izPostavitve = (postavitev, vseSlike) => {
    const poId = new Map(vseSlike.map((slika) => [slika.id, slika]));
    return (postavitev || [])
        .map((p, i) => ({
            key: i + 1,
            slika: poId.get(p.slikaId),
            x: p.x,
            y: p.y,
            w: p.width,
            h: p.height,
            rotation: p.rotation,
            z: p.zIndex,
        }))
        .filter((el) => el.slika);
};

const sporociloNapake = (error, privzeto) => error?.response?.data?.message || privzeto;

export default function UrediAlbum() {
    const { id } = useParams();
    const navigate = useNavigate();
    const okvirRef = useRef(null);
    const platnoRef = useRef(null);
    const akcija = useRef(null);
    const naslednjiKljuc = useRef(1);
    const naslednjiZ = useRef(1);

    const [album, setAlbum] = useState(null);
    const [slike, setSlike] = useState([]);
    const [naPlatnu, setNaPlatnu] = useState([]); // { key, slika, x, y, w, h, rotation, z }
    const [merilo, setMerilo] = useState(1);
    const [shranjevanje, setShranjevanje] = useState(false);
    const [sporocilo, setSporocilo] = useState(null);
    const [poglavja, setPoglavja] = useState([]);
    const [strani, setStrani] = useState([]); // { id, vrstniRed, poglavjeId }
    const [stranId, setStranId] = useState(null); // trenutno odprta stran
    const [oznaceno, setOznaceno] = useState(null); // poglavje, izbrano v seznamu
    const [zaBrisanjeStrani, setZaBrisanjeStrani] = useState(false);
    const [neshranjeno, setNeshranjeno] = useState(false);
    const [nalaganje, setNalaganje] = useState(false);
    const [urejanje, setUrejanje] = useState(null); // podatki poglavja v pogovornem oknu
    const [napakaPoglavja, setNapakaPoglavja] = useState(null);
    const [zaBrisanje, setZaBrisanje] = useState(null);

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

    // Zamenja vsebino platna (ob nalaganju ali menjavi poglavja).
    const nastaviPlatno = (elementi) => {
        naslednjiKljuc.current = elementi.reduce((m, el) => Math.max(m, el.key), 0) + 1;
        naslednjiZ.current = elementi.reduce((m, el) => Math.max(m, el.z), 0) + 1;
        setNaPlatnu(elementi);
        setNeshranjeno(false);
    };

    // Opozorilo brskalnika, če uporabnik zapusti stran z neshranjenimi spremembami.
    useEffect(() => {
        if (!neshranjeno) return undefined;
        const opozori = (event) => {
            event.preventDefault();
            event.returnValue = "";
        };
        window.addEventListener("beforeunload", opozori);
        return () => window.removeEventListener("beforeunload", opozori);
    }, [neshranjeno]);

    // Naložimo album, vse slike, poglavja, strani in postavitev prve strani.
    useEffect(() => {
        let preklicano = false;
        Promise.all([
            api.get(`/albumi/${id}`),
            api.get(`/albumi/${id}/razpolozljive-slike`),
            api.get(`/albumi/${id}/poglavja`),
            api.get(`/albumi/${id}/strani`),
        ])
            .then(async ([odgovorAlbum, odgovorSlike, odgovorPoglavja, odgovorStrani]) => {
                const vseStrani = odgovorStrani.data || [];
                const prva = vseStrani[0];
                const odgovorPostavitev = await api.get(`/albumi/${id}/slike`, {
                    params: prva ? { stranId: prva.id } : {},
                });
                if (preklicano) return;
                const vseSlike = odgovorSlike.data || [];
                setAlbum(odgovorAlbum.data);
                setSlike(vseSlike);
                setPoglavja(odgovorPoglavja.data || []);
                setStrani(vseStrani);
                setStranId(prva ? prva.id : null);
                nastaviPlatno(izPostavitve(odgovorPostavitev.data, vseSlike));
            })
            .catch((error) => {
                console.error("Napaka pri nalaganju urejevalnika:", error);
                setSporocilo({ severity: "error", text: "Podatkov ni bilo mogoče naložiti." });
            });
        return () => {
            preklicano = true;
        };
    }, [id]);

    const potrdiZavrzitev = () =>
        !neshranjeno || window.confirm("Imate neshranjene spremembe postavitve. Jih želite zavreči?");

    const posodobiElement = (kljuc, spremembe) => {
        setNaPlatnu((trenutni) =>
            trenutni.map((el) => (el.key === kljuc ? { ...el, ...spremembe } : el))
        );
    };

    // Razmerje stranic (širina / višina) prebere brskalnik iz same slike, ker ga backend ne hrani.
    const izmeriRazmerje = (slika) =>
        new Promise((resolve) => {
            const img = new Image();
            img.onload = () => resolve(img.naturalWidth / img.naturalHeight || 1);
            img.onerror = () => resolve(1);
            img.src = slikaUrl(slika.id);
        });

    const dodajNaPlatno = async (slika) => {
        const razmerje = await izmeriRazmerje(slika);
        const w = razmerje >= 1 ? PRIVZETA_VELIKOST : PRIVZETA_VELIKOST * razmerje;
        const h = razmerje >= 1 ? PRIVZETA_VELIKOST / razmerje : PRIVZETA_VELIKOST;
        setNeshranjeno(true);
        const kljuc = naslednjiKljuc.current++;
        const zamik = ((kljuc - 1) % 8) * 20;
        setNaPlatnu((trenutni) => [
            ...trenutni,
            {
                key: kljuc,
                slika,
                x: 20 + zamik,
                y: 20 + zamik,
                w,
                h,
                rotation: 0,
                z: naslednjiZ.current++,
            },
        ]);
    };

    const odstraniSNaPlatna = (kljuc) => {
        setNeshranjeno(true);
        setNaPlatnu((trenutni) => trenutni.filter((el) => el.key !== kljuc));
    };

    const zacniPremik = (event, element) => {
        event.currentTarget.setPointerCapture(event.pointerId);
        const okvir = event.currentTarget.getBoundingClientRect();
        akcija.current = {
            tip: "premik",
            key: element.key,
            odmikX: (event.clientX - okvir.left) / merilo,
            odmikY: (event.clientY - okvir.top) / merilo,
        };
        posodobiElement(element.key, { z: naslednjiZ.current++ });
    };

    const zacniSpremembo = (event, element) => {
        event.stopPropagation();
        event.currentTarget.setPointerCapture(event.pointerId);
        akcija.current = {
            tip: "velikost",
            key: element.key,
            zacetekX: event.clientX,
            zacetekY: event.clientY,
            zacetnaW: element.w,
            zacetnaH: element.h,
            x: element.x,
            y: element.y,
        };
        posodobiElement(element.key, { z: naslednjiZ.current++ });
    };

    const gibanje = (event) => {
        const a = akcija.current;
        if (!a || !platnoRef.current) return;
        const platno = platnoRef.current.getBoundingClientRect();
        setNeshranjeno(true);

        if (a.tip === "premik") {
            setNaPlatnu((trenutni) =>
                trenutni.map((el) => {
                    if (el.key !== a.key) return el;
                    const x = omeji((event.clientX - platno.left) / merilo - a.odmikX, 0, PLATNO_W - el.w);
                    const y = omeji((event.clientY - platno.top) / merilo - a.odmikY, 0, PLATNO_H - el.h);
                    return { ...el, x, y };
                })
            );
        } else {
            const w = omeji(a.zacetnaW + (event.clientX - a.zacetekX) / merilo, MIN_VELIKOST, PLATNO_W - a.x);
            const h = omeji(a.zacetnaH + (event.clientY - a.zacetekY) / merilo, MIN_VELIKOST, PLATNO_H - a.y);
            posodobiElement(a.key, { w, h });
        }
    };

    const konecAkcije = () => {
        akcija.current = null;
    };

    const parametriStrani = (id) => (id ? { stranId: id } : {});

    const naloziStran = async (novaStranId) => {
        setNalaganje(true);
        setSporocilo(null);
        try {
            const odgovor = await api.get(`/albumi/${id}/slike`, { params: parametriStrani(novaStranId) });
            nastaviPlatno(izPostavitve(odgovor.data, slike));
            setStranId(novaStranId);
        } catch (error) {
            console.error("Napaka pri nalaganju strani:", error);
            setSporocilo({ severity: "error", text: sporociloNapake(error, "Strani ni bilo mogoče naložiti.") });
        } finally {
            setNalaganje(false);
        }
    };

    const izberiStran = (novaStranId) => {
        if (novaStranId === stranId || nalaganje) return;
        if (!potrdiZavrzitev()) return;
        naloziStran(novaStranId);
    };

    // Klik na poglavje odpre stran, na kateri se začne (če jo ima).
    const izberiPoglavje = (poglavje) => {
        setOznaceno(poglavje.id);
        const stran = strani.find((s) => s.poglavjeId === poglavje.id);
        if (stran) izberiStran(stran.id);
    };

    const osveziStrani = async () => {
        const odgovor = await api.get(`/albumi/${id}/strani`);
        const nove = odgovor.data || [];
        setStrani(nove);
        return nove;
    };

    const napakaStrani = (error, privzeto) =>
        setSporocilo({ severity: "error", text: sporociloNapake(error, privzeto) });

    const dodajStran = async () => {
        if (nalaganje || !potrdiZavrzitev()) return;
        try {
            const odgovor = await api.post(`/albumi/${id}/strani`);
            await osveziStrani();
            await naloziStran(odgovor.data.id);
        } catch (error) {
            console.error("Napaka pri dodajanju strani:", error);
            napakaStrani(error, "Strani ni bilo mogoče dodati.");
        }
    };

    const premakniStran = async (smer) => {
        const i = strani.findIndex((s) => s.id === stranId);
        const j = i + smer;
        if (i < 0 || j < 0 || j >= strani.length) return;
        const idji = strani.map((s) => s.id);
        [idji[i], idji[j]] = [idji[j], idji[i]];
        try {
            const odgovor = await api.put(`/albumi/${id}/strani/vrstni-red`, idji);
            setStrani(odgovor.data || []);
        } catch (error) {
            console.error("Napaka pri premiku strani:", error);
            napakaStrani(error, "Vrstnega reda strani ni bilo mogoče spremeniti.");
        }
    };

    const izbrisiStran = async () => {
        setZaBrisanjeStrani(false);
        const i = strani.findIndex((s) => s.id === stranId);
        try {
            await api.delete(`/albumi/${id}/strani/${stranId}`);
            const nove = await osveziStrani();
            await naloziStran(nove[Math.min(i, nove.length - 1)].id);
        } catch (error) {
            console.error("Napaka pri brisanju strani:", error);
            napakaStrani(error, "Strani ni bilo mogoče izbrisati.");
        }
    };

    // Nastavi poglavje, ki se začne na trenutni strani (null = nobeno).
    const nastaviPoglavjeStrani = async (poglavjeId) => {
        try {
            await api.put(`/albumi/${id}/strani/${stranId}`, { poglavjeId });
            await osveziStrani();
        } catch (error) {
            console.error("Napaka pri nastavitvi poglavja strani:", error);
            napakaStrani(error, "Poglavja ni bilo mogoče nastaviti.");
        }
    };

    const osveziPoglavja = async () => {
        const odgovor = await api.get(`/albumi/${id}/poglavja`);
        setPoglavja(odgovor.data || []);
    };

    const sosedi = (p) =>
        poglavja
            .filter((x) => (x.nadrejenoId ?? null) === (p.nadrejenoId ?? null))
            .sort((a, b) => a.vrstniRed - b.vrstniRed || a.id - b.id);

    const telesoPoglavja = (p, vrstniRed) => ({
        nadrejenoId: p.nadrejenoId ?? null,
        naslov: p.naslov,
        opis: p.opis || null,
        datumOd: p.datumOd || null,
        datumDo: p.datumDo || null,
        vrstniRed,
    });

    const odpriPoglavje = (poglavje) => {
        setNapakaPoglavja(null);
        setUrejanje({
            ...poglavje,
            opis: poglavje.opis || "",
            datumOd: poglavje.datumOd || "",
            datumDo: poglavje.datumDo || "",
        });
    };

    const shraniPoglavje = async () => {
        const naslov = urejanje.naslov.trim();
        if (!naslov || naslov.length > NASLOV_MAX) {
            setNapakaPoglavja(`Naslov je obvezen in lahko vsebuje največ ${NASLOV_MAX} znakov.`);
            return;
        }
        if (urejanje.datumOd && urejanje.datumDo && urejanje.datumDo < urejanje.datumOd) {
            setNapakaPoglavja("Končni datum ne sme biti pred začetnim.");
            return;
        }
        const telo = {
            nadrejenoId: urejanje.nadrejenoId ?? null,
            naslov,
            opis: urejanje.opis.trim() || null,
            datumOd: urejanje.datumOd || null,
            datumDo: urejanje.datumDo || null,
            vrstniRed: urejanje.id ? urejanje.vrstniRed : null,
        };
        try {
            if (urejanje.id) {
                await api.put(`/albumi/${id}/poglavja/${urejanje.id}`, telo);
            } else {
                await api.post(`/albumi/${id}/poglavja`, telo);
            }
            await osveziPoglavja();
            setUrejanje(null);
        } catch (error) {
            console.error("Napaka pri shranjevanju poglavja:", error);
            setNapakaPoglavja(sporociloNapake(error, "Poglavja ni bilo mogoče shraniti."));
        }
    };

    const premakniPoglavje = async (p, smer) => {
        const skupina = sosedi(p);
        const i = skupina.findIndex((x) => x.id === p.id);
        const j = i + smer;
        if (j < 0 || j >= skupina.length) return;
        [skupina[i], skupina[j]] = [skupina[j], skupina[i]];
        try {
            await Promise.all(
                skupina.map((x, indeks) =>
                    x.vrstniRed === indeks
                        ? null
                        : api.put(`/albumi/${id}/poglavja/${x.id}`, telesoPoglavja(x, indeks))
                )
            );
            await osveziPoglavja();
        } catch (error) {
            console.error("Napaka pri spremembi vrstnega reda:", error);
            setSporocilo({ severity: "error", text: sporociloNapake(error, "Vrstnega reda ni bilo mogoče spremeniti.") });
        }
    };

    const izbrisiPoglavje = async () => {
        const p = zaBrisanje;
        setZaBrisanje(null);
        try {
            await api.delete(`/albumi/${id}/poglavja/${p.id}`);
            await osveziPoglavja();
            await osveziStrani(); // stran, na kateri se je poglavje začelo, ostane brez poglavja
            if (oznaceno === p.id) setOznaceno(null);
        } catch (error) {
            console.error("Napaka pri brisanju poglavja:", error);
            setSporocilo({ severity: "error", text: sporociloNapake(error, "Poglavja ni bilo mogoče izbrisati.") });
        }
    };

    // Poglavja in podpoglavja v vrstnem redu za prikaz (podpoglavja zamaknjena pod starša).
    const seznamPoglavij = useMemo(() => {
        const urejeno = (arr) => [...arr].sort((a, b) => a.vrstniRed - b.vrstniRed || a.id - b.id);
        const vrhnja = urejeno(poglavja.filter((p) => !p.nadrejenoId));
        return vrhnja.flatMap((p) => [
            { p, globina: 0 },
            ...urejeno(poglavja.filter((x) => x.nadrejenoId === p.id)).map((x) => ({ p: x, globina: 1 })),
        ]);
    }, [poglavja]);

    const indeksStrani = strani.findIndex((s) => s.id === stranId);
    const trenutnaStran = indeksStrani >= 0 ? strani[indeksStrani] : null;
    const stevilkaStrani = (poglavjeId) => strani.findIndex((s) => s.poglavjeId === poglavjeId) + 1;

    // Poglavje, v katerem je trenutna stran: zadnje, ki se je začelo na tej ali prejšnji strani.
    // Strani pred prvim poglavjem spadajo v »Uvod« (null).
    const aktivnoPoglavje = useMemo(() => {
        let najdeno = null;
        for (let i = 0; i <= indeksStrani; i++) {
            const poglavje = poglavja.find((p) => p.id === strani[i].poglavjeId);
            if (poglavje) najdeno = poglavje;
        }
        return najdeno;
    }, [strani, poglavja, indeksStrani]);

    // Ob menjavi strani seznam poglavij označi poglavje, v katerem je stran.
    useEffect(() => {
        setOznaceno(aktivnoPoglavje ? aktivnoPoglavje.id : null);
    }, [stranId, strani]); // eslint-disable-line react-hooks/exhaustive-deps

    const shrani = async () => {
        setShranjevanje(true);
        setSporocilo(null);
        // Vrstni red kopiranja po z-indeksu, da se shrani čist zIndex 0..n-1.
        const postavitev = [...naPlatnu]
            .sort((a, b) => a.z - b.z)
            .map((el, i) => ({
                slikaId: el.slika.id,
                x: el.x,
                y: el.y,
                width: el.w,
                height: el.h,
                rotation: el.rotation ?? 0,
                zIndex: i,
            }));
        try {
            await api.put(`/albumi/${id}/slike`, postavitev, { params: parametriStrani(stranId) });
            setNeshranjeno(false);
            setSporocilo({ severity: "success", text: "Postavitev je shranjena." });
        } catch (error) {
            console.error("Napaka pri shranjevanju postavitve:", error);
            setSporocilo({ severity: "error", text: "Postavitve ni bilo mogoče shraniti." });
        } finally {
            setShranjevanje(false);
        }
    };

    return (
        <Box sx={{ p: 3 }}>
            <Button startIcon={<ArrowBackIcon />} onClick={() => potrdiZavrzitev() && navigate("/albumi")}>
                Nazaj na albume
            </Button>
            <Stack direction="row" sx={{ mt: 1, mb: 2, justifyContent: "space-between", alignItems: "center" }}>
                <Typography variant="h4">
                    Urejanje albuma{album ? `: ${album.name}` : ""}
                </Typography>
                <Stack direction="row" spacing={1}>
                 <Button
                    variant="outlined"
                    startIcon={<TimelineIcon />}
                    onClick={() => potrdiZavrzitev() && navigate(`/albumi/${id}/casovnica`)}
                    >
                    Časovnica
                </Button>
                <Button
                    variant="contained"
                    startIcon={<SaveIcon />}
                    onClick={shrani}
                    disabled={shranjevanje || nalaganje}
                 >
                    {shranjevanje ? "Shranjujem ..." : "Shrani postavitev"}
                </Button>
                </Stack>
            </Stack>

            {sporocilo && (
                <Alert severity={sporocilo.severity} sx={{ mb: 2 }} onClose={() => setSporocilo(null)}>
                    {sporocilo.text}
                </Alert>
            )}

            <Box sx={{ display: "flex", gap: 2, alignItems: "flex-start" }}>
                {/* Levo: poglavja in vse moje slike */}
                <Stack spacing={2} sx={{ width: 300, flexShrink: 0 }}>
                <Paper elevation={0} sx={{ p: 2, border: "1px solid", borderColor: "divider" }}>
                    <Stack direction="row" sx={{ justifyContent: "space-between", alignItems: "center", mb: 1 }}>
                        <Typography variant="h6">Poglavja</Typography>
                        <Button
                            size="small"
                            startIcon={<AddIcon />}
                            onClick={() => odpriPoglavje(praznoPoglavje())}
                        >
                            Poglavje
                        </Button>
                    </Stack>
                    {seznamPoglavij.map(({ p, globina }) => {
                        const jeIzbrano = p.id === oznaceno;
                        const skupina = sosedi(p);
                        const mesto = skupina.findIndex((x) => x.id === p.id);
                        const stran = stevilkaStrani(p.id);
                        return (
                            <Box key={p.id} sx={{ pl: globina * 2 }}>
                                <Box
                                    onClick={() => izberiPoglavje(p)}
                                    sx={{
                                        px: 1,
                                        py: 0.5,
                                        borderRadius: 1,
                                        cursor: "pointer",
                                        bgcolor: jeIzbrano ? "action.selected" : "transparent",
                                        "&:hover": { bgcolor: "action.hover" },
                                    }}
                                >
                                    <Typography noWrap sx={{ fontWeight: jeIzbrano ? 600 : 400 }}>
                                        {p.naslov}
                                    </Typography>
                                    <Typography variant="caption" color="text.secondary" component="div">
                                        {stran ? `stran ${stran}` : "ni še na nobeni strani"}
                                    </Typography>
                                    {p.datumOd && (
                                        <Typography variant="caption" color="text.secondary">
                                            {p.datumOd}{p.datumDo ? ` – ${p.datumDo}` : ""}
                                        </Typography>
                                    )}
                                </Box>
                                {jeIzbrano && (
                                    <Stack direction="row" sx={{ px: 0.5 }}>
                                        <IconButton size="small" aria-label="Premakni gor" disabled={mesto <= 0}
                                            onClick={() => premakniPoglavje(p, -1)}>
                                            <ArrowUpwardIcon fontSize="small" />
                                        </IconButton>
                                        <IconButton size="small" aria-label="Premakni dol" disabled={mesto >= skupina.length - 1}
                                            onClick={() => premakniPoglavje(p, 1)}>
                                            <ArrowDownwardIcon fontSize="small" />
                                        </IconButton>
                                        <IconButton size="small" aria-label="Uredi poglavje"
                                            onClick={() => odpriPoglavje(p)}>
                                            <EditIcon fontSize="small" />
                                        </IconButton>
                                        {!p.nadrejenoId && (
                                            <IconButton size="small" aria-label="Dodaj podpoglavje"
                                                onClick={() => odpriPoglavje(praznoPoglavje(p.id))}>
                                                <AddIcon fontSize="small" />
                                            </IconButton>
                                        )}
                                        <IconButton size="small" aria-label="Izbriši poglavje"
                                            onClick={() => setZaBrisanje(p)}>
                                            <DeleteIcon fontSize="small" />
                                        </IconButton>
                                    </Stack>
                                )}
                            </Box>
                        );
                    })}
                    {seznamPoglavij.length === 0 && (
                        <Typography variant="body2" color="text.secondary">Album še nima poglavij.</Typography>
                    )}
                </Paper>
                <Paper
                    elevation={0}
                    sx={{ p: 2, border: "1px solid", borderColor: "divider", maxHeight: 640, overflowY: "auto" }}
                >
                    <Typography variant="h6" sx={{ mb: 0.5 }}>Moje slike</Typography>
                    <Typography variant="caption" color="text.secondary">
                        Dvojni klik doda sliko v album.
                    </Typography>
                    <Box sx={{ display: "grid", gridTemplateColumns: "repeat(2, 1fr)", gap: 1.5, mt: 2 }}>
                        {slike.map((slika) => (
                            <Box
                                key={slika.id}
                                onDoubleClick={() => dodajNaPlatno(slika)}
                                title={slika.name}
                                sx={{
                                    position: "relative",
                                    aspectRatio: "1 / 1",
                                    bgcolor: "action.hover",
                                    border: "1px solid",
                                    borderColor: "divider",
                                    borderRadius: 1,
                                    overflow: "hidden",
                                    cursor: "pointer",
                                    userSelect: "none",
                                    "&:hover": { borderColor: "primary.main" },
                                }}
                            >
                                <img
                                    src={slikaUrl(slika.id)}
                                    alt={slika.name || "Slika"}
                                    loading="lazy"
                                    draggable={false}
                                    style={{ width: "100%", height: "100%", objectFit: "cover", display: "block" }}
                                />
                                <Typography
                                    variant="caption"
                                    noWrap
                                    sx={{
                                        position: "absolute",
                                        left: 0,
                                        right: 0,
                                        bottom: 0,
                                        px: 0.5,
                                        color: "common.white",
                                        bgcolor: "rgba(0,0,0,0.5)",
                                    }}
                                >
                                    {slika.name}
                                </Typography>
                            </Box>
                        ))}
                    </Box>
                    {slike.length === 0 && (
                        <Typography color="text.secondary" sx={{ mt: 2 }}>Ni slik.</Typography>
                    )}
                </Paper>
                </Stack>

                {/* Desno: strani albuma in okvir, ki se prilagodi širini; v njem skaliran platno */}
                <Box sx={{ flexGrow: 1, minWidth: 0 }}>
                <Stack direction="row" spacing={1} sx={{ mb: 1, alignItems: "center", flexWrap: "wrap", rowGap: 1 }}>
                    <Typography variant="subtitle2" color="text.secondary">Strani:</Typography>
                    {strani.map((s, i) => (
                        <Button
                            key={s.id}
                            size="small"
                            variant={s.id === stranId ? "contained" : "outlined"}
                            onClick={() => izberiStran(s.id)}
                            sx={{ minWidth: 36 }}
                        >
                            {i + 1}
                        </Button>
                    ))}
                    <Button size="small" startIcon={<AddIcon />} onClick={dodajStran} disabled={nalaganje}>
                        Stran
                    </Button>
                </Stack>
                {trenutnaStran && (
                    <Stack direction="row" spacing={1} sx={{ mb: 1, alignItems: "center", flexWrap: "wrap", rowGap: 1 }}>
                        <Typography variant="subtitle1">
                            Stran {indeksStrani + 1} od {strani.length}
                        </Typography>
                        <IconButton size="small" aria-label="Premakni stran nazaj"
                            disabled={indeksStrani <= 0} onClick={() => premakniStran(-1)}>
                            <ChevronLeftIcon fontSize="small" />
                        </IconButton>
                        <IconButton size="small" aria-label="Premakni stran naprej"
                            disabled={indeksStrani >= strani.length - 1} onClick={() => premakniStran(1)}>
                            <ChevronRightIcon fontSize="small" />
                        </IconButton>
                        <IconButton size="small" aria-label="Izbriši stran"
                            disabled={strani.length <= 1} onClick={() => setZaBrisanjeStrani(true)}>
                            <DeleteIcon fontSize="small" />
                        </IconButton>
                        <FormControl size="small" sx={{ minWidth: 240 }}>
                            <InputLabel id="zacetek-poglavja-label">Poglavje se začne na tej strani</InputLabel>
                            <Select
                                labelId="zacetek-poglavja-label"
                                label="Poglavje se začne na tej strani"
                                value={trenutnaStran.poglavjeId ?? ""}
                                onChange={(e) => nastaviPoglavjeStrani(e.target.value === "" ? null : e.target.value)}
                            >
                                <MenuItem value="">(nobeno)</MenuItem>
                                {seznamPoglavij.map(({ p, globina }) => {
                                    const drugje = stevilkaStrani(p.id);
                                    return (
                                        <MenuItem key={p.id} value={p.id}>
                                            {globina ? "– " : ""}{p.naslov}
                                            {drugje && drugje !== indeksStrani + 1 ? ` (stran ${drugje})` : ""}
                                        </MenuItem>
                                    );
                                })}
                            </Select>
                        </FormControl>
                    </Stack>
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
                        ref={platnoRef}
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
                        <Typography variant="overline" color="text.secondary" sx={{ position: "absolute", top: 8, right: 16 }}>
                            {aktivnoPoglavje ? aktivnoPoglavje.naslov : "Uvod"}
                        </Typography>
                        {naPlatnu.map((el) => (
                            <Box
                                key={el.key}
                                onPointerDown={(event) => zacniPremik(event, el)}
                                onPointerMove={gibanje}
                                onPointerUp={konecAkcije}
                                onPointerCancel={konecAkcije}
                                sx={{
                                    position: "absolute",
                                    left: el.x,
                                    top: el.y,
                                    width: el.w,
                                    height: el.h,
                                    zIndex: el.z,
                                    bgcolor: "background.paper",
                                    border: "1px solid",
                                    borderColor: "primary.main",
                                    borderRadius: 1,
                                    boxShadow: 2,
                                    cursor: "grab",
                                    touchAction: "none",
                                    userSelect: "none",
                                    overflow: "hidden",
                                    "&:active": { cursor: "grabbing" },
                                }}
                            >
                                <IconButton
                                    size="small"
                                    aria-label="Odstrani iz albuma"
                                    onPointerDown={(event) => event.stopPropagation()}
                                    onClick={() => odstraniSNaPlatna(el.key)}
                                    sx={{
                                        position: "absolute",
                                        top: 2,
                                        right: 2,
                                        zIndex: 1,
                                        bgcolor: "rgba(255,255,255,0.85)",
                                        "&:hover": { bgcolor: "common.white" },
                                    }}
                                >
                                    <CloseIcon fontSize="small" />
                                </IconButton>
                                <img
                                    src={slikaUrl(el.slika.id)}
                                    alt={el.slika.name || "Slika"}
                                    draggable={false}
                                    style={{
                                        width: "100%",
                                        height: "100%",
                                        objectFit: "cover",
                                        display: "block",
                                        pointerEvents: "none",
                                    }}
                                />

                                <Box
                                    onPointerDown={(event) => zacniSpremembo(event, el)}
                                    aria-label="Spremeni velikost"
                                    sx={{
                                        position: "absolute",
                                        right: 0,
                                        bottom: 0,
                                        width: 20,
                                        height: 20,
                                        zIndex: 1,
                                        cursor: "nwse-resize",
                                        background: "linear-gradient(135deg, transparent 50%, rgba(255,255,255,0.9) 50%)",
                                        filter: "drop-shadow(0 0 1px rgba(0,0,0,0.8))",
                                    }}
                                />
                            </Box>
                        ))}
                    </Box>
                </Paper>
                </Box>
            </Box>

            <Dialog open={Boolean(urejanje)} onClose={() => setUrejanje(null)} fullWidth maxWidth="sm">
                <DialogTitle>
                    {urejanje?.id
                        ? "Uredi poglavje"
                        : urejanje?.nadrejenoId
                            ? "Novo podpoglavje"
                            : "Novo poglavje"}
                </DialogTitle>
                <DialogContent>
                    <Stack spacing={2} sx={{ mt: 1 }}>
                        {napakaPoglavja && <Alert severity="error">{napakaPoglavja}</Alert>}
                        <TextField
                            label="Naslov"
                            value={urejanje?.naslov || ""}
                            onChange={(e) => setUrejanje({ ...urejanje, naslov: e.target.value })}
                            slotProps={{ htmlInput: { maxLength: NASLOV_MAX } }}
                            required
                            autoFocus
                        />
                        <TextField
                            label="Opis"
                            value={urejanje?.opis || ""}
                            onChange={(e) => setUrejanje({ ...urejanje, opis: e.target.value })}
                            multiline
                            minRows={2}
                        />
                        <Stack direction="row" spacing={2}>
                            <TextField
                                label="Od"
                                type="date"
                                value={urejanje?.datumOd || ""}
                                onChange={(e) => setUrejanje({ ...urejanje, datumOd: e.target.value })}
                                slotProps={{ inputLabel: { shrink: true } }}
                                fullWidth
                            />
                            <TextField
                                label="Do"
                                type="date"
                                value={urejanje?.datumDo || ""}
                                onChange={(e) => setUrejanje({ ...urejanje, datumDo: e.target.value })}
                                slotProps={{ inputLabel: { shrink: true } }}
                                fullWidth
                            />
                        </Stack>
                    </Stack>
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setUrejanje(null)}>Prekliči</Button>
                    <Button variant="contained" onClick={shraniPoglavje}>Shrani</Button>
                </DialogActions>
            </Dialog>

            <Dialog open={zaBrisanjeStrani} onClose={() => setZaBrisanjeStrani(false)}>
                <DialogTitle>Izbris strani</DialogTitle>
                <DialogContent>
                    <DialogContentText>
                        Ali res želite izbrisati stran {indeksStrani + 1}? Izbrišejo se postavitve slik na njej;
                        same slike ostanejo med vašimi slikami.
                    </DialogContentText>
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setZaBrisanjeStrani(false)}>Prekliči</Button>
                    <Button color="error" variant="contained" onClick={izbrisiStran}>Izbriši</Button>
                </DialogActions>
            </Dialog>

            <Dialog open={Boolean(zaBrisanje)} onClose={() => setZaBrisanje(null)}>
                <DialogTitle>Izbris poglavja</DialogTitle>
                <DialogContent>
                    <DialogContentText>
                        Ali res želite izbrisati poglavje »{zaBrisanje?.naslov}«? Strani albuma ostanejo, le
                        da se na njih poglavje ne začne več.
                    </DialogContentText>
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setZaBrisanje(null)}>Prekliči</Button>
                    <Button color="error" variant="contained" onClick={izbrisiPoglavje}>Izbriši</Button>
                </DialogActions>
            </Dialog>
        </Box>
    );
}