package com.programacion.taller3;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Points.PointStruct;
import io.qdrant.client.grpc.Points.UpdateResult;
import static io.qdrant.client.PointIdFactory.id;
import static io.qdrant.client.ValueFactory.value;
import static io.qdrant.client.VectorsFactory.vectors;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class SpringAiRagMain {
    public static void main(String[] args) {
        SpringApplication.run(SpringAiRagMain.class, args);
    }

    @Bean
    public CommandLineRunner runner() {
        return args -> {
            System.out.println("Spring boot application started!");

            // Leer el PDF
            String pdfPath = "C:/Users/kevin/Downloads/Taller3_Trabajos/TallerEjercicios/07.spring-rag/src/main/java/com/programacion/taller3/RAG/2023-10-24-INSTRUCTIVO GENERAL DE TITULACIÓN DE GRADO-signed.pdf";
            List<Document> documents;
            try (InputStream pdfInputStream = new FileInputStream(pdfPath)) {
                Resource pdfResource = new InputStreamResource(pdfInputStream);
                PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource);
                documents = reader.get();
                System.out.println("=== PagePdfDocumentReader ===");
                System.out.println("Numero de documentos leidos: " + documents.size());
                System.out.println("Contenido del documento: ");
                System.out.println(documents.getFirst().getText());
            }

            // Leer con TikaDocumentReader (soporta PDF, Word, PPT, etc.)
            try (InputStream tikaInputStream = new FileInputStream(pdfPath)) {
                Resource tikaResource = new InputStreamResource(tikaInputStream);
                TikaDocumentReader tikaReader = new TikaDocumentReader(tikaResource);
                List<Document> tikaDocuments = tikaReader.get();
                System.out.println("=== TikaDocumentReader ===");
                System.out.println("Numero de documentos leidos: " + tikaDocuments.size());
                System.out.println("Contenido del documento: ");
                System.out.println(tikaDocuments.getFirst().getText());
            }

            // Dividir en chunks con TokenTextSplitter
            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .build();

            List<Document> customChunks = splitter.apply(documents);
            System.out.println("Numero de custom chunks: " + customChunks.size());
            var chunk0 = customChunks.get(0);
            System.out.println("Chunk 0 content: ");
            System.out.println(chunk0.getMetadata());
            System.out.println(chunk0.getText());

            // --embeddings + qdrant
            try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL);
                    QdrantClient client = new QdrantClient(
                            QdrantGrpcClient.newBuilder("localhost", 6334, false).build())) {
                embeddingModel.setModelResource("classpath:models/model.onnx");
                embeddingModel.setTokenizerResource("classpath:models/tokenizer.json");
                embeddingModel.afterPropertiesSet();

                var textos = customChunks.stream()
                        .map(Document::getText)
                        .toList();
                EmbeddingRequest request = new EmbeddingRequest(textos, null);
                EmbeddingResponse response = embeddingModel.call(request);

                System.out.println("Numero de bloques (chunks): " + customChunks.size());
                System.out.println("Numero de embeddings generados: " + response.getResults().size());
                System.out.println(
                        "Coinciden bloques y embeddings: " + (customChunks.size() == response.getResults().size()));

                List<PointStruct> points = new ArrayList<>();
                for (int i = 0; i < customChunks.size(); i++) {
                    var chunk = customChunks.get(i);
                    var emb = response.getResults().get(i);
                    points.add(PointStruct.newBuilder()
                            .setId(id(i + 1))
                            .setVectors(vectors(emb.getOutput()))
                            .putAllPayload(Map.of("content", value(chunk.getText())))
                            .build());
                }

                UpdateResult operationInfo = client
                        .upsertAsync("test-rag", points)
                        .get();
                System.out.println("Qdrant upsert: " + operationInfo);
            }
        };

    }
}
