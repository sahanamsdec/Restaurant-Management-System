# Restaurant Manager — Angular frontend

A deliberately simple Angular 18 frontend for the accompanying Spring Boot restaurant reservation backend.

## Requirements

- Node.js 18.19+ (or Node 20+)
- npm
- The Spring Boot backend running on `http://localhost:8080`
- MySQL configured for the backend

## Run locally

1. Open this folder (`restaurant-ui`) in VS Code.
2. Open a terminal in this folder.
3. Install dependencies once:

   ```bash
   npm install
   ```

4. Start Angular:

   ```bash
   npm start
   ```

5. Open `http://localhost:4200`.

The development proxy in `proxy.conf.json` forwards `/api` requests to `http://localhost:8080`. Keep the Spring Boot backend running in a separate terminal.

## Backend endpoints used

- `GET /api/dashboard/summary`
- `/api/reservations` — list, create, edit, delete
- `GET /api/reservations/availability?date=...&startTime=...&endTime=...&guests=...`
- `PUT /api/reservations/{id}/check-in`
- `PUT /api/reservations/{id}/cancel`
- `PUT /api/reservations/{id}/complete`
- `/api/customers`
- `/api/dining-tables`
- `/api/menu-categories`
- `/api/menu-items`

## Important integration details

- Reservation responses use nested `customer` and `diningTable` objects. The UI reads those exact fields.
- Reservation create/update requests send `customerId` and `tableId`, as required by `ReservationRequest`.
- The backend generates reservation codes. The UI does not send a reservation code.
- Reservation status actions use the backend's dedicated endpoints rather than sending a made-up status value in a generic update.
- Availability uses the query parameter `guests` (not `guestCount`).
- Dining table statuses are `ACTIVE` and `INACTIVE`.
- Menu item requests send `categoryId`; menu item responses contain the nested `category` object.

## Build

```bash
npm run build
```

The production build is written to `dist/restaurant-ui`.
