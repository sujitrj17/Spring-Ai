# Spring AI Hello: Java Interview Coach

A learning project that uses Spring Boot and Spring AI with a local Ollama model. No API key is needed. The goal is to learn AI features, so model accuracy is not a priority.

## Capabilities

| Capability | What it does | Endpoint |
|---|---|---|
| System prompt and templates | Sets the model's role and fills in variables | `/interview` |
| Structured output | Returns JSON mapped to a Java `record` | `/interview` |
| Response metadata | Prints token usage in the console | `/interview` |
| Chat memory | Remembers a conversation per session ID | `/chat` |
| Tool calling | The model runs Java methods to save and list study topics | `/coach` |
| RAG | Answers using `notes.txt` | `/rag` |

## Tech stack

- Java 21, Maven
- Spring Boot 4.2.1, Spring AI 2.1.1
- Ollama at `http://localhost:11434`
- Chat model: `llama3.2:1b` (use `llama3.2` if tool calling or RAG is unreliable)
- Embedding model: `nomic-embed-text`

## Setup and run

```bash
ollama pull llama3.2:1b
ollama pull nomic-embed-text
mvn clean spring-boot:run
```

The app runs at `http://localhost:8080`.

## Dependencies (`pom.xml`)

The `spring-ai-bom` manages the Spring AI versions.

| Artifact | Purpose |
|---|---|
| `spring-boot-starter-webmvc` | REST endpoints |
| `spring-ai-starter-model-ollama` | Chat and embedding models |
| `spring-ai-session-advisor` | Chat memory advisor |
| `spring-ai-autoconfigure-model-session` | Session auto-configuration |
| `spring-ai-vector-store-advisor` | RAG advisor and `SimpleVectorStore` |

## Configuration (`application.properties`)

```properties
spring.application.name=spring-ai-hello
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3.2:1b
spring.ai.ollama.chat.num-predict=300
spring.ai.ollama.chat.num-ctx=2048
spring.ai.ollama.chat.keep-alive=5m
spring.ai.ollama.embedding.model=nomic-embed-text
```

| Setting | Meaning |
|---|---|
| `num-predict` | Maximum tokens in a reply |
| `num-ctx` | Context window size |
| `keep-alive` | How long the model stays loaded |

## Project files

Java files are in `src/main/java/com/example/aihello/`.

| File | Role |
|---|---|
| `AiHelloApplication.java` | Starts the app |
| `ChatController.java` | `/interview` |
| `InterviewQuestion.java` | Record: `question`, `answer`, `followUps` |
| `ChatMemoryController.java` | `/chat` |
| `SessionConfig.java` | In-memory `SessionService` bean |
| `ToolController.java` | `/coach` |
| `WeakTopicTools.java` | `saveWeakTopic`, `listWeakTopics` |
| `RagController.java` | `/rag` |

Notes file: `src/main/resources/notes.txt`

## URLs to test

Keep URLs in quotes, because `zsh` treats `?` as a wildcard.

### Interview question (JSON)

```bash
curl "http://localhost:8080/interview?topic=HashMap"
```

### Chat with memory

`sessionId` is optional and defaults to `demo`.

```bash
curl "http://localhost:8080/chat?message=My+favourite+topic+is+HashMap"
curl "http://localhost:8080/chat?message=What+is+my+favourite+topic"
curl "http://localhost:8080/chat?message=What+is+my+favourite+topic&sessionId=other"
```

### Tool calling

```bash
curl "http://localhost:8080/coach?message=Add+HashMap+to+my+study+list"
curl "http://localhost:8080/coach?message=List+my+weak+topics"
```

Check the console for `TOOL ...` lines to confirm the method ran.

### RAG

```bash
curl "http://localhost:8080/rag?question=What+is+the+retry+limit+in+Project+Falcon"
```

Expected answer: 7.

The first `/ai` hello world endpoint was replaced when `ChatController` became the interview coach.

## Privacy

Prompts to a local model are processed on your machine. To disable Ollama's cloud features, set `OLLAMA_NO_CLOUD=1` and restart Ollama.

## Useful Ollama commands

```bash
ollama list                 # downloaded models
ollama ps                   # loaded models, CPU or GPU
ollama stop llama3.2:1b     # unload a model
ollama rm <name>            # delete a model
ollama run llama3.2:1b --verbose "Explain HashMap"   # timings
```

## Troubleshooting

| Problem | Fix |
|---|---|
| `zsh: no matches found` | Put the URL in quotes |
| HTTP 404 | Check the mapping path and restart |
| Empty or cut-off reply | Raise `num-predict` |
| No `SessionService` bean | Check `SessionConfig.java` |
| Tool argument is `null` | Validate it in the method, or use `llama3.2` |
| RAG refuses to answer | Use a custom `PromptTemplate`, or `llama3.2` |

## Current limits

- Chat history, study topics and vectors are lost on restart.
- Study topics are shared by all users.
- `notes.txt` is loaded as a single document.
- There is no authentication, so keep the app local.

## Roadmap

1. RAG improvements: PDF loading, chunking, saved vectors, source display
2. MCP: expose the study-topic tools as a server and connect a client
3. Later: streaming and multi-step agent flows

## Advanced rag


| # | Test Focus | Question to Send to `/rag` | Expected Ground Truth Answer |
| :--- | :--- | :--- | :--- |
| 1 | Direct Lookup | What HTTP status code does PulsePay return if I exceed my rate limit, and what header comes with it? | HTTP `429 Too Many Requests` with a `Retry-After` header (in seconds). |
| 2 | Rule Extraction | I was sick for 3 days in a row. Do I need to submit a doctor's note? | Yes, sick leave exceeding 2 consecutive working days requires a medical certificate. |
| 3 | Numeric Reasoning | If I have 11 unused annual leave days at the end of December at NovaTech, how many days will I lose? | 3 days (up to 8 days carry forward; the excess expires on December 31). |
| 4 | Multi-Condition | Can I claim laundry expenses for a 3-night client trip in Pune, and what is my nightly hotel limit? | No (laundry requires a trip of at least 4 nights), and the Tier-2 hotel cap for Pune is ₹4,200 per night. |
| 5 | Schedule & SLA | How fast must an engineer respond to a Severity-1 outage on CloudVault, and how long are backups kept? | Initial response within 15 minutes; backups are retained for 30 days. |
| 6 | Cross-Chunk (`topK >= 2`) | What are the core remote working hours at NovaTech, and what portal do I use to submit travel expenses? | 10:30 AM to 4:30 PM IST, submitted via the FinTrack portal. |
| 7 | Hallucination Check | What is the maximum hotel reimbursement limit for international travel to London? | Should state that the provided documents do not mention international travel or London limits. |
