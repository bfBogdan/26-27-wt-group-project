# Testare

[← Inapoi la README](../README.md)

## Modulul Obiceiuri si bifari

Testele au fost rulate manual, cu `curl`, pe backend-ul pornit local si conectat la o baza de date PostgreSQL goala (schema creata de migratiile Flyway). Toate rutele sunt sub `/api/v1`.

### Date de proba

| Tip | Date |
|---|---|
| Utilizatori | `andrei@exemplu.ro` (U1), `maria@exemplu.ro` (U2), creati prin `POST /api/v1/users` |
| Categorii | "Hidratare" si "Miscare" pentru U1, "Somn" pentru U2 (introduse direct in baza de date, endpoint-ul de categorii nu era inca gata) |
| Obiceiuri | "Hidratare 2L" (categoria Hidratare, tinta zilnica 8) si "15 minute miscare acasa" (fara categorie, tinta implicita 1), ambele ale lui U1 |

### Scenarii si rezultate

| ID | Scenariu | Cerere | Asteptat | Obtinut |
|---|---|---|---|---|
| T01 | Creare obicei cu categorie si tinta | `POST /habits?userId=U1` `{"name":"Hidratare 2L","categoryId":1,"dailyTarget":8}` | 201, obiectul creat | 201 |
| T02 | Creare fara categorie si fara tinta | `POST /habits?userId=U1` `{"name":"15 minute miscare acasa"}` | 201, `dailyTarget` = 1, `categoryId` = null | 201 |
| T03 | Nume duplicat, alt caz al literelor | `{"name":"hidratare 2l"}` | 409 | 409 |
| T04 | Nume gol | `{"name":"   "}` | 400 | 400 |
| T05 | Nume de 61 de caractere | `{"name":"aaa…"}` | 400 | 400 |
| T06 | Tinta zilnica 0 | `{"name":"Citit","dailyTarget":0}` | 400 | 400 |
| T07 | Categoria altui utilizator | `{"name":"Citit","categoryId":3}` | 404 | 404 |
| T08 | Lipseste `userId` | `POST /habits` | 400 | 400 |
| T09 | `userId` inexistent | `GET /habits?userId=00000000-…` | 404 | 404 |
| T10 | `userId` care nu e UUID | `GET /habits?userId=abc` | 400 | 400 |
| T11 | JSON invalid | `{"name":` | 400 | 400 |
| T12 | Bifare azi, fara corp | `POST /habits/1/logs?userId=U1` | 201, cantitatea = tinta (8) | 201 |
| T13 | Bifare dubla in aceeasi zi | acelasi apel | 409 | 409 |
| T14 | Bifare intr-o zi din viitor | `{"date":"2099-01-01"}` | 400 | 400 |
| T15 | Cantitate peste tinta | `{"amount":5}` (tinta 1) | 400 | 400 |
| T16 | Bifare pentru o zi trecuta | `{"date":"<ieri>"}` | 201 | 201 |
| T17 | Listare pentru azi | `GET /habits?userId=U1` | 200; "Hidratare 2L" bifat, celalalt nebifat | 200 |
| T18 | Listare pentru ieri | `GET /habits?userId=U1&date=<ieri>` | 200; doar "15 minute miscare acasa" bifat | 200 |
| T19 | Izolarea datelor | `GET /habits?userId=U2` | 200, lista goala | 200 |
| T20 | Editare nume | `PATCH /habits/2?userId=U1` `{"name":"20 minute miscare acasa"}` | 200, noul nume | 200 |
| T21 | Editare fara campuri | `PATCH /habits/2?userId=U1` `{}` | 400 | 400 |
| T22 | Editarea obiceiului altui utilizator | `PATCH /habits/1?userId=U2` | 404 | 404 |
| T23 | Debifare azi | `DELETE /habits/1/logs/<azi>?userId=U1` | 204 | 204 |
| T24 | Debifarea unei zile nebifate | acelasi apel | 404 | 404 |
| T25 | Data in format gresit | `DELETE /habits/1/logs/31-12-2026` | 400 | 400 |
| T26 | Stergere obicei | `DELETE /habits/2?userId=U1` | 204; bifarile lui dispar din `habit_log` | 204, 0 bifari ramase |
| T27 | Stergerea unui obicei inexistent | `DELETE /habits/99999?userId=U1` | 404 | 404 |

Toate erorile au venit in formatul comun:

```json
{"status":404,"error":"Not Found","message":"Habit not found: 99999","fieldErrors":{},"timestamp":"2026-12-01T07:23:59.708Z"}
```

### Limitari identificate

- **Utilizatorul este transmis prin `userId`,** pentru ca autentificarea cu sesiune nu este inca activa. Oricine cunoaste un `userId` poate accesa obiceiurile acelui utilizator; problema dispare cand `userId` este inlocuit de sesiune.
- **Categoria nu poate fi scoasa de pe un obicei prin `PATCH`:** un `categoryId` lipsa inseamna "nu schimba", deci nu se poate trimite "fara categorie".
- **Ziua curenta este cea a serverului,** nu a utilizatorului. Pentru un utilizator din alt fus orar, "azi" poate fi alta zi.
- **Unicitatea numelui** este verificata fara diferenta intre litere mari si mici in aplicatie, dar constrangerea din baza de date tine cont de ele.
- **Testele sunt manuale.** Nu exista inca teste automate pentru acest modul.
