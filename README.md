# HFTM Distributed Systems 2 – Starter-Projekt (Ausgangslage)

Starter- und Vorlageprojekt für das gemeinsame Klassenprojekt im Kurs **Distributed Systems 2** (IN351).

```
               ┌────────────────┐
               │ blog-frontend  │ (Port 3000)
               └───────┬────────┘
                       │ REST
                       ▼
┌──────────────┐ ┌──────────────┐      Kafka      ┌────────────────┐
│   Keycloak   │ │ blog-backend │ ──────────────> │ text-validator │
│ (Port 8180)  │ │ (Port 8080)  │ <────────────── │  (Port 8082)   │
└──────────────┘ └──────┬───────┘   Validation    └────────────────┘
                        │           (ab E05)
                        ▼ MySQL
                 ┌──────────────┐
                 │  blog-mysql  │ (Port 3306)
                 └──────────────┘
```

> **Tipp (Eigenes Git-Repository aufsetzen):**
> Nach dem Entpacken dieses Zips empfiehlt es sich, direkt ein eigenes lokales Git-Repository zu initialisieren, um die eigenen Fortschritte, Konfigurationen und Übungen während des Kurses sauber nachzuverfolgen:
> ```bash
> git init
> git add .
> git commit -m "Initial commit ausgangslage"
> ```

---

## Struktur

- `blog-backend/`: Quarkus REST-Service, Panache Entity, Keycloak OIDC Security, Flyway DB-Migration.
- `text-validator/`: Vorbereiteter Stub für die reaktive Text-Validierung (wird ab Einheit 04/05 ausgebaut).
- `blog-frontend/`: Vanilla HTML/JS Frontend (Tailwind via CDN).
- `keycloak/`: `blog-realm.json` (Realm-Konfiguration für Keycloak).
- `docker-compose.yml`: Compose-Setup für lokales Multi-Container Deployment.

---

## Systemvoraussetzungen

- **Java 25**
- **Container-Runtime**: Docker Desktop oder Podman
  - Für Podman auf Mac (M-Chips) einmalig Socket setzen:
    ```bash
    export DOCKER_HOST="unix://$(podman machine inspect --format '{{.ConnectionInfo.PodmanSocket.Path}}')"
    ```

---

## Starten

### Variante A: Dev-Modus
Startet den Backend-Service lokal. Quarkus Dev Services stellen MySQL und Keycloak automatisch im Hintergrund bereit.

1. **Blog-Backend**:
   ```bash
   cd blog-backend
   ./mvnw quarkus:dev
   ```
2. **Frontend**: Datei `blog-frontend/index.html` im Browser öffnen.
   - *Hinweis*: Keycloak-Port im Frontend prüfen (Dev Services vergibt dynamische Ports; Port im Terminal-Log oder Dev UI unter `http://localhost:8080/q/dev-ui/dev-services` ablesen). Demo-User: `alice` / `alice` (Rolle `admin`), `bob` / `bob` (Rolle `user`).

---

### Variante B: Compose-Modus
Startet den Basis-Stack (MySQL, Keycloak, Backend, Frontend):

1. **Quarkus-Apps kompilieren** (erzeugt die JARs für die Container-Images):
   ```bash
   cd blog-backend && ./mvnw package -DskipTests && cd ..
   ```

2. **Container-Images bauen und Stack starten**:
   ```bash
   # Mit Docker:
   docker compose up --build

   # Mit Podman:
   podman compose up --build
   ```

3. **Endpoints (Compose-Stack)**:
   - **Blog-Frontend**: [http://localhost:3000](http://localhost:3000) (Login: `alice` / `alice` [Admin], `bob` / `bob` [User])
   - **Blog-Backend & Swagger UI**: [http://localhost:8080/q/swagger-ui](http://localhost:8080/q/swagger-ui)
   - **Keycloak**: [http://localhost:8180](http://localhost:8180) (Admin-Konsole: `admin` / `admin`)

4. **Stoppen**:
   ```bash
   docker compose down
   # bzw.
   podman compose down
   ```
