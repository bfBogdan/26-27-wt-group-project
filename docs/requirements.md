# Cerințe

[← Înapoi la README](../README.md)

Prioritizarea folosește metoda MoSCoW: **Must** (obligatoriu), **Should** (important), **Could** (opțional).

## Cerințe funcționale

| Cod | Prioritate | Cerință |
|---|---|---|
| FR-01 | Must | Utilizatorul autentificat trebuie să poată crea, citi, actualiza și șterge (CRUD) obiceiuri zilnice personalizate (de exemplu: „15 minute mișcare acasă”, „Hidratare 2L”). |
| FR-02 | Must | Utilizatorul trebuie să poată bifa un obicei ca fiind realizat, acțiune care va actualiza imediat procentul de progres pentru ziua curentă pe interfața aplicației. |
| FR-03 | Must | Sistemul trebuie să permită utilizatorului descărcarea istoricului de activități. Utilizatorul trebuie să poată de asemenea încărca date noi. |
| FR-04 | Must | La importarea datelor, aplicația trebuie să valideze datele pe server. Serverul va returna utilizatorului un raport detaliat indicând rândurile importate cu succes și rândurile invalide, fără a bloca sau opri funcționarea aplicației. |
| FR-05 | Must | Utilizatorul va avea la dispoziție un panou de configurare unde va putea administra datele contului și va putea șterge definitiv istoricul propriu sau alte date. |
| FR-06 | Should | Utilizatorul trebuie să poată defini și gestiona categorii personale pentru a-și structura eficient obiceiurile. |
| FR-07 | Could | Utilizatorii vor avea opțiunea de a accesa și selecta pachete predefinite de rutine, denumite șabloane (ex. „Igiena somnului”). Aplicarea unui șablon va adăuga automat obiceiurile specifice acelui pachet în lista zilnică. |

## Cerințe nefuncționale

| Cod | Prioritate | Categorie | Cerință |
|---|---|---|---|
| NFR-01 | Must | Securitate | Logica aplicației va impune ca fiecare utilizator să aibă vizibilitate doar asupra propriilor date. Autentificarea se va realiza prin backend-ul Spring Boot utilizând parole securizate cu hash (ex. BCrypt) și gestiune prin mecanisme de sesiune securizată (cookie-uri HttpOnly), cu protecție împotriva CSRF (Cross-Site Request Forgery). |
| NFR-02 | Must | Securitate | Toate datele primite vor fi verificate și validate exclusiv la nivelul serverului web. Baza de date PostgreSQL va fi protejată împotriva atacurilor de tip injecție (ex. SQL Injection) prin folosirea de interogări parametrizate cu JDBC (Java Database Connectivity). |
| NFR-03 | Should | Performanță | Răspunsurile sistemului pentru operațiile uzuale vor fi procesate rapid. Erorile vor fi standardizate folosind un format JSON și coduri HTTP specifice: 400 (date invalide), 401 (neautentificat), 404 (inexistent), 409 (duplicat) și 413 (fișier prea mare). |
| NFR-04 | Must | Fiabilitate | Baza de date va fi administrată riguros, iar schema aplicației va fi creată și controlată prin migrații folosind instrumentul Flyway. |
| NFR-05 | Must | Compatibilitate | Sistemul backend va comunica cu interfața frontend exclusiv prin intermediul unui API REST securizat (HTTPS), folosind standardul JSON pentru transferul tuturor datelor și contractelor de integrare. |
| NFR-06 | Should | Mentenabilitate | Nicio modificare pe backend sau în scripturile SQL nu va fi aplicată direct pe ramura principală; fiecare funcționalitate nouă va fi verificată prin procesul de code review de către un alt membru al echipei. |

## În afara scopului

- Interpretarea clinică a datelor și emiterea automată de recomandări medicale; platforma are doar rol de prevenție și menținere a bunăstării.
- Crearea unei aplicații mobile native iOS/Android; soluția este exclusiv o aplicație web.
- Notificări de tip push sau alerte prin e-mail/SMS.
- Integrarea cu dispozitive hardware pentru monitorizare (smartwatch-uri, brățări de fitness) sau ecosisteme externe (ex. Apple Health, Google Fit); tot progresul se bazează pe datele introduse manual sau importate de utilizator.
- Funcționalități de rețea socială, competiții sau clasamente.
