# Arhitectura aplicației

[← Înapoi la README](../README.md)

![Arhitectura sistemului](images/arhitectura.png)
## Componente

| Componentă | Rol |
|---|---|
| Frontend (React + TypeScript) | ecranele, rutarea, validarea imediată a formularelor, apelurile la API |
| Server web (Nginx) | servește fișierele frontend-ului și redirecționează `/api` spre backend |
| Backend (Spring Boot) | toată logica aplicației, autentificarea (Spring Security), importul și exportul CSV |
| Persistență (PostgreSQL) | datele utilizatorilor; schema este creată prin migrații Flyway |

## Comunicare

- Frontend → backend: HTTPS cu JSON, sub prefixul `/api/v1`.
- Autentificare: cookie de sesiune (HttpOnly), cu protecție CSRF.
- CSV: fișier încărcat la import, fișier descărcat la export.
- Backend → bază de date: JDBC, doar cu interogări parametrizate.
- Aplicația nu folosește servicii externe.

## Securitate și erori

- Fiecare utilizator vede doar datele proprii.
- Validarea care contează se face pe server; validarea din browser este doar pentru confortul utilizatorului.
- Toate erorile au același format JSON, cu codurile 400 (date invalide), 401 (neautentificat), 404 (inexistent), 409 (duplicat) și 413 (fișier prea mare).

## Componente implementate (Etapa 3)

### Organizarea backend-ului

Codul backend-ului (`backend/`, pachetul `ro.uvt.wellsync`) este impartit pe straturi. O cerere trece prin ele in ordinea controller → service → repository → PostgreSQL.

| Pachet | Rol | Ce NU face |
|---|---|---|
| `controller` | primeste cererile HTTP, citeste parametrii si intoarce raspunsul JSON cu codul HTTP potrivit | nu contine reguli si nu acceseaza baza de date |
| `service` | regulile aplicatiei si validarea datelor; fiecare operatie care modifica date ruleaza intr-o tranzactie | nu stie nimic despre HTTP |
| `repository` | acces la baza de date prin Spring Data JDBC; toate interogarile sunt parametrizate | nu contine reguli |
| `model` | entitatile mapate pe tabelele PostgreSQL | — |
| `dto` | obiectele trimise si primite prin API, separate de entitati | — |
| `config` | securitate (`SecurityConfig`) si tratarea centralizata a erorilor (`GlobalExceptionHandler`) | — |

### Modulul Obiceiuri si bifari

| Clasa | Rol |
|---|---|
| `HabitController` | endpoint-urile `/api/v1/habits` si `/api/v1/habits/{id}/logs` |
| `HabitService` | valideaza numele (obligatoriu, maxim 60 de caractere, unic per utilizator), tinta zilnica (1–1000), categoria (trebuie sa apartina utilizatorului) si bifarile (o singura bifare pe zi, nu in viitor) |
| `HabitRepository`, `HabitLogRepository` | citire si scriere in tabelele `habit` si `habit_log` |
| `Habit`, `HabitLog` | entitatile tabelelor `habit` si `habit_log` |
| `HabitDto`, `HabitLogDto` | datele primite la creare, editare si bifare |
| `HabitResponseDto`, `HabitLogResponseDto` | datele trimise inapoi; lista de obiceiuri include, pentru ziua ceruta, daca obiceiul e bifat |

Endpoint-uri implementate:

| Metoda | Ruta | Succes | Erori |
|---|---|---|---|
| `GET` | `/api/v1/habits?userId=&date=` | 200, lista obiceiurilor cu starea pentru ziua ceruta (implicit azi) | 400, 404 |
| `POST` | `/api/v1/habits?userId=` | 201, obiceiul creat | 400, 404, 409 |
| `PATCH` | `/api/v1/habits/{id}?userId=` | 200, obiceiul actualizat | 400, 404, 409 |
| `DELETE` | `/api/v1/habits/{id}?userId=` | 204; bifarile se sterg in cascada | 400, 404 |
| `POST` | `/api/v1/habits/{id}/logs?userId=` | 201, bifarea creata (data implicita azi, cantitatea implicita = tinta zilnica) | 400, 404, 409 |
| `DELETE` | `/api/v1/habits/{id}/logs/{date}?userId=` | 204 | 400, 404 |

### Comunicarea in prototip

- Frontend-ul si backend-ul comunica prin JSON, sub `/api/v1`. Serverul web Nginx din diagrama nu este inca folosit: in dezvoltare, backend-ul ruleaza direct pe portul 8080.
- Pana la activarea autentificarii cu sesiune, rutele `/api/v1/**` sunt deschise, iar utilizatorul este transmis explicit prin parametrul `userId`. Dupa activarea sesiunii, `userId` se scoate, iar utilizatorul se citeste din sesiune.
- Un obicei sau o bifare a altui utilizator intoarce 404, ca sa nu se confirme existenta resursei.
