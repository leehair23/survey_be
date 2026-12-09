## Entities:

```
- Auth
- User
- Survey
- Question
- Option

```

## Structure:

```
controller  →  service  →  repository
   DTOs                    entity

```

## How to start

- Run this first to load the env variables to the powershell

```bash
./load_env.ps1
```

- Run docker-compose with env (ALWAYS run with .env if every credential is needed)

```bash
docker-compose --env-file .env up -d --build
```

- Bring it down

```bash
docker-compose down -v
```

- Check the credentials

```bash
docker inspect postgres-db --format '{{range .Config.Env}}{{println .}}{{end}}' | Select-String POSTGRES
docker exec -it postgres-db psql -U admin -d survey_db -c "SELECT * FROM users;"
```

- Run this before starting the Android app

```bash
adb reverse tcp:8080 tcp:8080
```
