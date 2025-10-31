I løpet av prosjektet har vi møtt flere utfordringer. I denne filen dokumenterer vi de to største.

1. Utfordring: Modulstruktur og prosjektorganisering

Beskrivelse:
En av de største utfordringene oppstod rett før fristen for release 2, da vi oppdaget at prosjektet ikke var modulert på riktig måte. Vi hadde plassert core, ui og persistence-modulene inne i en felles src-mappe, og de delte både module-info.java og pom.xml. Dette brøt med prinsippene for korrekt modularisering i et Java-prosjekt.

Tiltak forsøkt:
Vi oppdaget problemet på torsdag og valgte å bruke fredagen på å ferdigstille funksjonaliteten slik at prosjektet fungerte før vi startet selve omstruktureringen. Deretter begynte vi arbeidet med å dele opp prosjektet i separate moduler med egne pom.xml-filer og korrekt avhengighetsstyring. Dette krevde omfattende omorganisering av filstrukturen, samt justering av import-setninger og prosjektinnstillinger.

Lærdom:
Denne prosessen tok betydelig tid og skapte frustrasjon i gruppen, spesielt fordi avhengighetene mellom modulene gjorde endringene kompliserte. Vi lærte viktigheten av å sette opp riktig prosjektstruktur tidlig, og å forstå hvordan Maven og Java-moduler samhandler. Til neste prosjekt vil vi sikre at modulariseringen er korrekt før vi begynner med implementasjon.