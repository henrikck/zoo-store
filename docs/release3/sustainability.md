# Bærekraftsrapport

## Oversikt

Denne rapporten vurderer Zoo Store-applikasjonen ved hjelp av **Sustainability Awareness Framework (SusAF)**, og ser på bærekraft ut fra miljømessige, økonomiske, sosiale, tekniske og individuelle perspektiver.

## Miljømessig bærekraft

**Energieffektivitet:**  
Applikasjonen er bygget med en modulær arkitektur som skiller mellom core-, persistence-, UI- og server-komponenter. Dette gir en mer effektiv ressursutnyttelse og enklere vedlikehold.  
JavaFX-klienten kjøres lokalt, noe som reduserer belastningen på serveren og begrenser unødvendig nettverkstrafikk sammenlignet med nettbaserte løsninger.

**Pakkestrategi:**  
Ved hjelp av *jpackage* pakkes applikasjonene sammen med JRE (373 MB for UI, 416 MB for server). Selv om dette gir større filer enn minimale distribusjoner, fjerner det behovet for egne Java-installasjoner på hvert system og bidrar til mindre lagringssløsing i større distribusjoner.

**Ressursstyring:**  
I stedet for å bruke ressurskrevende databaseservere, benytter applikasjonen filbasert JSON-lagring. Dette er godt tilpasset prosjektets omfang og bidrar til lavere energiforbruk i drift.

## Økonomisk bærekraft

**Utviklingskostnader:**  
Prosjektet benytter åpne og gratis teknologier som Java 21, JavaFX, Spring Boot og Maven. Dette eliminerer lisenskostnader samtidig som det gir tilgang til moderne, stabile og godt støttede verktøy.

**Vedlikeholdbarhet:**  
En tydelig ansvarsdeling gjennom modulær struktur gjør det enklere å vedlikeholde systemet over tid. REST API-arkitekturen gjør det mulig å oppdatere eller skalere klient og server uavhengig av hverandre.

**Effektiv distribusjon:**  
Selvstendige kjørbare filer forenkler både distribusjon og avhengighetshåndtering, og reduserer behovet for teknisk støtte og manuelle oppsett.

## Sosial bærekraft

**Tilgjengelighet:**  
JavaFX-klienten bruker et kjent og brukervennlig design, og kan betjenes både med mus og tastatur. Den modulære arkitekturen gjør det enkelt å legge til nye funksjoner for tilgjengelighet senere, uten omfattende endringer.

**Kompetanseutvikling:**  
Gjennom prosjektet har gruppen fått verdifull erfaring med Java-utvikling, REST API-design og programvarepakking. Dette har bidratt til både faglig og praktisk utvikling for alle deltakerne.

**Kodekvalitet:**  
Automatiserte verktøy som Checkstyle, SpotBugs og JaCoCo bidrar til jevn kvalitet i koden, gjør den lettere å vedlikeholde, og styrker samarbeidet gjennom felles standarder.

## Teknisk bærekraft

**Teknologisk levetid:**  
Applikasjonen er bygget på Java 21 LTS med stabile rammeverk som Spring Boot 3.2 og JavaFX 21. Dette sikrer lang levetid, god ytelse og regelmessige sikkerhetsoppdateringer.

**Modularitet:**  
Ved å bruke Java Platform Module System (JPMS) kan core-, persistence- og UI-modulene videreutvikles uavhengig av hverandre. Dette gir en fleksibel og robust struktur som er lett å teste og vedlikeholde.

**API-design:**  
RESTful API-et følger etablerte industristandarder, med tydelige endepunktstrukturer (f.eks. `/api/animals` og `/api/cart`). Dette gjør det enklere å integrere med andre systemer og utvide funksjonaliteten i fremtiden.

**Testinfrastruktur:**  
God testdekning med JUnit gjør det trygt å legge til nye funksjoner og endre eksisterende kode uten å introdusere feil. Dette bidrar til lav teknisk gjeld over tid.

## Individuell bærekraft

**Utvikleropplevelse:**  
Automatisert bygging via Maven, enhetlige kodestandarder og god dokumentasjon gjør det lettere for nye folk å komme i gang og reduserer kognitiv belastning i arbeidet.

**Arbeidsbalanse:**  
En ryddig arkitektur og omfattende testverktøy minsker risikoen for stress og hasteløsninger før frister. Dette bidrar til en mer bærekraftig og forutsigbar arbeidshverdag.

**Overførbar kompetanse:**  
Teknologiene og prinsippene som er brukt som REST, Spring Boot og modulær arkitektur er relevante og gir erfaring som lett kan overføres til andre prosjekter og fagområder.

## Forbedringsområder

**Optimalisering av pakkestørrelse:**  
Selv om *jpackage* gir en enkel og stabil distribusjonsløsning, fører inkluderingen av en full JRE til relativt store pakkestørrelser.  
Videre arbeid kan fokusere på å redusere totalstørrelsen ved å fjerne unødvendige avhengigheter, optimalisere ressursfiler og teste ulike komprimeringsmetoder innenfor *jpackage*-rammeverket.

## Konklusjon

Zoo Store-applikasjonen viser gode bærekraftsprinsipper på tvers av alle dimensjoner. Den modulære arkitekturen, moderne verktøykjeden og grundige dokumentasjonen legger til rette for langsiktig vedlikehold og videreutvikling.  
Selv om det finnes rom for forbedring særlig når det gjelder pakkestørrelse gir prosjektet et solid fundament for bærekraftig programvareutvikling og drift.