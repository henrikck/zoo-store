# Zoo Store

A full-stack web shop for zoo animals: browse, search, filter and sort the catalogue, then build a cart that is saved per user.

**Spring Boot REST API** in Java 17, a **React 19 + Vite** frontend, and a multi-module Maven build with automated tests and quality gates on both sides. The app started as a JavaFX desktop client and was migrated to React during the project. The JavaFX UI is still included.

> Group project in **IT1901 Informatics, Project I** at NTNU, autumn 2025. Delivered in three releases (GA1–GA3).

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-7-646CFF?logo=vite&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-multi--module-C71A36?logo=apachemaven&logoColor=white)
![Tests](https://img.shields.io/badge/tests-JUnit_%2B_Vitest-success)

<p align="center">
  <img src="docs/screenshots/shop.jpg" alt="Zoo Store catalogue" width="49%">
  <img src="docs/screenshots/cart.jpg" alt="Shopping cart" width="49%">
</p>

## Features

- **Catalogue** with images, species, price and diet for every animal
- **Search** by name, **filter** by diet (carnivore, herbivore, omnivore) and **sort** by name or price
- **Shopping cart** with quantity per animal, a running total and a downloadable receipt
- **Per-user persistence**: log in with a username and your saved cart is restored
- **Two clients, one API**: the React web app and the JavaFX desktop app talk to the same REST backend

## Architecture

```mermaid
flowchart LR
    subgraph Clients
        R["React UI<br/>(Vite, React Router, Axios)"]
        F["JavaFX UI<br/>(legacy desktop)"]
    end
    subgraph Backend["Spring Boot server"]
        AC["AnimalController<br/>GET /api/animals"]
        CC["CartController<br/>/api/cart/*"]
    end
    Core["core<br/>Animal · Cart · Filter"]
    P["persistance<br/>Jackson JSON files"]

    R -- HTTP/JSON --> AC & CC
    F -- HTTP/JSON --> AC & CC
    AC & CC --> Core
    CC --> P
```

| Module | Responsibility |
|---|---|
| `zoo/core` | Domain model: `Animal` (with `Diet` enum), `Cart` with quantities and totals, `Filter` for sorting |
| `zoo/persistance` | Reads and writes the catalogue and saved carts as JSON with Jackson, including a custom key deserializer |
| `zoo/server` | Spring Boot REST API exposing the catalogue and carts |
| `zoo/reactui` | React single-page app: login, shop grid, search, sort, cart drawer |
| `zoo/fxui` | The original JavaFX client, now calling the REST API |

### REST API

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/animals` | All animals in the catalogue |
| `GET` | `/api/cart/mycart?username=<user>` | The user's cart |
| `PUT` | `/api/cart/addcart?username=<user>` | Update the user's cart |
| `PUT` | `/api/cart/save` | Persist carts to file |

Class, package and sequence diagrams are in [`docs/release3/diagrams`](docs/release3/diagrams).

## Getting started

Requires JDK 17+, Maven 3.6+ and Node.js 18+.

```bash
git clone https://github.com/henrikck/zoo-store.git
cd zoo-store
mvn clean install                      # build and test all Java modules

cd zoo/server && mvn spring-boot:run   # API on http://localhost:8080
```

In a second terminal:

```bash
cd zoo/reactui
npm install
npm run dev                            # web app on http://localhost:5173
```

Log in with any username. The JavaFX client can be started with `cd zoo/fxui && mvn javafx:run`.

## Testing and code quality

| | Java | JavaScript |
|---|---|---|
| Tests | JUnit: unit, controller and integration tests (`mvn test`) | Vitest + Testing Library: component and workflow tests (`npm test`) |
| Coverage | JaCoCo (`mvn test jacoco:report`) | `npm run coverage` |
| Static analysis | Checkstyle, SpotBugs | ESLint, Prettier |

## How we worked

Issues and milestones per release, feature branches, and pull requests with at least one code review before merging to `main`. Commit messages follow an `add:` / `fix:` / `doc:` convention.

The full project documentation is in [`docs/release3`](docs/release3) (Norwegian), including [why we moved from JavaFX to React](docs/release3/why-we-switched-to-react.md), [testing strategy](docs/release3/testing.md), [teamwork](docs/release3/teamwork.md) and [use of AI tools](docs/release3/ai-tools.md). The original Norwegian README is in [`docs/README.no.md`](docs/README.no.md).

## Team

[Henrik Christoffer Kran](https://github.com/henrikck), Sigurd Wikdahl Schønfelder, Sondre Johan Karlsen, Viljen Apalset Vassbø, Casper Nicolai Grønstad and Vegard Hansen Stenberg.
