# PoltLoc Content Service

Owns the Postgres database for curated content. Performs ingestion (scrape → process → curate) and exposes read APIs to clients via the API Gateway. The frontend never talks directly to Postgres.

## Responsibilities
- Write (ingestion/curation):
    1) Scheduled scraping of government sites
    2) Parse documents (PDF/HTML) and extract text
    3) Optional AI summarization/enrichment
    4) Persist curated, deduplicated content to Postgres
- Read (API):
    - Provide endpoints to list/search/fetch curated content for the frontend

This applies a logical CQRS split (separate modules for reads vs writes) inside a single service. Split into two services later only if scaling or team boundaries require it.

## High-level Flow
Ingestion (internal):
ContentUpdateScheduler (cron)
    → ContentScrapingService (Jsoup/HTTP)
    → DocumentProcessingService (PDFBox/Tika, HTML parsing)
    → AiSummarizationService (Spring AI + provider) [optional]
    → ContentStorageService + ContentTagService (JPA → Postgres, dedup/index)

Read (external):
Frontend → API Gateway → Content Service (REST) → Postgres

## API (initial contract)
- GET /api/content?page={n}&size={m}&q={query}&tags={commaList}
- GET /api/content/{id}
- Admin/Internal (secured):
    - POST /internal/ingest/trigger

Pagination required; add filtering by tags/date as needed. Gateway validates JWT; admin endpoints require appropriate roles.

## Data and persistence
- Database per service: Content Service owns the Postgres schema
- Deduplication: unique index on canonical URL or content hash
- Indexes: query fields (published_at, tags, source)
- Migrations: Flyway or Liquibase for schema versioning

## Configuration and discovery
- spring.application.name: content-service
- Config via Spring Cloud Config Server
- Register with Eureka and expose actuator health
- Gateway route example (explicit):
    - id: content-service; uri: lb://content-service; Path=/api/content/**; StripPrefix=1

## Security
- Frontend → Gateway → Content Service
- JWT validated at the Gateway
- Internal/admin endpoints additionally protected (roles/permissions)
- Service never exposes DB directly; DB credentials only in server-side config

## Scheduling and ingestion
- Use @Scheduled or a Kubernetes CronJob that calls the secured trigger endpoint
- Respect robots.txt and site terms
- Timeouts/retries/backoff; isolate scraper thread pools
- Rate limiting (service or gateway) to avoid abuse

## Observability
- Spring Boot Actuator (health, metrics)
- Logs for scrape runs (start/end, counts, failures)
- Optional distributed tracing

## Dependencies (consolidated)
- Spring Boot: Web (or WebFlux, pick one), Actuator
- Spring Data JPA + PostgreSQL Driver
- Jsoup (web scraping)
- Apache PDFBox (PDF); Apache Tika optional for content detection
- Spring AI (for calling LLMs), plus provider client (OpenAI/Anthropic/etc.)
- Spring Cloud: Config Client, Netflix Eureka Client, LoadBalancer
- Flyway or Liquibase (migrations)

Note: Spring AI is not for PDF parsing; it’s for LLM integration. Use PDFBox/Tika to extract text.

## Next steps
- Implement minimal read endpoints (list/get)
- Add unique URL hash + indexes + migrations
- Add scheduled ingestion with idempotency
- Wire API Gateway route for /api/content/**

