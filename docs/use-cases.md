# Scenarii de utilizare

[← Înapoi la README](../README.md)

## Scenariul 1: Crearea și bifarea unui obicei zilnic

- **Actor:** utilizator autentificat.
- **Precondiții:** utilizatorul se află autentificat în secțiunea principală a aplicației.
- **Pași:**
  1. Utilizatorul accesează opțiunea de a adăuga un obicei nou („Adaugă obicei”).
  2. Introduce detaliile obiceiului, precum numele („15 minute mișcare acasă”), și asignează o categorie.
  3. Trimite formularul pentru salvare.
  4. Pe ecranul de bifare, marchează noul obicei drept realizat.
- **Rezultat:** datele sunt procesate pe backend și salvate în baza de date, iar progresul zilei în curs este actualizat.
- **Criteriu de acceptare:** obiceiul devine vizibil imediat în listă și, la bifare, indicatorul de progres zilnic reflectă noua valoare.

## Scenariul 2: Crearea unei categorii noi și ștergerea istoricului

- **Actor:** utilizator autentificat.
- **Precondiții:** utilizatorul are un cont activ și a înregistrat activitate anterioară în aplicație.
- **Pași:**
  1. Accesează panoul de setări.
  2. Creează și salvează o categorie personalizată.
  3. Folosește funcția de ștergere a întregului istoric de activități.
  4. Confirmă acțiunea ireversibilă, după ce i se propune un export al datelor.
- **Rezultat:** categoriile și configurările contului se păstrează. Baza de date elimină definitiv doar bifările din trecut ale acestui utilizator.
- **Criteriu de acceptare:** după confirmare, istoricul de activități este gol, iar în PostgreSQL nu mai există înregistrările șterse.

## Scenariul 3: Editarea unui obicei existent

- **Actor:** utilizator autentificat.
- **Precondiții:** utilizatorul are deja un obicei salvat, bifat în zilele anterioare (ex. „Citit 10 pagini”).
- **Pași:**
  1. Navighează la secțiunea de administrare a obiceiurilor.
  2. Identifică obiceiul în listă și apasă butonul de editare.
  3. Modifică numele din „Citit 10 pagini” în „Citit 20 pagini” și actualizează obiectivul.
  4. Salvează modificările.
- **Rezultat:** frontend-ul trimite cererea cu noile date, iar backend-ul actualizează obiceiul în PostgreSQL fără a modifica istoricul bifărilor trecute.
- **Criteriu de acceptare:** pe ecranul `/azi`, obiceiul apare cu noua denumire, iar bifările din zilele trecute rămân intacte și contribuie în continuare la statistici.

## Scenariul 4: Autentificarea utilizatorului și gestiunea sesiunii

- **Actor:** utilizator neautentificat.
- **Precondiții:** utilizatorul are un cont valid, dar nu are o sesiune activă în browser.
- **Pași:**
  1. Încearcă să acceseze o rută protejată, de exemplu pagina principală.
  2. Sistemul detectează lipsa sesiunii, returnează codul 401 și îl redirecționează la `/login`.
  3. Utilizatorul introduce adresa de e-mail și parola.
  4. Apasă butonul de intrare în cont.
- **Rezultat:** backend-ul Spring Boot verifică hash-ul parolei în baza de date. Dacă este corect, creează o sesiune securizată (cookie HttpOnly) și permite accesul.
- **Criteriu de acceptare:** utilizatorul este autentificat și redirecționat spre pagina principală, unde vede strict datele proprii, iar cookie-ul de sesiune este setat pentru cererile următoare.
