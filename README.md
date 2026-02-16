# Dispatch Load Balancer

A production-grade Spring Boot REST API that optimally allocates delivery orders to vehicles using a priority-aware, distance-minimizing greedy dispatch algorithm.

## Problem Overview

Given a set of delivery orders (each with location, weight, and priority) and a fleet of vehicles (each with capacity and starting location), the system computes an optimal assignment of orders to vehicles that:

- **Never exceeds** vehicle capacity
- **Prioritizes** HIGH → MEDIUM → LOW orders
- **Minimizes** total travel distance using the Haversine formula
- Handles edge cases and invalid input gracefully

## Architecture

```
com.freight.dispatch
├── config/           # CORS configuration
├── controller/       # REST endpoints
├── dto/              # Request/Response objects
├── entity/           # Domain models (Order, Vehicle, Priority)
├── exception/        # Custom exceptions + @ControllerAdvice handler
├── service/          # Service interface
│   └── impl/         # Dispatch algorithm implementation
└── util/             # Haversine distance calculator
```

**Layering**: Controller → Service (interface) → ServiceImpl → Utility

## Dispatch Strategy

### Algorithm: Priority-First Nearest-Vehicle Greedy

1. **Sort** all orders by priority: HIGH(0) → MEDIUM(1) → LOW(2) using stable sort
2. **For each order** (in priority order):
   - Evaluate all vehicles with `remainingCapacity ≥ order.packageWeight`
   - Compute incremental Haversine distance from vehicle's last assigned location
   - Select the vehicle with **minimum incremental distance**
   - **Tie-breaking**: lower totalLoad → lexicographically smaller vehicleId
   - Update vehicle's totalLoad, totalDistance, and lastKnownLocation
3. Orders that cannot fit in any vehicle are marked **unassigned**

### Why Greedy?

| Aspect | Greedy | Optimal (ILP) |
|--------|--------|---------------|
| Complexity | O(N·V) | NP-hard |
| 10k orders | < 1 second | Impractical |
| Quality | Near-optimal | Globally optimal |

### Haversine Formula

Standard spherical-earth distance using R = 6371 km. Returns distance in kilometers.

### Complexity

- Sorting: **O(N log N)**
- Assignment: **O(N × V)** — for each of N orders, scan V vehicles
- Total: **O(N log N + N·V)**

## API Documentation

### POST /api/dispatch/orders

Add delivery orders to the system.

**Request:**
```json
[
  {
    "orderId": "ORD-001",
    "latitude": 12.9716,
    "longitude": 77.5946,
    "address": "MG Road, Bangalore",
    "packageWeight": 5.0,
    "priority": "HIGH"
  },
  {
    "orderId": "ORD-002",
    "latitude": 28.7041,
    "longitude": 77.1025,
    "address": "Connaught Place, Delhi",
    "packageWeight": 12.0,
    "priority": "MEDIUM"
  }
]
```

**Response (201 Created):**
```json
{
  "message": "Successfully added 2 order(s)"
}
```

### POST /api/dispatch/vehicles

Add vehicles to the fleet.

**Request:**
```json
[
  {
    "vehicleId": "VH-001",
    "capacity": 50.0,
    "currentLatitude": 12.9352,
    "currentLongitude": 77.6245,
    "currentAddress": "Warehouse, Bangalore"
  },
  {
    "vehicleId": "VH-002",
    "capacity": 40.0,
    "currentLatitude": 28.6862,
    "currentLongitude": 77.1124,
    "currentAddress": "Depot, Delhi"
  }
]
```

**Response (201 Created):**
```json
{
  "message": "Successfully added 2 vehicle(s)"
}
```

### GET /api/dispatch/plan

Generate the optimized dispatch plan.

**Response (200 OK):**
```json
{
  "assignments": [
    {
      "vehicleId": "VH-001",
      "capacity": 50.0,
      "currentAddress": "Warehouse, Bangalore",
      "assignedOrders": [
        {
          "orderId": "ORD-001",
          "latitude": 12.9716,
          "longitude": 77.5946,
          "address": "MG Road, Bangalore",
          "packageWeight": 5.0,
          "priority": "HIGH"
        }
      ],
      "totalLoad": 5.0,
      "totalDistance": 5.23
    },
    {
      "vehicleId": "VH-002",
      "capacity": 40.0,
      "currentAddress": "Depot, Delhi",
      "assignedOrders": [
        {
          "orderId": "ORD-002",
          "latitude": 28.7041,
          "longitude": 77.1025,
          "address": "Connaught Place, Delhi",
          "packageWeight": 12.0,
          "priority": "MEDIUM"
        }
      ],
      "totalLoad": 12.0,
      "totalDistance": 2.15
    }
  ],
  "unassignedOrderIds": [],
  "totalOrders": 2,
  "totalVehicles": 2,
  "assignedCount": 2,
  "unassignedCount": 0
}
```

### Error Response Format

```json
{
  "timestamp": "2026-02-12T23:00:00",
  "status": 400,
  "message": "Validation failed",
  "details": {
    "packageWeight": "Package weight must be positive",
    "orderId": "Order ID is required"
  }
}
```

## How to Run

### Prerequisites

- Java 17+
- Maven 3.9+

### Run Locally

```bash
mvn clean install
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

### Run with Docker

```bash
docker build -t dispatch-load-balancer .
docker run -p 8080:8080 dispatch-load-balancer
```

## How to Test

### Run Unit & Integration Tests

```bash
mvn test
```

### Test with Postman

1. Start the application
2. **POST** `http://localhost:8080/api/dispatch/orders` with the sample orders JSON above
3. **POST** `http://localhost:8080/api/dispatch/vehicles` with the sample vehicles JSON above
4. **GET** `http://localhost:8080/api/dispatch/plan` to see the optimized dispatch plan

## Validation Rules

| Field | Validation |
|-------|-----------|
| orderId | Required, non-blank |
| latitude | Required, -90 to 90 |
| longitude | Required, -180 to 180 |
| address | Required, non-blank |
| packageWeight | Required, positive |
| priority | Required, must be HIGH/MEDIUM/LOW |
| vehicleId | Required, non-blank |
| capacity | Required, positive |

## Future Improvements

- **KD-tree or R-tree** spatial indexing for O(log V) nearest-vehicle lookup
- **Priority queues** ordered by remaining capacity for faster filtering
- **Parallel dispatch** for independent vehicle zones
- **Database persistence** (PostgreSQL/H2) replacing in-memory storage
- **WebSocket notifications** for real-time dispatch updates
- **Route optimization** within each vehicle's assigned orders (TSP)
- **Dynamic re-dispatch** when new orders arrive mid-route
