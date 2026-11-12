# WellSync

Aplicație web pentru urmărirea obiceiurilor zilnice sănătoase, fără abonamente și fără echipament.
## Problema

Persoanele care își doresc un stil de viață echilibrat întâmpină adesea dificultăți în menținerea unor obiceiuri zilnice. Mulți nu dispun de timp, de buget pentru abonamente la sală sau de echipament și renunță ușor la rutinele sănătoase.

## Obiective

- Utilizatorul își poate defini obiceiurile zilnice și le poate bifa dintr-un singur loc.
- Utilizatorul își vede progresul zilei și istoricul pe zilele trecute.
- Utilizatorul își poate exporta și importa datele în format deschis (CSV), cu validare pe server și raport pentru rândurile invalide.
- Utilizatorul își controlează complet datele: categorii proprii, setările contului și ștergerea definitivă a istoricului.

## Utilizatori vizați

Orice persoană care vrea o rutină zilnică echilibrată, pe telefon sau pe calculator, fără să aibă nevoie de echipament sau de abonamente.

## Echipa

| Membru | Rol | Responsabilități |
|---|---|---|
| Barbu Bogdan-Florin | Team lead, backend, design UI/UX | mock-up-uri, flux de navigare, arhitectură, plan de implementare; backend pentru obiceiuri, bifări și istoric; componente UI; Docker |
| Bențe Dastian Grațian | Backend developer | cerințe, scenarii de utilizare, model de date; baza de date, autentificare, categorii, import/export CSV |
| Boșca Robert | Frontend developer | accesibilitate și responsive, endpoint-uri, tehnologii, versionare; toate ecranele frontend, CI |

## Funcționalități propuse

| Funcționalitate | Prioritate | Ce face |
|---|---|---|
| Monitorizarea rutinelor zilnice | obligatorie | creare, editare, ștergere și bifare a obiceiurilor; progresul zilei se actualizează imediat |
| Import / export CSV | obligatorie | descărcarea istoricului și încărcarea de date noi, cu raport pentru rândurile invalide |
| Cont și categorii personale | obligatorie | categorii proprii, setările contului, ștergerea definitivă a istoricului |
| Șabloane de rutine | opțională | pachete predefinite (ex. „Igiena somnului”) adăugate automat în lista zilnică |

## Tehnologii

- **Frontend:** React + TypeScript
- **Backend:** Java + Spring Boot (Spring Security pentru autentificare cu sesiune)
- **Bază de date:** PostgreSQL, cu migrații Flyway

## Documentație

| Document | Conținut |
|---|---|
| [docs/requirements.md](docs/requirements.md) | cerințe funcționale și nefuncționale, prioritizate |
| [docs/use-cases.md](docs/use-cases.md) | scenarii de utilizare |
| [docs/wireframes/](docs/wireframes/) | mock-up-urile ecranelor principale și fluxul de navigare |
| [docs/architecture.md](docs/architecture.md) | diagrama și descrierea arhitecturii |
| [docs/data-model.md](docs/data-model.md) | modelul de date și endpoint-urile principale |
| [docs/implementation-plan.md](docs/implementation-plan.md) | tehnologii, versionare, plan de implementare, roluri |
