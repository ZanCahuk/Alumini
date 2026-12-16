import React from "react";
import { Routes, Route } from "react-router";
import ZasebnaStran from "./ZasebnaStran";
import Login from "../Auth/Login";
import Profile from "../Auth/Profile";
import DodajSliko from "../Slike/DodajSliko";
import UrediSliko from "../Slike/UrediSliko";
import Slike from "../Slike/Slike";
import Albumi from "../Albumi/Albumi";
import UrediAlbum from "../Albumi/UrediAlbum";
import Objavljeni from "../Albumi/Objavljeni";
import ObjavljenAlbum from "../Albumi/ObjavljenAlbum";
import AdminUporabniki from "../Admin/AdminUporabniki";
import AdminAlbumi from "../Admin/AdminAlbumi";
import PageNotFound from "../PageNotFound/PageNotFound";
import Casovnica from "../Albumi/Casovnica";


export default function Routing() {
    return (
        <Routes>
            <Route path="/" element={<ZasebnaStran><Slike /></ZasebnaStran>} />
            <Route path="/slike" element={<ZasebnaStran><Slike /></ZasebnaStran>} />
            <Route path="/albumi" element={<ZasebnaStran><Albumi /></ZasebnaStran>} />
            <Route path="/albumi/uredi/:id" element={<ZasebnaStran><UrediAlbum /></ZasebnaStran>} />
            <Route path="/objavljeni" element={<Objavljeni />} />
            <Route path="/objavljeni/:id" element={<ObjavljenAlbum />} />
            <Route path="/slike/dodaj" element={<ZasebnaStran><DodajSliko /></ZasebnaStran>} />
            <Route path="/slike/uredi/:id" element={<ZasebnaStran><UrediSliko /></ZasebnaStran>} />
            <Route path="/prijava" element={<Login />} />
            <Route path="/profil" element={<Profile />} />
            <Route path="/admin/uporabniki" element={<AdminUporabniki />} />
            <Route path="/admin/albumi" element={<AdminAlbumi />} />
            <Route path="*" element={<PageNotFound />} />
            <Route path="/albumi/:id/casovnica" element={<ZasebnaStran><Casovnica /></ZasebnaStran>} />
        </Routes>
    );
}