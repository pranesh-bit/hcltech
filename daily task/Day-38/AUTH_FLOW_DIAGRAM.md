# Auth Flow Sequence Diagram — Day 38 (JWT + Refresh Rotation + Logout Revocation)

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Auth as /api/v1/auth
    participant DB as refresh_tokens (JPA)
    participant Filter as JwtAuthenticationFilter
    participant OrderAPI as /api/v1/orders/{id}

    User->>Auth: POST /login (username, password)
    Auth->>DB: Store refreshToken (revoked=false)
    Auth-->>User: 200 { accessToken (5 min), refreshToken }

    User->>Filter: GET /orders/101 (Authorization: Bearer accessToken)
    Filter->>Filter: Verify HS256 signature & exp claim
    Filter->>OrderAPI: Set SecurityContext -> Check owner == alice (No IDOR)
    OrderAPI-->>User: 200 OK { owner: alice }

    User->>Filter: GET /orders/101 (expired or tampered token)
    Filter-->>User: 401 Unauthorized JSON

    User->>Auth: POST /refresh (refreshToken)
    Auth->>DB: Verify not revoked & not expired -> mark old revoked=true & save rotated token
    Auth-->>User: 200 { newAccessToken, newRefreshToken }

    User->>Auth: POST /logout (newRefreshToken)
    Auth->>DB: Mark revoked=true
    Auth-->>User: 204 No Content
```
