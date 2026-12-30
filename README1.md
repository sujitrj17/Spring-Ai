# Spring AI Hello World

Needs Java 21, Maven and Ollama.

    ollama pull llama3.2
    mvn spring-boot:run
    curl "http://localhost:8080/ai?message=What+is+Spring+AI"
    curl sample "http://localhost:8080/ai/prompt?string=can%20get%20latest%20updated%20for%20december%202026%20news%20from%20network"

   curl -i -N http://localhost:8080/ai/interview?topic=interface%20default%20method

http://localhost:8080/ai/movie?genre=romcom

curl "http://localhost:8080/chat?message=My+favourite+topic+is+HashMap"
curl "http://localhost:8080/chat?message=What+is+my+favourite+topic"
curl "http://localhost:8080/chat?message=What+is+my+favourite+topic&sessionId=other"

The second call should recall HashMap. The third uses a new session, so it shouldn't know.

Every call needs a session ID, which keeps different conversations apart. With this setup the history should be held in memory, so restarting the app clears it. spring

After this comes tool calling, where the model runs your Java methods, for example to save your weak topics.

http://localhost:8080/chat?message=tell%20me%20what%20do%20you%20know%20about%20me
http://localhost:8080/coach?message=jsave%20hashmap%20in%20saveWeakTopic%20tool

RAG:
http://localhost:8080/rag?question=What HTTP status code does PulsePay return if I exceed my rate limit, and what header comes with it?
http://localhost:8080/rag?question=
http://localhost:8080/rag?question=