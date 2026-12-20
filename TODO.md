# `TODO`

### Improvements
- No `.env` files (Spring profiles pending)

## Known Issues
- **Swagger UI "Failed to fetch" in GitHub Codespaces:** Verified `./mvnw test` passes and direct `GET /api/v1/devices` requests succeed, but calling endpoints from the forwarded Swagger UI origin can fail due to Codespaces port-forwarding visibility/HTTPS proxy behavior. Follow-up: configure a relative OpenAPI server URL (`/`) and verify forwarded port visibility.