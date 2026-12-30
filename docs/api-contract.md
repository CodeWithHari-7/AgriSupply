# AgriSupply API Contract

**Status:** Finalized for frontend/backend implementation  
**Base URL (local development):** `http://localhost:8081`  
**API prefix:** `/api`  
**Content type:** `application/json` for request and response bodies

This document is the shared contract for the frontend and backend. Implement the paths, HTTP methods, field names, data types, and response envelopes exactly as specified here. Do not independently rename fields or invent alternate routes. If a change is needed, update this document and coordinate it with all team members first.

## 1. Common conventions

### 1.1 Identifiers and data types

- All resource IDs are server-generated positive integers represented as JSON numbers (Java `Long`).
- Phone numbers are strings, not numbers, so leading zeroes are preserved.
- Farmer phone numbers must be unique.
- Fertilizer prices are decimal values (Java `BigDecimal`); JSON examples use numbers such as `300.50`.
- Fertilizer quantities and requested quantities are positive whole numbers (Java `Integer`).
- Dates and timestamps are ISO 8601 strings. Request dates are returned in the server's configured timezone/offset.
- Request status is one of `PENDING`, `APPROVED`, or `REJECTED`.

### 1.2 Success response envelope

Every successful endpoint returns this envelope:

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {}
}
```

The `data` value is an object for a single resource or summary, and an array for collection endpoints. A successful DELETE returns `data: null`.

### 1.3 Error response envelope

Every API error returns this envelope:

```json
{
  "success": false,
  "message": "A human-readable error message",
  "data": null,
  "errors": null
}
```

For validation errors, `errors` is an object whose keys are request field names and whose values are validation messages:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": null,
  "errors": {
    "phoneNumber": "Phone number must contain exactly 10 digits"
  }
}
```

Use these HTTP status codes:

| HTTP status | Use |
|---|---|
| `200 OK` | Successful read, update, approve, or reject |
| `201 Created` | Successful resource creation |
| `400 Bad Request` | Invalid or missing request fields, malformed JSON |
| `404 Not Found` | Requested farmer, fertilizer, or request ID does not exist |
| `409 Conflict` | Duplicate farmer phone number, insufficient stock, or request already processed |
| `500 Internal Server Error` | Unexpected server-side failure |

Do not return HTTP 200 for an error. Error messages must not expose stack traces, SQL, credentials, or other internal details.

## 2. Farmer Management

### 2.1 Farmer fields

| Field | Type | Required | Rules |
|---|---|---:|---|
| `farmerId` | Long | Response only | Server-generated |
| `farmerName` | String | Yes | Non-blank |
| `phoneNumber` | String | Yes | Exactly 10 digits; unique |
| `address` | String | Yes | Non-blank |
| `village` | String | Yes | Non-blank |

### 2.2 Create farmer

**POST** `/api/farmers`

Request:

```json
{
  "farmerName": "Ravi Kumar",
  "phoneNumber": "9876543210",
  "address": "12 Main Road",
  "village": "Coimbatore"
}
```

Success: `201 Created`

```json
{
  "success": true,
  "message": "Farmer created successfully",
  "data": {
    "farmerId": 1,
    "farmerName": "Ravi Kumar",
    "phoneNumber": "9876543210",
    "address": "12 Main Road",
    "village": "Coimbatore"
  }
}
```

If the phone number already exists, return `409 Conflict` with message `Farmer phone number already exists`.

### 2.3 Get all farmers

**GET** `/api/farmers`

Success: `200 OK`

```json
{
  "success": true,
  "message": "Farmers retrieved successfully",
  "data": [
    {
      "farmerId": 1,
      "farmerName": "Ravi Kumar",
      "phoneNumber": "9876543210",
      "address": "12 Main Road",
      "village": "Coimbatore"
    }
  ]
}
```

Return an empty array when no farmers exist.

### 2.4 Get farmer by ID

**GET** `/api/farmers/{id}`

Example: `GET /api/farmers/1`

Success: `200 OK`; unknown ID: `404 Not Found`.

### 2.5 Update farmer

**PUT** `/api/farmers/{id}`

Request body contains all editable farmer fields:

```json
{
  "farmerName": "Ravi Kumar",
  "phoneNumber": "9876543211",
  "address": "15 Lake Road",
  "village": "Pollachi"
}
```

Success: `200 OK`, with the updated farmer in `data`. If the new phone number belongs to another farmer, return `409 Conflict`. If the ID does not exist, return `404 Not Found`.

### 2.6 Delete farmer

**DELETE** `/api/farmers/{id}`

Success: `200 OK`

```json
{
  "success": true,
  "message": "Farmer deleted successfully",
  "data": null
}
```

Unknown ID: `404 Not Found`. If the farmer has fertilizer requests, do not silently orphan those records; return `409 Conflict` and explain that the farmer has existing requests (unless the team later agrees on a different deletion policy).

## 3. Fertilizer Management

### 3.1 Fertilizer fields

| Field | Type | Required | Rules |
|---|---|---:|---|
| `fertilizerId` | Long | Response only | Server-generated |
| `fertilizerName` | String | Yes | Non-blank |
| `fertilizerType` | String | Yes | Non-blank |
| `price` | BigDecimal | Yes | Greater than or equal to 0 |
| `availableQuantity` | Integer | Yes | Greater than or equal to 0 |
| `minimumStockLevel` | Integer | Yes | Greater than or equal to 0 |

### 3.2 Create fertilizer

**POST** `/api/fertilizers`

Request:

```json
{
  "fertilizerName": "Urea",
  "fertilizerType": "Nitrogen",
  "price": 300.50,
  "availableQuantity": 100,
  "minimumStockLevel": 20
}
```

Success: `201 Created`

```json
{
  "success": true,
  "message": "Fertilizer created successfully",
  "data": {
    "fertilizerId": 1,
    "fertilizerName": "Urea",
    "fertilizerType": "Nitrogen",
    "price": 300.50,
    "availableQuantity": 100,
    "minimumStockLevel": 20
  }
}
```

### 3.3 Get all fertilizers

**GET** `/api/fertilizers`

Success: `200 OK`; `data` is an array of fertilizer objects using the fields above. Return an empty array when none exist.

### 3.4 Get fertilizer by ID

**GET** `/api/fertilizers/{id}`

Success: `200 OK`; unknown ID: `404 Not Found`.

### 3.5 Update fertilizer

**PUT** `/api/fertilizers/{id}`

Request body contains all editable fertilizer fields:

```json
{
  "fertilizerName": "Urea",
  "fertilizerType": "Nitrogen",
  "price": 315.75,
  "availableQuantity": 120,
  "minimumStockLevel": 25
}
```

Success: `200 OK`, with the updated fertilizer in `data`. Unknown ID: `404 Not Found`.

### 3.6 Delete fertilizer

**DELETE** `/api/fertilizers/{id}`

Success: `200 OK` with `data: null`. Unknown ID: `404 Not Found`. If existing requests refer to the fertilizer, return `409 Conflict` rather than leaving broken references.

### 3.7 Get low-stock fertilizers

**GET** `/api/fertilizers/low-stock`

Success: `200 OK`; `data` is an array containing fertilizers whose `availableQuantity` is less than or equal to `minimumStockLevel`. Return an empty array if none are low on stock.

## 4. Fertilizer Request Management

### 4.1 Request fields

| Field | Type | Required | Rules |
|---|---|---:|---|
| `requestId` | Long | Response only | Server-generated |
| `farmerId` | Long | Create request | Must reference an existing farmer |
| `fertilizerId` | Long | Create request | Must reference an existing fertilizer |
| `requestedQuantity` | Integer | Create request | Greater than 0 |
| `requestDate` | String | Response only | ISO 8601 date/time |
| `requestStatus` | String | Response only | `PENDING`, `APPROVED`, or `REJECTED` |
| `rejectionReason` | String or null | Reject action/response | Required when rejecting; null otherwise |

### 4.2 Create fertilizer request

**POST** `/api/requests`

Request:

```json
{
  "farmerId": 1,
  "fertilizerId": 1,
  "requestedQuantity": 10
}
```

Success: `201 Created`

```json
{
  "success": true,
  "message": "Fertilizer request created successfully",
  "data": {
    "requestId": 1,
    "farmerId": 1,
    "fertilizerId": 1,
    "requestedQuantity": 10,
    "requestDate": "2026-12-30T14:30:00Z",
    "requestStatus": "PENDING",
    "rejectionReason": null
  }
}
```

The create operation validates that the farmer and fertilizer exist and that the requested quantity is positive. It creates a `PENDING` request. Do not deduct stock at request creation. Insufficient stock is checked when the request is approved.

### 4.3 Get all requests

**GET** `/api/requests`

Success: `200 OK`; `data` is an array of request objects using the fields above. Return an empty array when none exist.

### 4.4 Get request by ID

**GET** `/api/requests/{id}`

Success: `200 OK`; unknown ID: `404 Not Found`.

### 4.5 Approve request

**PUT** `/api/requests/{id}/approve`

No request body is required.

Success: `200 OK`

```json
{
  "success": true,
  "message": "Fertilizer request approved successfully",
  "data": {
    "requestId": 1,
    "farmerId": 1,
    "fertilizerId": 1,
    "requestedQuantity": 10,
    "requestDate": "2026-12-30T14:30:00Z",
    "requestStatus": "APPROVED",
    "rejectionReason": null
  }
}
```

Approval rules:

1. The request must exist and be `PENDING`.
2. The fertilizer must have at least the requested quantity in stock.
3. Deduct the requested quantity exactly once and change the status to `APPROVED`.
4. The stock deduction and status update must occur in one database transaction.
5. Repeated approval or approval after rejection returns `409 Conflict`.
6. Insufficient stock returns `409 Conflict` and must not change the request status or stock.

### 4.6 Reject request

**PUT** `/api/requests/{id}/reject`

A rejection reason is mandatory.

Request:

```json
{
  "rejectionReason": "Requested quantity is not available for allocation"
}
```

Success: `200 OK`

```json
{
  "success": true,
  "message": "Fertilizer request rejected successfully",
  "data": {
    "requestId": 1,
    "farmerId": 1,
    "fertilizerId": 1,
    "requestedQuantity": 10,
    "requestDate": "2026-12-30T14:30:00Z",
    "requestStatus": "REJECTED",
    "rejectionReason": "Requested quantity is not available for allocation"
  }
}
```

The request must exist and be `PENDING`. A missing or blank rejection reason returns `400 Bad Request`. Rejection does not change fertilizer stock. Repeated rejection or rejection after approval returns `409 Conflict`.

## 5. Admin Dashboard

### 5.1 Get dashboard summary

**GET** `/api/dashboard/summary`

Success: `200 OK`

```json
{
  "success": true,
  "message": "Dashboard summary retrieved successfully",
  "data": {
    "totalFarmers": 120,
    "totalFertilizers": 8,
    "totalRequests": 45,
    "pendingRequests": 12,
    "approvedRequests": 25,
    "rejectedRequests": 8,
    "lowStockFertilizers": 2
  }
}
```

All values are non-negative integers. The numbers above are illustrative examples, not fixed values.

## 6. Endpoint summary

| Feature | Method | Endpoint |
|---|---|---|
| Create farmer | POST | `/api/farmers` |
| List farmers | GET | `/api/farmers` |
| Get farmer | GET | `/api/farmers/{id}` |
| Update farmer | PUT | `/api/farmers/{id}` |
| Delete farmer | DELETE | `/api/farmers/{id}` |
| Create fertilizer | POST | `/api/fertilizers` |
| List fertilizers | GET | `/api/fertilizers` |
| Get fertilizer | GET | `/api/fertilizers/{id}` |
| Update fertilizer | PUT | `/api/fertilizers/{id}` |
| Delete fertilizer | DELETE | `/api/fertilizers/{id}` |
| List low-stock fertilizers | GET | `/api/fertilizers/low-stock` |
| Create request | POST | `/api/requests` |
| List requests | GET | `/api/requests` |
| Get request | GET | `/api/requests/{id}` |
| Approve request | PUT | `/api/requests/{id}/approve` |
| Reject request | PUT | `/api/requests/{id}/reject` |
| Dashboard summary | GET | `/api/dashboard/summary` |
| Health check | GET | `/api/health` |

## 7. Implementation responsibilities and integration notes

- **Backend developer:** Implement the routes, validations, business rules, HTTP status codes, and JSON envelopes in this contract.
- **Frontend developer:** Use the exact endpoint paths and JSON field names in this contract. Use the shared response envelope to display success and error messages.
- **Team leader/integration:** Keep this document as the source of truth and coordinate any approved changes before merging.

The local base URL is `http://localhost:8081` for development. The frontend should keep the API base URL in one configurable location. When deployed behind the project's Nginx reverse proxy, the frontend should call relative paths such as `/api/farmers`.

CORS, if needed for a separately hosted local frontend, must allow the actual frontend origin used by the team. Do not assume a port without checking the frontend run configuration.

**Important:** This contract defines the API shape and behavior. It does not mean every endpoint has already been implemented. The backend implementation must be tested against these examples before frontend integration is considered complete.
