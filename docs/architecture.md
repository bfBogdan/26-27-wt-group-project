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
