# Model de date și endpoint-uri

[← Înapoi la README](../README.md)

## Model de date preliminar

Modelul de date care susține funcționalitățile aplicației WellSync este format din entități ce asigură trasabilitatea obiceiurilor și izolarea datelor per utilizator.

| Entitate | Descriere |
|---|---|
| `user` | gestionează autentificarea (ID de tip UUID, email și hash-ul parolei) |
| `category` | permite organizarea personalizată (cheie străină către `user`) |
| `habit` | definește un obicei zilnic (cheie străină către `user` și, opțional, către `category`, alături de ținta zilnică) |
| `habit_log` | ține evidența bifărilor zilnice (cheie străină către `habit` și data realizării, formând împreună o constrângere unică) |
| `template`, `template_item` | pachetele predefinite de rutine (fără legătură directă cu utilizatorul) |

```

## Endpoint-uri principale

Toate rutele sunt sub `/api/v1` și comunică prin JSON peste HTTPS. Rutele sunt **publice** sau de **sesiune** (necesită o sesiune activă). Erorile folosesc formatul JSON standardizat, cu codurile 400, 401, 404, 409 și 413.

| Nume | Acces | Endpoint | Succes | Returnează | Erori posibile | Descriere |
|---|---|---|---|---|---|---|
| Înregistrare | public | `POST /auth/register` | 201 | contul creat | 400, 409 | creează contul și autentifică automat utilizatorul |
| Autentificare | public | `POST /auth/login` | 200 | datele contului | 400, 401 | verifică credențialele și setează cookie-ul de sesiune |
| Deconectare | sesiune | `POST /auth/logout` | 204 | — | 401 | închide sesiunea curentă și șterge cookie-ul |
| Profil | sesiune | `GET /me` | 200 | datele contului | 401 | returnează datele contului curent |
| Actualizare profil | sesiune | `PATCH /me` | 200 | datele actualizate | 400, 401 | modifică emailul sau parola contului |
| Ștergere istoric | sesiune | `DELETE /me/history` | 204 | — | 401 | elimină definitiv toate bifările utilizatorului |
| Listare categorii | sesiune | `GET /categories` | 200 | listă de categorii | 401 | returnează categoriile utilizatorului |
| Creare categorie | sesiune | `POST /categories` | 201 | categoria creată | 400, 401, 409 | adaugă o categorie nouă |
| Redenumire categorie | sesiune | `PATCH /categories/{id}` | 200 | categoria actualizată | 400, 401, 404 | schimbă numele unei categorii |
| Ștergere categorie | sesiune | `DELETE /categories/{id}` | 204 | — | 401, 404, 409 | șterge categoria; eșuează dacă are obiceiuri atașate |
| Listare obiceiuri | sesiune | `GET /habits` | 200 | listă de obiceiuri | 401 | returnează obiceiurile utilizatorului |
| Creare obicei | sesiune | `POST /habits` | 201 | obiceiul creat | 400, 401, 409 | adaugă un obicei nou, cu categorie și țintă opțională |
| Editare obicei | sesiune | `PATCH /habits/{id}` | 200 | obiceiul actualizat | 400, 401, 404 | modifică numele, categoria sau ținta |
| Ștergere obicei | sesiune | `DELETE /habits/{id}` | 204 | — | 401, 404 | șterge obiceiul și bifările sale |
| Bifare obicei | sesiune | `POST /habits/{id}/logs` | 201 | bifarea creată | 400, 401, 404, 409 | marchează obiceiul ca realizat pentru o zi |
| Anulare bifare | sesiune | `DELETE /habits/{id}/logs/{date}` | 204 | — | 401, 404 | elimină bifarea pentru ziua indicată |
| Istoric | sesiune | `GET /history` | 200 | progresul zilnic | 401 | returnează progresul pe zilele trecute |
| Export CSV | sesiune | `GET /export` | 200 | fișier CSV | 401 | descarcă istoricul ca fișier CSV |
| Import CSV | sesiune | `POST /import` | 200 | raport de import | 400, 401, 413 | încarcă un CSV și returnează raportul de validare |
| Listare șabloane | sesiune | `GET /templates` | 200 | listă de șabloane | 401 | returnează pachetele predefinite |
| Aplicare șablon | sesiune | `POST /templates/{id}/apply` | 201 | obiceiurile adăugate | 401, 404, 409 | adaugă obiceiurile șablonului în lista utilizatorului |
