# Mock-up-uri și flux de navigare

[← Înapoi la README](../../README.md)

Mock-up-urile sunt realizate în Figma, pentru desktop (1440 px) și mobil (390 px). Versiunea editabilă: [Figma — WellSync Mock-up-uri](https://www.figma.com/design/njUjH0hm8RmL9HF5YHd7JL). Diagrama de navigare: [FigJam](https://www.figma.com/board/J6Fg2EUDRrILpgIoxFg6zU).

## Ecranele aplicației

| Ecran | Rută | Rol |
|---|---|---|
| Autentificare | `/login` | intrare în cont (public) |
| Înregistrare | `/register` | cont nou; după creare, autentificare automată |
| Azi | `/azi` | pagina principală: obiceiurile zilei și progresul |
| Obiceiuri | `/obiceiuri` | adăugare, editare, ștergere obiceiuri |
| Istoric | `/istoric` | procentul îndeplinit pe zile trecute |
| Date | `/date` | import și export CSV, cu raport de erori |
| Setări | `/setari` | cont și parolă, categorii, ștergerea istoricului |
| Șabloane | `/sabloane` | pachete de obiceiuri gata făcute (opțional) |
| Pagină inexistentă | orice altă rută | mesaj și întoarcere la Azi |

## Fluxul de navigare

![Fluxul de navigare](flux-navigare.png)

Liniile punctate sunt întoarceri.

**Reguli:**
- Fără sesiune validă, orice rută protejată duce la Autentificare; după login, utilizatorul revine pe ecranul cerut.
- Sesiune expirată (răspuns 401): mesaj și trimitere la Autentificare.
- După autentificare, pagina implicită este Azi.
- Ferestrele (de ex. „Obicei nou”) nu schimbă ruta; Esc le închide.
- Pe mobil, meniul devine o bară jos: Azi, Obiceiuri, Istoric, Mai mult (Date, Setări, Șabloane).

**Fluxuri principale:**
- **Prima utilizare:** Înregistrare → Azi (gol) → primul obicei sau un șablon.
- **Zilnic:** Azi → bifare; progresul se actualizează imediat.
- **Import CSV:** Date → alegere fișier → raport cu rânduri importate și invalide.
- **Ștergerea istoricului:** Setări → avertisment cu propunere de export → confirmare scrisă.

## Mock-up-uri

### Azi

| Desktop | Mobil | Mobil, utilizator nou |
|---|---|---|
| ![Azi desktop](01-azi-desktop.png) | ![Azi mobil](01-azi-mobil.png) | ![Azi stare goală](01-azi-mobil-stare-goala.png) |

### Obiceiuri

| Desktop | Desktop, eroare de validare | Mobil |
|---|---|---|
| ![Obiceiuri desktop](02-obiceiuri-desktop.png) | ![Dialog obicei nou](02-obiceiuri-desktop-dialog.png) | ![Obiceiuri mobil](02-obiceiuri-mobil.png) |

### Autentificare și înregistrare

| Desktop | Mobil, date greșite | Înregistrare, erori de validare |
|---|---|---|
| ![Autentificare desktop](03-autentificare-desktop.png) | ![Autentificare mobil](03-autentificare-mobil-eroare.png) | ![Înregistrare mobil](03-inregistrare-mobil-erori.png) |

### Istoric

| Desktop | Mobil |
|---|---|
| ![Istoric desktop](04-istoric-desktop.png) | ![Istoric mobil](04-istoric-mobil.png) |

### Date (import / export CSV)

| Desktop, după import | Mobil | Mobil, raport import |
|---|---|---|
| ![Date desktop](05-date-desktop-raport.png) | ![Date mobil](05-date-mobil.png) | ![Raport import mobil](05-date-mobil-raport.png) |

### Setări

| Desktop, categorii | Mobil, meniul „Mai mult” | Mobil, ștergerea istoricului |
|---|---|---|
| ![Setări desktop](06-setari-desktop.png) | ![Mai mult mobil](06-mai-mult-mobil.png) | ![Ștergere istoric](06-setari-mobil-stergere-istoric.png) |

### Șabloane

| Desktop | Mobil | Mobil, previzualizare |
|---|---|---|
| ![Șabloane desktop](07-sabloane-desktop.png) | ![Șabloane mobil](07-sabloane-mobil.png) | ![Previzualizare șablon](07-sabloane-mobil-previzualizare.png) |

### Pagină inexistentă

| Desktop | Mobil |
|---|---|
| ![404 desktop](08-pagina-inexistenta-desktop.png) | ![404 mobil](08-pagina-inexistenta-mobil.png) |

## Accesibilitate și responsive

- Contrast minim 4.5:1; nicio informație transmisă doar prin culoare.
- Etichete permanente pe câmpuri; erorile apar sub câmp, cu iconiță și text.
- Totul se poate folosi din tastatură; zonele de atingere au minimum 48 px.

| Tip layout | Interval | Note |
|---|---|---|
| Mobil | < 768 px | o coloană, meniu jos |
| Tabletă | 768–1023 px | două coloane, unde este cazul |
| Desktop | 1024–1279 px | layout complet |
| Desktop mare | ≥ 1280 px | container full-width cu padding lateral, fără max-width |
