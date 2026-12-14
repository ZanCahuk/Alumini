-- Enkratna posodobitev: slike brez lastnika dobi izbrani uporabnik.
-- Zaženi PO prvem zagonu novega backenda (takrat nastane stolpec slike.lastnik_id).
-- Zamenjaj UPORABNIK z obstoječim uporabniškim imenom. Če ime ne obstaja, se posodobi 0 vrstic.

UPDATE slike SET lastnik_id = u.id
FROM users u
WHERE u.username = 'UPORABNIK' AND slike.lastnik_id IS NULL;

-- Isto za stare albume brez lastnika (sicer jih vidi samo administrator na svoji strani).
UPDATE albumi SET lastnik_id = u.id
FROM users u
WHERE u.username = 'UPORABNIK' AND albumi.lastnik_id IS NULL;

-- Preverjanje: obe števili morata biti 0.
SELECT (SELECT count(*) FROM slike WHERE lastnik_id IS NULL) AS slike_brez_lastnika,
       (SELECT count(*) FROM albumi WHERE lastnik_id IS NULL) AS albumi_brez_lastnika;
