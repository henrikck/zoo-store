# REST API-dokumentasjon

Denne dokumentasjonen beskriver formatet for forespørslene som støttes av REST-tjenesten.

---

## Eksempel: Animals API

| Metode     | URL                 | Beskrivelse                                           | Request-body             | Response-body                                | Statuskoder   |
| :--------- | :------------------ | :---------------------------------------------------- | :----------------------- | :------------------------------------------- | :------------ |
| **GET**    | `/api/animals`      | Hent alle dyr                                         | –                        | `[{ species , price, diet, imagePath}, ...]` | 200           |
| **PUT**    | `/api/cart/save`    | Legg til json fil med ny informasjon fra @requestbody | `{ name, species, age }` | `{ id, name, species }`                      | 201, 400      |
| **PUT**    | `/api/animals/{id}` | Oppdater eksisterende dyr                             | `{ name, species, age }` | `{ id, name, species }`                      | 200, 400, 404 |
| **DELETE** | `/api/animals/{id}` | Slett dyr med gitt ID                                 | –                        | –                                            | 204, 404      |

---

## Eksempel på forespørsel

```http
PUT /api/cart/api/addcart
Content-Type: application/json

{
    "species": "Lion",
    "price": "10000",
    "diet": "CARNIVORE",
    "imagePath": "/zoo/ui/pictures/Lion.png"
}
```

---

## Statuskode-oversikt

| Kategori                  | Kodeområde | Betydning                                              |
| :------------------------ | :--------- | :----------------------------------------------------- |
| 🟩 **2xx – Suksess**      | 200–299    | Forespørselen ble håndtert riktig                      |
| 🟨 **3xx – Omdirigering** | 300–399    | Klienten må følge en annen URL                         |
| 🟥 **4xx – Klientfeil**   | 400–499    | Feil på grunn av forespørselen (f.eks. manglende data) |
| ⬛ **5xx – Serverfeil**   | 500–599    | Serveren feilet under behandling                       |
