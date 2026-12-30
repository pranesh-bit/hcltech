# Day 38 — JWT Authentication, Refresh Rotation, Logout Revocation & IDOR Protection

## Topics Implemented
- Stateless HS256 JWT (`header.payload.signature`, `5-minute` / `300s` access TTL) in `JwtService` (`jjwt 0.12.6`).
- `JwtAuthenticationFilter` (`OncePerRequestFilter`) rejecting tampered or expired tokens with `401 Unauthorized` JSON.
- Persistent refresh token store (`RefreshTokenEntity`) supporting rotation on `/api/v1/auth/refresh` and server-side revocation on `/api/v1/auth/logout`.
- Ownership / anti-IDOR protection in `OrderController` (`alice` gets `200` on order `101`, `403 Forbidden` on `bob`'s order `102`).
- Sequence diagram in [AUTH_FLOW_DIAGRAM.md](./AUTH_FLOW_DIAGRAM.md) and Postman tests in [postman_collection.json](./postman_collection.json).

## Insurance Project Mapping (`project/`)
- `AuthController`, `AuthService`, `JwtService`, `JwtAuthenticationFilter`, and `RefreshTokenEntity` implement `/api/v1/auth/register`, `/login`, `/refresh`, and `/logout`.

## Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn clean test
```
