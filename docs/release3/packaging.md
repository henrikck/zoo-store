# Pakkingsdokumentasjon

## Forutsetninger

- JDK 17 eller nyere (med jlink og jpackage-verktøy inkludert)
- Maven 3.6 eller nyere
- Plattformspesifikke pakkeverktøy:
  - **Linux**: `rpm-build` og `fakeroot` for å lage DEB/RPM-pakker
  - **Windows**: WiX Toolset 3.x for å lage MSI-installere
  - **macOS**: Xcode kommandolinjeverktøy for å lage DMG/PKG-installere

### JavaFX UI (zoo/fxui/pom.xml)

1. **maven-dependency-plugin** - Kopierer alle runtime-avhengigheter til `target/jpackage-input/libs/`
2. **maven-dependency-plugin (copy execution)** - Kopierer hoved-JAR til `target/jpackage-input/`
3. **maven-jar-plugin** - Lager JAR med korrekt manifest og classpath-oppføringer
4. **jpackage-maven-plugin** - Pakker som native applikasjon med innebygd JRE

**Resultat:**
- Output: `zoo/fxui/target/dist/ZooApp/` (373MB)
- Launcher: `bin/ZooApp` (Linux/macOS) eller `ZooApp.exe` (Windows)
- Inkluderer: Full JRE + JavaFX-moduler + alle avhengigheter

### Spring Boot Server (zoo/server/pom.xml)

1. **maven-resources-plugin** - Kopierer Spring Boot fat JAR til `target/jpackage-input/`
2. **jpackage-maven-plugin** - Pakker som native applikasjon med innebygd JRE
   - Bruker `org.springframework.boot.loader.launch.PropertiesLauncher` som hovedklasse
   - Spring Boot JAR-er har en spesiell struktur og krever sin egen launcher

**Resultat:**
- Output: `zoo/server/target/dist/ZooServer/`
- Launcher: `bin/ZooServer` (Linux/macOS) eller `ZooServer.exe` (Windows)
- Inkluderer: Full JRE + Spring Boot fat JAR med alle avhengigheter

## Hvorfor ikke jlink?

Forsøkte opprinnelig å bruke jlink for å lage en minimal tilpasset JRE, men støtte på problemer:
- **Problem**: Ikke-modulære avhengigheter (OkHttp, Kotlin, osv.) kan ikke brukes med jlink
- **Løsning**: Bruk jpackage direkte med APP_IMAGE-type, som pakker hele JRE

Denne tilnærmingen:
- Fungerer med både modulære og ikke-modulære avhengigheter
- Lager større pakker, men er mer kompatibel
- Håndterer classpath-avhengigheter automatisk

## Sentrale konfigurasjonsdetaljer

### Separat input-katalog

Begge konfigurasjonene bruker en dedikert `jpackage-input`-katalog for å unngå rekursive katalogproblemer:
- **UI**: Inneholder `zoo-fxui-1.0-SNAPSHOT.jar` + `libs/` med alle avhengigheter
- **Server**: Inneholder kun `server-1.0-SNAPSHOT.jar` (som allerede er en fat JAR)

Dette forhindrer jpackage fra å inkludere hele `target`-katalogen og forårsake "File name too long"-feil.

### Modulsti-konfigurasjon

For JavaFX UI lastes JavaFX-moduler via JVM-alternativer:

```xml
<javaOptions>
    <option>--module-path</option>
    <option>libs</option>
    <option>--add-modules</option>
    <option>javafx.controls,javafx.fxml</option>
</javaOptions>
```

Dette lar de modulære JavaFX-avhengighetene fungere sammen med ikke-modulære biblioteker på classpath.

## Quickstart

### Bygg og pakk JavaFX UI
Fra prosjektrot:
```bash
mvn clean package -pl zoo/fxui -am
cd zoo/fxui
mvn jpackage:jpackage
./target/dist/ZooApp/bin/ZooApp
```

### Bygg og pakk Server
Fra prosjektrot:
```bash
mvn clean package -pl zoo/server -am
cd zoo/server
mvn jpackage:jpackage
./target/dist/ZooServer/bin/ZooServer
```

## Lage en installer

For å lage plattformspesifikke installere (deb/rpm/exe/msi/dmg), endre `<type>APP_IMAGE</type>` til ønsket format i de respektive pom.xml-filene og kjør jpackage på nytt.