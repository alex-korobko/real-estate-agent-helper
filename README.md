# Real Estate Agent Helper

A Spring Boot application using Spring AI and Ollama (local LLM) to assist real estate agents with tasks such as answering buyer questions, generating property descriptions, and more.

## Features

- Integration with Ollama (local LLM)
- REST API for real estate agent queries

## Running Ollama

Install [Ollama](https://ollama.com/), then start the service:

```bash
ollama serve
ollama pull qwen2.5-coder
ollama run qwen2.5-coder
```
or just 
```bash
ollama run qwen2.5-coder
```


## Running the Application

1. Build the project:

    ```
    ./gradlew build
    ```

2. Run the application:

    ```
    ./gradlew bootRun
    ```

3. Test the API:

    ```
    curl 'http://localhost:8080/api/agent/ask?prompt=Suggest+an+engaging+description+for+a+4-bedroom+house+with+a+pool'
    ```

## Configuration

Adjust `src/main/resources/application.yml` for custom Ollama models or endpoint.

