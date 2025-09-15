# Config-Server and Config-Repo vs Local-Config

## Config-Server & Config-Repo:
1. Centralized configuration for all microservices
2. Environment-specific settings (dev/prod)
3. Shared configuration across services

## Local Config Directory:
1. Spring-specific configuration for THIS service only
2. Bean definitions and component setup
3. Local customizations that don't belong in central config

## Might Need WebClientConfig Still 
1. **AI API Calls**: Your AiSummarizationService needs to call external AI APIs (OpenAI, Anthropic, etc.)
2. **PDF Downloads**: When scraping finds PDF links, you need to download them before processing
3. **Configuration**: Set timeouts, memory limits, headers for HTTP requests

### Do Not Need
1. Complex routing configurations
2. Authentication for serving clients
3. Response formatting
