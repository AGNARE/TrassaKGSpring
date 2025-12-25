# Mobile Integration Guide: Trips API

This guide describes the endpoints for managing trips in the TrassaKG system.

## 1. Create Trip
**Endpoint**: `POST /api/trips`
**Auth**: Required (Bearer Token), Role: `DRIVER`

### Request Body
```json
{
  "fromLocation": "Bishkek",
  "toLocation": "Osh",
  "departureTime": "2025-12-25T10:00:00",
  "price": 500.0,
  "availableSeats": 4,
  "description": "Comfortable car, no smoking."
}
```

### Response Body (200 OK)
```json
{
  "id": 1,
  "driverName": "John Doe",
  "fromLocation": "Bishkek",
  "toLocation": "Osh",
  "departureTime": "2025-12-25T10:00:00",
  "price": 500.0,
  "availableSeats": 4,
  "description": "Comfortable car, no smoking.",
  "status": "ACTIVE"
}
```

---

## 2. Search Trips
**Endpoint**: `GET /api/trips`
**Auth**: Required (Bearer Token)

### Query Parameters
- `from` (String): Starting location.
- `to` (String): Destination.
- `startTime` (ISO DateTime): Search for trips starting after this time.

**Example**: `/api/trips?from=Bishkek&to=Osh&startTime=2025-12-25T00:00:00`

### Response Body (200 OK)
```json
[
  {
    "id": 1,
    "driverName": "John Doe",
    "fromLocation": "Bishkek",
    "toLocation": "Osh",
    "departureTime": "2025-12-25T10:00:00",
    "price": 500.0,
    "availableSeats": 4,
    "description": "Comfortable car, no smoking.",
    "status": "ACTIVE"
  }
]
```

---

## 3. Get Trip Details
**Endpoint**: `GET /api/trips/{id}`
**Auth**: Required (Bearer Token)

### Response Body (200 OK)
```json
{
  "id": 1,
  "driverName": "John Doe",
  "fromLocation": "Bishkek",
  "toLocation": "Osh",
  "departureTime": "2025-12-25T10:00:00",
  "price": 500.0,
  "availableSeats": 4,
  "description": "Comfortable car, no smoking.",
  "status": "ACTIVE"
}
```

---

## Error Codes
- `400 Bad Request`: Invalid input data or missing parameters.
- `401 Unauthorized`: Missing or invalid Bearer token.
- `403 Forbidden`: User does not have the required role (e.g., trying to create a trip as a PASSENGER).
- `404 Not Found`: Trip with the specified ID does not exist.
