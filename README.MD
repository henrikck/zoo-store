# Zoo Store - GR2502

[![Open in Eclipse Che](https://img.shields.io/badge/Open%20in-Eclipse%20Che-blue?logo=eclipseche)](https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2502.git?new)

## Innholdsfortegnelse

- [Om prosjektet](#om-prosjektet)
- [Teknologier](#teknologier)
- [Kom i gang](#kom-i-gang)
- [Prosjektstruktur](#prosjektstruktur)
- [Funksjoner](#funksjoner)
- [Testing](#testing)
- [Git-standarder](#git-standarder)
- [Dokumentasjon](#dokumentasjon)

## Om prosjektet

Zoo Store er en nettbutikk for dyr med:
- **Moderne React-frontend** med Vite og React Router
- **Spring Boot REST API backend** (Java 17)
- **Dual UI-alternativer**: React (primær) og JavaFX (desktop)
- **JSON-basert datapersistens**
- **Omfattende testing** (unit, integrasjon og end-to-end)

## Teknologier

### Backend
- **Java 17**
- **Spring Boot 3.2.5** - REST API framework
- **Maven** - Build tool og dependency management
- **Jackson 2.17.1** - JSON serialisering
- **JUnit 4.13.2** - Testing

### Frontend
- **React 19.1.1** - UI framework
- **React Router 7.9.4** - Routing og navigasjon
- **Vite 7.1.7** - Build tool og dev server
- **Axios 1.12.2** - HTTP client
- **Vitest 4.0.5** - Testing framework

### Legacy Desktop UI
- **JavaFX 21** - Desktop GUI framework
- **FXML** - UI layout

### Kodekvalitet
- **JaCoCo 0.8.12** - Code coverage
- **Checkstyle 3.6.0** - Java code style
- **SpotBugs 4.9.6.0** - Static analysis
- **ESLint & Prettier** - JavaScript/JSX linting og formatering

## Kom i gang

### Forutsetninger

- **Java Development Kit (JDK) 17 eller nyere**
- **Maven 3.6+**
- **Node.js 18+ og npm**
- **Git**

### Installasjon og kjøring

#### 1. Klone repository

```bash
git clone https://git.ntnu.no/IT1901-2025-groups/gr2502.git
cd gr2502
```

#### 2. Bygg hele prosjektet

```bash
cd zoo-project
mvn clean install
```

#### 3. Start backend-server

```bash
cd zoo/server
mvn spring-boot:run
```

Serveren kjører nå på `http://localhost:8080`

#### 4. Start React-frontend (i ny terminal)

```bash
cd zoo/reactui
npm install
npm run dev
```

Frontend er tilgjengelig på `http://localhost:5173`

#### Alternativ: Kjør JavaFX desktop-app

```bash
cd zoo/fxui
mvn javafx:run
```

## Prosjektstruktur

```
zoo/                                    # Root Maven-prosjekt
├─ core/                                # Domenelogikk og datamodeller
│  ├─ Animal.java                      # Dyre-entitet med Diet enum
│  ├─ Cart.java                        # Handlekurv med quantity tracking
│  ├─ Filter.java                      # Sorteringsalgoritmer
│  └─ utils/SystemInfo.java
│
├─ persistance/                         # Filhåndtering og datapersistens
│  ├─ FileHandler.java                 # JSON fil-operasjoner
│  └─ AnimalKeyDeserializer.java       # Custom JSON deserializer
│
├─ server/                              # Spring Boot REST API
│  ├─ ServerApplication.java           # Main entry point
│  └─ controller/
│     ├─ AnimalController.java         # GET /api/animals
│     └─ CartController.java           # GET/PUT /api/cart/*
│
├─ reactui/                             # React web-frontend
│  ├─ src/
│  │  ├─ main.jsx                      # App routing og autentisering
│  │  ├─ components/
│  │  │  ├─ Shop.jsx                   # Hovedside for butikk
│  │  │  ├─ AnimalGrid.jsx             # Dyreviser
│  │  │  ├─ Cart.jsx                   # Handlekurv
│  │  │  ├─ Login.jsx                  # Innloggingsside
│  │  │  └─ API/APIfunctions.jsx       # API service layer
│  │  ├─ tests/                        # Unit tests
│  │  └─ integration/                  # Integration tests
│  └─ vite.config.js
│
├─ fxui/                                # JavaFX desktop UI (legacy)
│  ├─ App.java
│  ├─ Controller.java
│  ├─ CartController.java
│  └─ ApiService.java
│
├─ docs/                                # Prosjektdokumentasjon
│  └─ release3/                        # Siste release-dokumentasjon
│
├─ pom.xml                              # Parent Maven POM
├─ checkstyle.xml                       # Kodestil-konfigurasjon
└─ .devfile.yaml                        # Eclipse Che dev-miljø
```

## Funksjoner

### Kjernefeatures

- **Brukerautentisering**: Innlogging med brukernavn-lagring
- **Dyrekatalog**: Bla gjennom tilgjengelige dyr med bilde, art, pris og diett
- **Filtrering**: Filtrer dyr etter diett (Carnivore, Herbivore, Omnivore)
- **Sortering**:
  - Alfabetisk (A-Z, Z-A)
  - Pris (lav til høy, høy til lav)
- **Handlekurv**:
  - Legg til/fjern dyr
  - Spor antall per dyretype
  - Beregn totalpris
  - Persistent lagring per bruker
- **Data persistens**: JSON-basert fillagring

### REST API Endepunkter

```
GET  /api/animals                        # Hent alle dyr
GET  /api/cart/mycart?username=<user>    # Hent brukerens handlekurv
PUT  /api/cart/addcart?username=<user>   # Oppdater handlekurv
PUT  /api/cart/save                      # Lagre handlekurv til fil
```

## Testing

### Backend Testing

```bash
# Kjør alle Java-tester
cd zoo-project
mvn test

# Generer coverage-rapport med JaCoCo i core/fxui/persistance/server
mvn test jacoco:report
# Rapport: zoo/core/target/site/jacoco/index.html
# Rapport: zoo/fxui/target/site/jacoco/index.html
# Rapport: zoo/persistance/target/site/jacoco/index.html
# Rapport: zoo/server/target/site/jacoco/index.html
```

**Test-typer**:
- Unit tests (JUnit)
- Controller tests
- Integration tests (API contracts, persistence, shopping cart)

### Frontend Testing

```bash
cd zoo/reactui

# Kjør alle tester
npm test

# Coverage-rapport
npm run coverage
```

**Test-typer**:
- Component unit tests (Vitest + Testing Library)
- Integration workflow tests
- Mocked API calls

### Kodekvalitet

```bash
# Checkstyle (Java)
mvn checkstyle:check

# SpotBugs (Java)
mvn spotbugs:check

# ESLint (JavaScript/JSX)
cd zoo/reactui
npm run lint

# Prettier (formatering)
npm run format
```

## Git-standarder

### Commit-meldinger

Alle commit-meldinger skal starte med én av følgende prefiks:

- `add:` - Ny funksjonalitet
- `fix:` - Feilrettinger
- `doc:` - Dokumentasjonsendringer



**Eksempler**:
```
add: shopping cart persistence feature
fix: price calculation in cart total
doc: update readme with new api endpoints
```

### Branching og PR-prosess

- Nye features og fixes gjøres på **egen branch**
- Merge til `main` gjennom **Pull Request**
- Krever minst **én code review** før merge
- Små dokumentasjonsendringer kan committes direkte til `main` (bruk sunn fornuft)

## Dokumentasjon

Dokumentasjon finnes i `docs/release3/`:

- [Architecture & Decisions](docs/release3/readme.md)
- [REST API Format](docs/release3/rest-format.md)
- [Testing Strategy](docs/release3/testing.md)
- [Why React](docs/release3/why-we-switched-to-react.md)
- [Packaging](docs/release3/packaging.md)
- [Contribution Guide](docs/release3/contribution.md)
- [Sustainability](docs/release3/sustainability.md)
- [Teamwork](docs/release3/teamwork.md)
- [AI Tools Usage](docs/release3/ai-tools.md)
- [Challenges](docs/release3/challenges.md)