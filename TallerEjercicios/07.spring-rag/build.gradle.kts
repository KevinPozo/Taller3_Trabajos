plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

extra["springAiVersion"] = "2.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.ai:spring-ai-starter-model-openai")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    //CopilotKit AG-UI
    implementation("com.ag-ui.community:ag-ui-spring-ai-webmvc-boot-starter:2.0.0")

    // Document Readers (RAG)
    implementation("org.springframework.ai:spring-ai-pdf-document-reader")
    implementation("org.springframework.ai:spring-ai-tika-document-reader")

    // Embeddings locales (ONNX Transformers)
    implementation("org.springframework.ai:spring-ai-starter-model-transformers")

    // Vector Store (Qdrant)
    implementation("org.springframework.ai:spring-ai-starter-vector-store-qdrant")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
    }
}

tasks.register<JavaExec>("runSearch") {
    group = "application"
    mainClass.set("com.programacion.taller3.test.VectorStoreSearchMain")
    classpath = sourceSets["main"].runtimeClasspath
}
