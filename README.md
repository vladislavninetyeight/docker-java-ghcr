# docker-java-ghcr

Минимальное Spring Boot HTTP-приложение для домашки: упаковка Java в Docker-образ (multistage) и публикация в GitHub Container Registry.

## Эндпоинты

- `GET /health` — JSON `{"status":"UP","app":"docker-java-ghcr","version":"1.0.0"}`

## Локальная сборка образа

Нужен Docker. Maven в образе ставится сам.

```bash
docker build -t docker-java-ghcr:local .
docker run --rm -p 8080:8080 --name docker-java-ghcr docker-java-ghcr:local
```

Проверка:

```bash
curl http://localhost:8080/health
```

## Опубликованный образ

Registry: GitHub Container Registry  
Образ: `ghcr.io/vladislavninetyeight/docker-java-ghcr`  
Понятный тег версии: `1.0.0`  
Дополнительно: `latest`, `sha-<commit>`

```bash
docker pull ghcr.io/vladislavninetyeight/docker-java-ghcr:1.0.0
docker run --rm -p 8080:8080 --name docker-java-ghcr ghcr.io/vladislavninetyeight/docker-java-ghcr:1.0.0
curl http://localhost:8080/health
```

Если пакет в GHCR ещё private, сначала:

```bash
echo $GITHUB_TOKEN | docker login ghcr.io -u USERNAME --password-stdin
```

Токен в README и репозиторий не кладём.

## Pipeline

Workflow: `.github/workflows/ci-cd.yml`

- триггеры: `push` в `main`, ручной `workflow_dispatch`
- джоба `build-and-push` собирает образ из `Dockerfile`, ставит теги `1.0.0`, `sha-<short>`, `latest` и пушит в GHCR
- логин в registry: `GITHUB_TOKEN`, права `packages: write`
- тегирование и публикация объединены в шагах `Extract image metadata` + `Build and push`

## Multistage

1. **build** — `maven:3.9.11-eclipse-temurin-21` собирает `target/app.jar`
2. **runtime** — `eclipse-temurin:21-jre`, в образе только JRE и jar. Исходники, Maven и JDK в финальный образ не попадают.
