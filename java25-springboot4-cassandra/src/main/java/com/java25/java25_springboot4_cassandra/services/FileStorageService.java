package com.java25.java25_springboot4_cassandra.services;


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
        int lastDotIndex = fileName.lastIndexOf('.');
        String extension = (lastDotIndex > 0) ? fileName.substring(lastDotIndex + 1) : "";
        
        String newFilename = "00%s.%s".formatted(id, extension);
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
