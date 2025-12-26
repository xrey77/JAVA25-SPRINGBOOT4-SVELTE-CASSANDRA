package com.java25.java25_springboot4_cassandra.controllers.users;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import com.java25.java25_springboot4_cassandra.entities.User; 
import com.java25.java25_springboot4_cassandra.services.FileStorageService;
import com.java25.java25_springboot4_cassandra.services.UserService;

@RestController
@RequestMapping("/api")
public class UploadPicture {

	private final UserService userService;	
    private final FileStorageService fileStorageService;
	
	public UploadPicture(
			FileStorageService fileStorageService,
			UserService userService) {
		this.userService = userService;
		this.fileStorageService = fileStorageService;
	}
		
	@PatchMapping(path="/uploadpicture/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Mono<ResponseEntity<Map<String, String>>> uploadProfilePicture(
	        @RequestPart("userpic") Mono<FilePart> filePartMono,
	        @PathVariable UUID id) {

	    // 1. Zip ensures both the user and file are present before proceeding
	    return Mono.zip(userService.getUserById(id), filePartMono)
	            .flatMap(tuple -> {
	                User user = tuple.getT1();
	                FilePart filePart = tuple.getT2();
	                String oldPic = user.getUserpic();

	                // 2. Store file and then update DB
	                return fileStorageService.storeFile(filePart, id.toString(), oldPic)
	                        .flatMap(fileName -> userService.updateProfilepic(id, fileName)
	                                .thenReturn(ResponseEntity.ok(Map.of(
	                                        "message", "Profile picture updated successfully.",
	                                        "userpic", fileName
	                                ))));
	            })
	            .onErrorResume(e -> {
	                var status = (e instanceof ResponseStatusException rse) 
	                             ? rse.getStatusCode() 
	                             : HttpStatus.INTERNAL_SERVER_ERROR;
	                
	                return Mono.just(ResponseEntity.status(status)
	                        .body(Map.of("message", "Error: " + e.getLocalizedMessage())));
	            });
	}

	
}