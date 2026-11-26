package com.programacion.taller3.embeddings;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.embedding.onnx.PoolingMode;
import dev.langchain4j.model.output.Response;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class EmbeddingsModelMain {

    public static Path resolverArchivoModelo(String nombreArchivo) {
        var candidatos = List.of(
                Paths.get("modelos", nombreArchivo),
                Paths.get("..", "modelos", nombreArchivo),
                Paths.get("TallerEjercicios", "modelos", nombreArchivo)
        );
        return candidatos.stream()
                .filter(Files::exists)
                .findFirst()
                .orElse(candidatos.getFirst())
                .toAbsolutePath()
                .normalize();
    }

    static void main() {
        var pathModel = resolverArchivoModelo("model.onnx");
        var pathTokenizer = resolverArchivoModelo("tokenizer.json");
        OnnxEmbeddingModel model = new OnnxEmbeddingModel(pathModel, pathTokenizer, PoolingMode.MEAN);
        var text = "Hola, como estas?";
        Response<Embedding> response = model.embed(text);
        Embedding embedding = response.content();
        System.out.println("Dimension del embedding: " + embedding.dimension());
        System.out.println("Embedding vector: " + embedding.vectorAsList());
    }
}
