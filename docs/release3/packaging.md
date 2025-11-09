# Packaging documentation

## Prerequisites

- JDK 21 or later (with jlink and jpackage tools included)
- Maven 3.6 or later
- Platform-specific packaging tools:
  - **Linux**: `rpm-build` and `fakeroot` for creating DEB/RPM packages
  - **Windows**: WiX Toolset 3.x for creating MSI installers
  - **macOS**: Xcode command line tools for creating DMG/PKG installers

### JavaFX UI (zoo/fxui/pom.xml)

1. **maven-dependency-plugin** - Copies all runtime dependencies to `target/jpackage-input/libs/`
2. **maven-dependency-plugin (copy execution)** - Copies the main JAR to `target/jpackage-input/`
3. **maven-jar-plugin** - Creates JAR with proper manifest and classpath entries
4. **jpackage-maven-plugin** - Packages as native application with embedded JRE

**Result:**
- Output: `zoo/fxui/target/dist/ZooApp/` (373MB)
- Launcher: `bin/ZooApp` (Linux/macOS) or `ZooApp.exe` (Windows)
- Includes: Full JRE + JavaFX modules + all dependencies

### Spring Boot Server (zoo/server/pom.xml)

1. **maven-resources-plugin** - Copies the Spring Boot fat JAR to `target/jpackage-input/`
2. **jpackage-maven-plugin** - Packages as native application with embedded JRE
   - Uses `org.springframework.boot.loader.launch.PropertiesLauncher` as main class
   - Spring Boot JARs have a special structure and require their own launcher

**Result:**
- Output: `zoo/server/target/dist/ZooServer/` (416MB)
- Launcher: `bin/ZooServer` (Linux/macOS) or `ZooServer.exe` (Windows)
- Includes: Full JRE + Spring Boot fat JAR with all dependencies
- JVM Options: 512MB max heap, port 8080

## Why Not jlink?

Initially attempted to use jlink to create a minimal custom JRE, but encountered issues:
- **Problem**: Non-modular dependencies (OkHttp, Kotlin, etc.) cannot be used with jlink
- **Solution**: Use jpackage directly with APP_IMAGE type, which bundles the full JRE

This approach:
- Works with both modular and non-modular dependencies
- Creates larger bundles but is more compatible
- Handles classpath dependencies automatically

## Key Configuration Details

### Separate Input Directory

Both configurations use a dedicated `jpackage-input` directory to avoid recursive directory issues:
- **UI**: Contains `zoo-fxui-1.0-SNAPSHOT.jar` + `libs/` with all dependencies
- **Server**: Contains only `server-1.0-SNAPSHOT.jar` (which is already a fat JAR)

This prevents jpackage from including the entire `target` directory and causing "File name too long" errors.

### Module Path Configuration

For the JavaFX UI, JavaFX modules are loaded via JVM options:
```xml
<javaOptions>
    <option>--module-path</option>
    <option>libs</option>
    <option>--add-modules</option>
    <option>javafx.controls,javafx.fxml</option>
</javaOptions>
```

This allows the modular JavaFX dependencies to work alongside non-modular libraries on the classpath.

## Quick Start

### Build and Package JavaFX UI
in project root:
```bash
mvn clean package -pl zoo/fxui -am
cd zoo/fxui
mvn jpackage:jpackage
./target/dist/ZooApp/bin/ZooApp
```

### Build and Package Server
in project root:
```bash
mvn clean package -pl zoo/server -am
cd zoo/server
mvn jpackage:jpackage
./target/dist/ZooServer/bin/ZooServer
```

## Creating Installers

To create platform-specific installers (deb/rpm/exe/msi/dmg), change `<type>APP_IMAGE</type>` to the desired format in the respective pom.xml files and re-run jpackage.

Note: Installer-specific options (shortcuts, menu groups) should be added back for actual installers.
