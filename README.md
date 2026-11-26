# Taller 3 - Ejercicios de IA en Java

Repositorio liviano de ejercicios con **JTokkit**, **ONNX Embeddings**, **LangChain4j** y **Spring AI**. Los modelos pesados y artefactos descargables están excluidos de Git para que cada máquina pruebe con sus propios modelos locales o APIs compatibles con OpenAI.

## Estructura de módulos (`TallerEjercicios/`)

1. **`01.tokenizer`**: Tokenización de texto con JTokkit.
2. **`02.embeddings`**: Generación de embeddings, similitud coseno y búsqueda semántica en memoria usando ONNX.
3. **`03.lang4chainj`**: Cliente de chat, streaming, `AiServices`, salidas estructuradas, memoria de conversación y *function calling*.
4. **`4.spring-ai`**: API REST básica con Spring AI.
5. **`05.spring-prompt`**: Uso de plantillas de prompts (`system-prompt.st`, `user-prompt.st`) con Spring AI.

## Requisitos para probar en otra máquina

- **Java 25+** (se utiliza `static void main()` compacto y toolchain 25; Gradle Wrapper incluido en `TallerEjercicios/`).
- **Para `02.embeddings` (Modelos ONNX)**:
  Descarga tu `model.onnx` y `tokenizer.json` (por ejemplo de [intfloat/multilingual-e5-small](https://huggingface.co/intfloat/multilingual-e5-small/tree/main)) y colócalos en `TallerEjercicios/modelos/`. Las rutas se resuelven automáticamente de forma relativa.
- **Para `03.lang4chainj`, `4.spring-ai` y `05.spring-prompt` (LLM)**:
  Por defecto apuntan a un servidor local compatible con OpenAI (como `llama-server` de `llama.cpp` u Ollama). Puedes personalizarlos con variables de entorno sin tocar el código:
  - `OPENAI_BASE_URL` (por defecto `http://localhost:8080/v1` en LangChain4j / `http://localhost:8080` en Spring AI; para Groq usa `https://api.groq.com/openai/v1` o `https://api.groq.com/openai` en Spring AI)
  - `OPENAI_API_KEY` (por defecto `no-key`)
  - `OPENAI_MODEL` (por defecto `gemma`)
