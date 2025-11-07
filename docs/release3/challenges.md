# Prosjektutfordringer

I løpet av prosjektet har vi møtt flere utfordringer.  
I denne filen dokumenterer vi de to største.

---

## 1. Utfordring: Modulstruktur og prosjektorganisering

> **Kort oppsummert:**  
> Vi oppdaget rett før fristen for release 2 at prosjektet ikke var riktig modulert, noe som førte til omfattende omorganisering og lærdom rundt Java-modularisering.

### Beskrivelse

En av de største utfordringene oppstod rett før fristen for release 2, da vi oppdaget at prosjektet ikke var modulert på riktig måte.  
Vi hadde plassert **core**, **ui** og **persistence**-modulene inne i en felles `src`-mappe, og de delte både `module-info.java` og `pom.xml`.  
Dette brøt med prinsippene for korrekt modularisering i et Java-prosjekt.

### Tiltak forsøkt

- Vi oppdaget problemet på torsdag og valgte å bruke fredagen på å ferdigstille funksjonaliteten slik at prosjektet fungerte før vi startet selve omstruktureringen.
- Deretter begynte vi arbeidet med å **dele opp prosjektet i separate moduler** med egne `pom.xml`-filer og korrekt avhengighetsstyring.
- Dette krevde omfattende omorganisering av filstrukturen, samt justering av **import-setninger** og **prosjektinnstillinger**.

### Lærdom

Denne prosessen tok betydelig tid og skapte frustrasjon i gruppen, spesielt fordi avhengighetene mellom modulene gjorde endringene kompliserte.  
Vi lærte viktigheten av å:

- sette opp riktig prosjektstruktur tidlig
- forstå hvordan **Maven** og **Java-moduler** samhandler

Til neste prosjekt vil vi sikre at modulariseringen er korrekt før implementasjonen starter.

---

## 2. Utfordring: Balanse mellom responsiv UI og REST API-praksis

> **Kort oppsummert:**  
> Vi måtte finne balansen mellom å følge god REST-praksis og samtidig bygge en responsiv og kunnskapsrik frontend.

### Beskrivelse

Under utviklingen av REST API-et diskuterte vi hvordan vi kunne følge **beste praksis** samtidig som vi beholdt en **responsiv og brukervennlig UI**.  
Et viktig spørsmål var hvor mange API-kall vi burde gjøre — for eksempel om hvert søk etter et dyr skulle være et eget kall.

Vi vurderte to tilnærminger:

1. **Få API-kall**, der mesteparten av logikken håndteres i frontend.
2. **Mange API-kall**, der backend gjør mer arbeid for å vise mer kunnskap.

Dette førte til en balanseutfordring der vi måtte vurdere **god REST-praksis** opp mot ønsket om å **demonstrere mer backend-kunnskap**.

### Tiltak forsøkt
- Vi implementerte en **automatisk forsinkelse på 0.5 sekunder** i handlekurven for å redusere antall API-kall.
- **Filtrering** ble lagt til frontend for å unngå unødvendige kall.
- Vi **utvidet backend** med et enkelt brukersystem for å demonstrere mer kunnskap, selv om det ikke var et krav i oppgaven.

Vi vurderte også å bare la applikasjonen gjøre mange API-kall, siden det er et lite prosjekt, men vi gikk bort fra dette etter diskusjon.  
Målet ble å **følge god praksis samtidig som vi viste teknisk bredde**.

### Lærdom

Vi lærte viktigheten av å:

- balansere **responsivitet**, **brukervennlighet** og **effektiv ressursbruk**
- forstå **hvilke API-kall som bør gjøres** og **hva som bør håndteres i frontend**
- planlegge hvordan **backend kan utvides** for å støtte flere funksjoner og vise mer teknisk innsikt

---
