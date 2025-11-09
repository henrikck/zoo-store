# Prosjektbidrag

## henrikck

Gjennom prosjektet har jeg bidratt på flere områder, inkludert **dokumentasjon**, **frontend** og **backend**.  
Jeg har skrevet flere deler av dokumentasjonen, blant annet **Javadocs**, beskrivelser av **AI-verktøy**, *
*brukerhistorier**, *Challenge 1* og dokumentet som forklarer hvorfor vi valgte å bytte til **React**.  
I tillegg har jeg oppdatert **README-filer** for de ulike releasene.

På **frontend** har jeg jobbet med design og styling, blant annet ved å oppdatere **innloggingssiden** og **headeren
**.  
I de første releasene jobbet jeg mye med **brukergrensesnittet** og det visuelle uttrykket i **JavaFX**, før vi gikk
over til **React**.

På **backend** bidro jeg til å sette opp **serveren** og **REST API-et**, samt implementerte funksjonalitet for å lagre
**handlekurven til fil**.  
Jeg har også arbeidet med **prosjektstrukturen**, inkludert moduloppdeling og filorganisering.  
I tillegg har jeg tatt initiativ til å minne gruppen på møter og sikre at alle holdt seg oppdatert på fremdriften.

---

## sigurdws

I løpet av prosjektet har jeg bidratt på flere områder.  
Jeg har vært med på å sørge for at **frontend** (først i *JavaFX*, deretter i *React*) laster inn et **rutenett med
Animal-objekter** som hentes fra en **JSON-fil** i backend.

I *JavaFX*-versjonen innebar dette å lage en metode i kontrolleren som tok inn en liste med dyr, filtrerte den etter
brukerens spesifikasjoner og opprettet et nytt rutenett basert på dette.

I den siste releasen med *React* brukte jeg mye tid på å sette meg inn i **Spring Boot API-kallene**, og hvordan vi
kunne gjenbruke klassene fra *JavaFX*-versjonen for å populere React-frontenden med data fra backend.  
Dette gjorde at vi slapp å ha dyrene hardkodet i frontend.

Jeg har også skrevet mye dokumentasjon, blant annet flere **README-filer**, **Javadocs**, samt **teamwork.md**, *
*rest-format.md**, **code-quality.md** og **work-practices.md**.  
I tillegg laget jeg et **klassediagram** med *Mermaid*, som ble inkludert i **README.md** på rotnivå i en tidligere
release.

---

## sondrejk

Jeg har bidratt mye på **frontend**, blant annet med **innlogging**, **header** og deler av **Animal Grid**.  
Jeg har også skrevet **tester for frontend-komponentene**, samt dokumentasjon for vår **andre utfordring**.

På **backend** har jeg blant annet laget `generateAnimalsFromJson`-metoden i `ZooHelper`-klassen, som gjorde det enklere
å legge til nye dyr i butikken.  
Jeg utviklet den første versjonen av **filhåndtering**, der data ble lagret i en `.txt`-fil i den første releasen.

Jeg bidro også til å knytte **frontend** til **backend** ved å laste ned **Axios-pakken** og skrive et *Hello World*
-testkall som fungerte som mal for andre API-kall.

Sammen med Henrik jobbet jeg mye rett før **release 2** med å **dele opp pakkene** `core`, `ui` og `persistence` i tre
separate moduler med egne `pom.xml`- og `module-info.java`-filer.  
Til slutt, i **release 3**, bidro jeg til å oppdatere **JavaFX-klienten** slik at den var på nivå med **React-klienten
**.

---

## caspernj

I løpet av prosjektet har jeg bidratt på flere områder.  
Jeg har kommet med **idéer** til hvordan vi kunne løse ulike utfordringer som oppsto underveis i prosjektet.  
Jeg har skrevet **dokumentasjon**, samt laget **sekvensdiagrammer** og **klassediagrammer**.

Jeg bidro også til å endre **JavaFX-klienten** slik at den støttet **REST-kall**, sammen med Sondre.  
I tillegg var jeg med på å lage **innloggingssiden** i *JavaFX*.

I tidligere releaser bidro jeg også til **dokumentasjonen**, blant annet **Javadocs** og **work-practices.md**, samt
arbeid på **Java-backenden**.  
Jeg hadde begrenset erfaring med *React*, og valgte derfor å fokusere på områdene der jeg hadde mer kompetanse.

---

## vegste

Jeg har bidrat mye på **persistance** delen av prosjektet. I starten var det mye jobb med **JavaFX-klienten** som
handlet om å få konvertert fra og til JSON til våre egne selvdefinerte klasse Cart. Denne bruker blant annet et hashmap
med en selvdefinert klasse Animal som key, så man trenger en del deserializers og slikt for å få det til å fungere.

Når vi gikk over til **React** fikset jeg to REST-api endepunkter slik at du kan lagre og hente "Carts" gjennom kallene
fra backend. Jeg satt opp logikken rundt **users** og det var nokk en gang flere utfordringer rundt hvordan "Carts" kan
sendes og lages siden Java og React bruker forskjellig logikk.

Jeg har også skrevet noen **brukerhistorier**, blant annet til den siste releasen, og bistått en del når det kommer til
andre utfordringer rundt **Frontend** og axios. Jeg har også oppdatert **sequence diagrammer** i **dokumentasjon**.

---

## viljenav

I starten jobbet jeg mye med å fikse **tester** for **javafx**, i tillegg til å fikse mye av logikken for hvordan
handlekurven
skulle fungere, med å koble **Cart** klassen opp mot **json** filen som skulle lagre **staten** som handlekurven er i,
altså
antall dyr, pris osv.

Da vi gikk over til å bruke **react**, gjorde jeg mye av **frontenden**, både med styling og funksjonalitet spesielt
handlekurven og sortering/filtrering, og
jobbet med vegste for å koble **frontenden** opp mot **backenden** via to **REST-api endepunkter** slik at handlekurven
lagres på brukere
ved hjelp av blant annet **debouncing**, som sørger for at den blir lagret med faste intervaller. 