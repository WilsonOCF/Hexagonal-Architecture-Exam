# Ejemplos de uso con curl

Base URL local: `http://localhost:8080`

## Crear una reserva

```bash
curl -X POST http://localhost:8080/api/v1/reservas \
  -H "Content-Type: application/json" \
  -d '{
    "codigoEquipo": "LAB-LAPTOP-01",
    "solicitante": "Ana Torres",
    "fechaInicio": "2026-09-10T09:00:00",
    "fechaFin": "2026-09-10T13:00:00",
    "tarifaPorHora": 50.00
  }'
```

## Consultar una reserva por id

```bash
curl http://localhost:8080/api/v1/reservas/d42b74a5-1ee0-45ba-bd98-2c0de08ad190
```

## Listar reservas (con filtros opcionales)

```bash
curl "http://localhost:8080/api/v1/reservas"
curl "http://localhost:8080/api/v1/reservas?codigoEquipo=LAB-LAPTOP-01"
curl "http://localhost:8080/api/v1/reservas?estado=ACTIVA"
curl "http://localhost:8080/api/v1/reservas?codigoEquipo=LAB-LAPTOP-01&estado=ACTIVA"
```

## Cancelar una reserva

```bash
curl -X PATCH http://localhost:8080/api/v1/reservas/d42b74a5-1ee0-45ba-bd98-2c0de08ad190/cancelacion
```
