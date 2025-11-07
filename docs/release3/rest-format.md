# REST API-dokumentasjon

Denne dokumentasjonen beskriver formatet for forespørslene som støttes av REST-tjenesten.

---

## Eksempel: Animals API

| Metode  | URL                 | Beskrivelse                                           | Request-body                                                                                                                                             | Response-body                                                                     | Statuskoder   |
| :------ | :------------------ | :---------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------- | :------------ |
| **GET** | `/api/animals`      | Hent alle dyr                                         | –                                                                                                                                                        | `[{ species , price, diet, imagePath}, ...]` <br>_Type_: `List<Animal>`           | 200           |
| **GET** | `/api/cart/mycart`  | Hent bruker sin personlige cart                       | `{ username }` <br>_Type_: `String`                                                                                                                      | `{ "species1": amount1, "species2": amount2 }` <br>_Type_: `Map<String, Integer>` | 200, 400, 404 |
| **PUT** | `/api/cart/save`    | Legg til json fil med ny informasjon fra @requestbody | `{ species, price, diet, imagePath, quantity }` <br>_Type:_ `Map<String, Object>`                                                                        | -                                                                                 | 201, 400      |
| **PUT** | `/api/cart/addcart` | Legg til dyr i brukerens handlekurv                   | `{ "cartItems": [{ "species": "Lion", "price": 1000, "quantity": 2, "imagePath": "lion.png", "diet": "CARNIVORE" }] }` <br>_Type_: `Map<String, Object>` | –                                                                                 | 200, 400      |

---

## Eksempel på forespørsel

### PUT `/api/cart/save`

Lagrer handlekurven til fil på serveren.

- **Content-Type:** `application/json`
- **Krever body:** ✅ Ja
- **Svar:** Tom body
- **Status (typisk):** `200 OK` (eller `204 No Content`)

### Request-body (eksempel)

```json
{
  "cartItems": [
    {
      "species": "Lion",
      "price": 10000,
      "diet": "CARNIVORE",
      "imagePath": "/zoo/fxui/pictures/Lion.png",
      "quantity": 2
    },
    {
      "species": "Elephant",
      "price": 20000,
      "diet": "HERBIVORE",
      "imagePath": "/zoo/fxui/pictures/Elephant.png",
      "quantity": 1
    }
  ]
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
