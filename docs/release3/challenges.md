# I løpet av prosjektet har vi møtt flere utfordringer. I denne filen dokumenterer vi de to største.

## 1. Utfordring: Modulstruktur og prosjektorganisering

Beskrivelse:
En av de største utfordringene oppstod rett før fristen for release 2, da vi oppdaget at prosjektet ikke var modulert på riktig måte. Vi hadde plassert core, ui og persistence-modulene inne i en felles src-mappe, og de delte både module-info.java og pom.xml. Dette brøt med prinsippene for korrekt modularisering i et Java-prosjekt.

Tiltak forsøkt:
Vi oppdaget problemet på torsdag og valgte å bruke fredagen på å ferdigstille funksjonaliteten slik at prosjektet fungerte før vi startet selve omstruktureringen. Deretter begynte vi arbeidet med å dele opp prosjektet i separate moduler med egne pom.xml-filer og korrekt avhengighetsstyring. Dette krevde omfattende omorganisering av filstrukturen, samt justering av import-setninger og prosjektinnstillinger.

Lærdom:
Denne prosessen tok betydelig tid og skapte frustrasjon i gruppen, spesielt fordi avhengighetene mellom modulene gjorde endringene kompliserte. Vi lærte viktigheten av å sette opp riktig prosjektstruktur tidlig, og å forstå hvordan Maven og Java-moduler samhandler. Til neste prosjekt vil vi sikre at modulariseringen er korrekt før vi begynner med implementasjon.

## 2. Utfordring: Balanse responsiv UI for lagring av cart og REST api

Beskrivelse:
Under utviklingen av REST api-et hadde vi en del spørsmål om hvordan vi skulle følge god praksis, og samtidig ha en responsiv og brukervennlig UI. Vi hadde gode diskusjoner rundt hvor mange REST api kall man kan gjøre (f.eks. et eget kall hver gang man søker opp et dyr) og vi fant ut at man burde begrense antall kall til et minimum. Samtidig ville vi at backend skulle gjøre så mye som mulig for å vise mest mulig kunnskap, altså at vi gjorde mange kall og overlot minst mulig til frontend (f.eks. filtrering). Dette førte til en balanseutfordring der vi måtte veie opp god REST praksis med å vise mest mulig kunnskap i prosjektet.

Tiltak forsøkt:
Vi valgte å implementere en egen save knapp for handlevognen slik at vi kunne begrense antall api kall som blir gjort. Filtrering holder vi til frontend, slik at det ikke blir gjort for mange api kall, også har vi heller utvidet backend til å støtte et enkelt brukersystem (noe a la ntnu.1024.no). Selvom vi ikke trengte å utvide appen med noe ny funksjonalitet side vi skriver i React, så valgte vi å gjøre det for å veie opp for mindre logikk i backend Dette førte til en balanseutfordring der vi måtte veie Selvom vi ikke trengte å utvide appen med noe ny funksjonalitet side vi skriver i React, så valgte vi å gjøre det for å veie opp for mindre logikk i backend

Vi vurderte også å bare ha masse REST api kall uten hensyn til at dette er dårlig standard fordi dette er et lite prosjekt, og mest sannsynlig hadde det ikke påvirket ytelsen til applikasjonen. Vi gikk bort fra dette derimot etter mer diskusjon og brainstorming fordi vi ønsket å følge god praksis OG vise mer kunnskap.

Lærdom:
Vi lærte viktigheten av å balanse responsivitet og brukervennlighet med effektivitet og effektiv bruk av ressurser. Vi fikk erfaring med å implementere egne løsninger for å balanse disse kravene, og vi lærte viktigheten av å ha en god forståelse av hvilke kall som skal gjøres og hvilke som kan overlattes til frontend. Vi lærte også viktigheten av å ha en god forståelse av hvordan vi kan utvide backend for å støtte flere funksjonaliteter og for å vise mer kunnskap.
