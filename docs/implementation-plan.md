# Plan de implementare

[← Înapoi la README](../README.md)

## Tehnologii

Tehnologiile au fost alese astfel încât să acopere cerințele funcționale și nefuncționale ale aplicației cu un stack matur, bine documentat și ușor de întreținut de o echipă de trei persoane.

| Componentă | Tehnologie | Justificare |
|---|---|---|
| Frontend | React + TypeScript | Componente reutilizabile pentru ecranele Azi, Obiceiuri, Istoric și Setări. TypeScript definește tipurile contractelor API, ceea ce reduce erorile la integrarea cu backend-ul și face refactorizările sigure. Ecosistemul oferă rutare și gestionarea formularelor fără dependențe grele. |
| Backend | Spring Boot (Java) | Logica aplicației, autentificarea și autorizarea (Spring Security), validarea pe server (NFR-02), importul și exportul CSV (FR-03, FR-04). Spring Data JDBC folosește interogări parametrizate, ceea ce acoperă protecția împotriva SQL injection. |
| Bază de date | PostgreSQL | Stocare relațională pentru utilizatori, categorii, obiceiuri și bifări. Constrângerile de unicitate pe `habit_log` susțin FR-02, iar cheile străine asigură izolarea datelor per utilizator (NFR-01). Schema este versionată prin migrații Flyway (NFR-04). |

## Strategia de versionare

Codul este pe GitHub, iar istoricul este organizat astfel încât fiecare modificare să fie trasabilă și verificată înainte de a ajunge pe ramura principală.

| Element | Regulă |
|---|---|
| Ramura principală | `main` conține doar cod care compilează și trece testele; nicio modificare nu se face direct pe ea. |
| Ramura de dezvoltare | `develop` integrează funcționalitățile finalizate înainte de a fi promovate pe `main`. |
| Branch-uri de funcționalitate | `feature/<nume>` (ex. `feature/habits-crud`), create din `develop`; un branch per funcționalitate sau cerință (FR-01, FR-02 etc.). |
| Branch-uri de corectură | `fix/<nume>` pentru erori; `hotfix/<nume>` pentru corecturi urgente pe `main`. |
| Pull request | Orice modificare intră prin PR către `develop`; PR-ul descrie ce schimbă, ce cerință acoperă și cum a fost testat. |
| Code review | Fiecare PR este verificat de cel puțin un alt membru înainte de merge (NFR-06); comentariile se rezolvă înainte de aprobare. |
| Merge | Squash merge pentru istoric liniar pe `develop`; conflictele se rezolvă local, nu în PR. |
| Tag-uri de versiune | Etichete SemVer (`v0.1.0`, `v0.2.0`, `v1.0.0`) pe `main`, la finalul fiecărei etape; un tag marchează o versiune livrabilă. |
| Mesaje de commit | Format scurt, la imperativ (ex. `adaugă endpoint pentru bifare`); un commit = o schimbare logică. |

**Fluxul unei funcționalități.** Membrul creează un branch `feature/...` din `develop`, implementează și testează local, deschide un pull request cu descrierea cerinței acoperite, primește review de la un coleg, rezolvă observațiile și face merge în `develop`. La finalul etapei, `develop` este promovat pe `main` și marcat cu un tag de versiune.

**Reguli de protecție.** Ramura `main` are protecție pe GitHub: nu acceptă push direct, cere PR aprobat și verificarea CI înainte de merge. Astfel, nicio modificare netestată nu ajunge în versiunea livrabilă.

## Plan până la prototip

Funcționalitățile obligatorii (Must) se implementează primele. Fiecare săptămână livrează o funcționalitate completă (bază de date, API și ecran) și se încheie când scenariul ei de utilizare poate fi parcurs în aplicație.

| Săptămâna | Ce se livrează | Verificare |
|---|---|---|
| 1 · Fundație | proiectele, Docker, verificare automată pe GitHub, cont și autentificare | un cont nou poate fi creat și folosit (scenariul 4) |
| 2 · Obiceiuri | obiceiuri, categorii, bifare zilnică; ecranele Autentificare, Azi, Obiceiuri | scenariile 1 și 3 |
| 3 · Date și cont | import și export CSV, Setări, Istoric | scenariul 2 și raportul de import |
| 4 · Finalizare | Șabloane, testarea scenariilor, demonstrație | toate scenariile; tag `v0.2.0` |

Dacă timpul nu ajunge, se renunță, în ordine, la Șabloane (FR-07, Could), apoi la statisticile din Istoric. Funcționalitățile obligatorii rămân neatinse.

## Roluri

| Membru | Etapa 2 | Implementare |
|---|---|---|
| Bogdan (team lead) | mock-up-uri, flux de navigare, arhitectură, plan, roluri | backend: obiceiuri, bifări, istoric; componente UI; Docker |
| Dastian | cerințe, scenarii, model de date | baza de date, autentificare, categorii, CSV |
| Robert | accesibilitate, endpoint-uri, tehnologii, versionare | toate ecranele frontend, CI |

Fiecare zonă are un singur responsabil; fiecare modificare de cod este verificată de un alt membru.
