# Spring AI Hello World

Needs Java 21, Maven and Ollama.

    ollama pull llama3.2
    mvn spring-boot:run
    curl "http://localhost:8080/ai?message=What+is+Spring+AI"
    curl sample "http://localhost:8080/ai/prompt?string=can%20get%20latest%20updated%20for%20december%202026%20news%20from%20network"

   curl -i -N http://localhost:8080/ai/interview?topic=interface%20default%20method

http://localhost:8080/ai/movie?genre=romcom
