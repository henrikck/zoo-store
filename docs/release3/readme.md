# ZOO  

## Informasjon om appen  
ZOO er en nettbutikk der brukeren kan logge inn, søke etter dyr og legge dem til i en handlekurv.  
I denne releasen har vi delt prosjektet i en backend og en frontend, forbedret kodekvaliteten og lagt til ny funksjonalitet.  

## Mål for denne releasen  
- Dele applikasjonen i en backend (Java med Spring Boot) og en frontend (React)  
- Implementere et REST-API for kommunikasjon mellom klient og server  
- Forbedre brukergrensesnittet for handlekurven  
- Legge til innlogging  
- Implementere søk og sortering av dyr  

## Arkitektur  
**Backend:**  
- Utviklet i Java med Spring Boot  
- Tilbyr et REST-API som håndterer forespørsler fra klienten  
- Bygges med Maven  
- Testes med JUnit, CheckStyle og SpotBugs  

**Frontend:**  
- Utviklet i React med Vite  
- Kommuniserer med REST-API-et  
- Kvalitetssikret med Prettier  
- Bruker en JSON-fil som datagrunnlag  

## Ny funksjonalitet  
- Innlogging  
- Søking etter dyr  
- Sortering etter pris og navn  
- Handlekurv med mulighet til å legge til og fjerne dyr  
- Oppdatert, mer responsivt og brukervennlig grensesnitt  

## Kodekvalitet og arbeidsvaner  
- All kode er koblet til issues i GitLab  
- Endringer håndteres gjennom pull requests med code review  
- Kvalitetssikring utføres med CheckStyle, SpotBugs og Prettier  
- Dokumentasjon og UML-diagrammer ligger i `/docs/release3`

## Brukerhistorie 6
Miriam Johanson er helt tom for lagringsplass på pc'en hennes. Heldigvis har Zoo en nettside som kjøres på React slik at hun kan bruke applikasjonen uten å kjøre den lokalt.