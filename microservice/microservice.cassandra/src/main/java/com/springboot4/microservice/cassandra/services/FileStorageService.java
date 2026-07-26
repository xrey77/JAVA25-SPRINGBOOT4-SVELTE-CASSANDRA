package com.springboot4.microservice.cassandra.services;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final Path rootLocation = Path.of("src/main/resources/static/users");

    public Mono<String> storeFile(FilePart filePart, String id, String oldpic) {
        // NORMALIZE FILE NAME
        String fileName = filePart.filename();

        String extension = "";
        if (fileName != null && !fileName.isBlank()) {
            int lastDotIndex = fileName.lastIndexOf('.');
            // Ensure the dot exists and is NOT the very last character (e.g. "file.")
            if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
                extension = fileName.substring(lastDotIndex); // keeps the "."
            }
        }
        

        String newFilename = id + extension;
        Path uploadPath = Path.of(uploadDir, "users").toAbsolutePath().normalize();

        return Mono.fromCallable(() -> {
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // DELETE OLD PICTURE (if not the default)
            if (!"pix.png".equals(oldpic)) {
                Path fileToDelete = rootLocation.resolve(oldpic);
                Files.deleteIfExists(fileToDelete);
            }
            return uploadPath.resolve(newFilename);
        })
        .subscribeOn(Schedulers.boundedElastic()) // Offload blocking IO
        .flatMap(filePath -> filePart.transferTo(filePath) // Reactive file write
            .then(Mono.just(newFilename)))
        .onErrorMap(ex -> new IOException("Could not store file " + newFilename, ex));
    }
}
