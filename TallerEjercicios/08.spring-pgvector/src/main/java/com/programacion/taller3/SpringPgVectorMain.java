package com.programacion.taller3;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

@SpringBootApplication
public class SpringPgVectorMain {
    public static void main(String[] args) {
        SpringApplication.run(SpringPgVectorMain.class, args);
    }

    @Bean
    public CommandLineRunner runner(VectorStore vectorStore) {
        return args -> {
            String pdfPath = "C:/Users/kevin/Downloads/Taller3_Trabajos/TallerEjercicios/07.spring-rag/src/main/java/com/programacion/taller3/RAG/2023-10-24-INSTRUCTIVO GENERAL DE TITULACIÓN DE GRADO-signed.pdf";
            List<Document> documents;
            try (InputStream pdfInputStream = new FileInputStream(pdfPath)) {
                Resource pdfResource = new InputStreamResource(pdfInputStream);
                PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource);
                documents = reader.get();
            }

            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .build();
            List<Document> customChunks = splitter.apply(documents);
            System.out.println("Chunks a guardar en PGvector: " + customChunks.size());

            vectorStore.add(customChunks);
            System.out.println("Chunks guardados en PGvector.");

            List<Document> results = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query("modalidades de titulación")
                            .topK(3)
                            .build()
            );

            for (Document doc : results) {
                System.out.println("Score: " + doc.getScore());
                System.out.println("Contenido: " + doc.getText());
                System.out.println("--------------------------------------------------");
            }
        };
    }
}
