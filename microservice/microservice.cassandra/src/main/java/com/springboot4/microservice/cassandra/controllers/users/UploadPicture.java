// controllers/UploadPicture.java
package com.springboot4.microservice.cassandra.controllers.users;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import com.springboot4.microservice.cassandra.dto.UploadResponseDto;
import com.springboot4.microservice.cassandra.entities.User; 
import com.springboot4.microservice.cassandra.services.FileStorageService;
import com.springboot4.microservice.cassandra.services.UserService;

@RestController
@RequestMapping("/api")
public class UploadPicture {

    private final UserService userService;    
    private final FileStorageService fileStorageService;
    
    public UploadPicture(FileStorageService fileStorageService, UserService userService) {
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    @PatchMapping(path = "/uploadpicture/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<UploadResponseDto> uploadProfilePicture(
            @RequestPart("userpic") Mono<FilePart> filePartMono,
            @PathVariable UUID id) {
    
        return filePartMono
                .flatMap(filePart -> userService.uploadAndLinkProfilePicture(id, filePart, fileStorageService));
    }    
}
