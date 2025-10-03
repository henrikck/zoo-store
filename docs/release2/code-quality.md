# Code Quality

Vi har hatt fokus på å holde koden ryddig, testbar og lett å vedlikeholde. For å oppnå dette har vi fulgt noen enkle prinsipper og brukt verktøy som hjelper oss å opprettholde kvaliteten.

## Testing
- Vi skriver **enhetstester** for viktige deler av funksjonaliteten.  
- Testene kjøres før vi merger kode til `main`, slik at vi unngår å introdusere feil.  
- For Java-koden bruker vi **JUnit** som testverktøy.  

## Kodegjennomgang
- Alle pull requests må gjennomgås av minst ett annet gruppemedlem før de merges.  
- Dette bidrar til å fange opp feil tidlig og sørger for at flere har innsikt i koden.  

## Verktøy og innstillinger
- Vi følger en enhetlig **kode-stil** for å gjøre koden mer lesbar.  
- Vi bruker **Checkstyle** til å sjekke at koden følger stilkravene (innrykk, navngivning, javadoc, osv.).  
- Vi bruker også **SpotBugs** for å oppdage potensielle feil og svakheter i koden (f.eks. nullpekerfeil, ressurslekkasjer eller ubrukte variabler).  
- Formatteringsverktøy i IDE-en sørger for konsistent struktur og innrykk.  

## Refaktorering
- Når vi oppdager uheldig struktur eller duplisert kode, setter vi av tid til **refaktorering**.  
- Vi forsøker å holde metodene korte og med tydelig ansvar, i tråd med “clean code”-prinsipper.  

---

Dette gir oss en felles forståelse av hvordan vi sikrer kodekvalitet i prosjektet og legger et grunnlag for videre arbeid.
