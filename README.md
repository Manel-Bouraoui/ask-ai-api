# ask-ai-api

A Spring Boot 3.5 / Java 21 REST API that takes a question and returns an answer written by Claude (`claude-opus-5-5`), using the official Anthropic Java SDK.

## Endpoint

`POST /api/questions`

```json
{ "question": "What is the capital of France?" }
```

200 response:

```json
{ "answer": "Paris.", "model": "claude-opus-5-5" }
```

Errors come back as RFC 9457 problem JSON:

| Status | When |
|---|---|
| 400 | `question` is missing, blank, or longer than 8000 characters |
| 422 | The model declined to answer |
| 503 | Still rate-limited after the SDK's automatic retries |
| 502 | Bad credentials, an upstream API error, or the network is unreachable |

## Configuration

Settings live in `src/main/resources/application.yml` under `ai.*`. Any of them can be overridden with environment variables (e.g. `AI_EFFORT=high`).

- `model`: defaults to `claude-opus-5-5`
- `max-tokens`: 16000
- `effort`: `low` (fast and cheap for Q&A); use `medium`/`high` for harder questions
- `system-prompt`

If the safety classifier declines a request, server-side refusal fallbacks (`fallbacks: "default"`) are turned on so the API can retry on a suitable model.

## Credentials

Pick one:

- On your own machine: sign in with Anthropic's CLI (`ant auth login`). This uses a Claude Console account, which is separate from claude.ai.
- On a server or in CI: set `ANTHROPIC_API_KEY`, created in the Claude Console and kept in that platform's secret store.

## Run

```powershell
$env:ANTHROPIC_API_KEY = "<your key>"   # or: ant auth login
mvn spring-boot:run
```

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/questions -ContentType 'application/json' -Body '{"question":"What is the capital of France?"}'
```

## Test

```powershell
mvn test
```

The tests mock the AI client, so they need no credentials and cost nothing.

If you're behind a corporate TLS proxy and Maven fails with `PKIX path building failed`, tell Java to use the Windows certificate store:

```powershell
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"
```
