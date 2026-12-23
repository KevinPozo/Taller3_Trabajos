package com.programacion.taller3.test;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Points;
import io.qdrant.client.grpc.Points.QueryPoints;
import io.qdrant.client.grpc.Points.ScoredPoint;
import static io.qdrant.client.QueryFactory.nearest;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.transformers.TransformersEmbeddingModel;

import java.util.List;

public class VectorStoreSearchMain {

    static float[] embeded(String text) throws Exception {
        try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL)) {
            embeddingModel.setModelResource("classpath:models/model.onnx");
            embeddingModel.setTokenizerResource("classpath:models/tokenizer.json");
            embeddingModel.afterPropertiesSet();

            EmbeddingRequest request = new EmbeddingRequest(List.of(text), null);
            EmbeddingResponse response = embeddingModel.call(request);
            return response.getResults().getFirst().getOutput();
        }
    }

    public static void main(String[] args) throws Exception {
        String textToSearch = "modalidades de titulación";
        float[] queryVector = embeded(textToSearch);

        try (QdrantClient client = new QdrantClient(
                QdrantGrpcClient.newBuilder("localhost", 6334, false).build())) {

            List<ScoredPoint> searchResult = client.queryAsync(
                    QueryPoints.newBuilder()
                            .setCollectionName("test-rag")
                            .setLimit(3)
                            .setQuery(nearest(queryVector))
                            .setWithPayload(
                                    Points.WithPayloadSelector.newBuilder()
                                            .setEnable(true)
                                            .build())
                            .build())
                    .get();

            for (ScoredPoint point : searchResult) {
                var metadata = point.getPayloadMap();
                System.out.println("Score: " + point.getScore());
                System.out.println("Contenido: " + point.getPayloadMap().get("content").getStringValue());
                System.out.println("Payload Map: " + metadata.get("text"));
                System.out.println("--------------------------------------------------");
            }
        }
    }
}
