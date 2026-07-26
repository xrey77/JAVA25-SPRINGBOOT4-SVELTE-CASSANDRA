// services/UserSerice.java
package com.springboot4.microservice.cassandra.services;

import com.springboot4.microservice.cassandra.dto.ChangePasswordResponse;
import com.springboot4.microservice.cassandra.dto.MfaResponseDto;
import com.springboot4.microservice.cassandra.dto.ProfileDto;
import com.springboot4.microservice.cassandra.dto.UploadResponseDto;
import com.springboot4.microservice.cassandra.dto.UserResponseDto;
import com.springboot4.microservice.cassandra.dto.UserlistDto;
import com.springboot4.microservice.cassandra.entities.User;
import com.springboot4.microservice.cassandra.exceptions.UserNotFoundException;
import com.springboot4.microservice.cassandra.repositories.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.util.Base64;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.util.UUID;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final JmsClientService jmsClientService;
    private final TwoFactorAuthService twoFactorAuthService;


    // Constructor injection (no need for explicit @Autowired on single constructors)
    public UserService(
            TwoFactorAuthService twoFactorAuthService,
            UserRepository userRepository,
            ModelMapper modelMapper,
            PasswordEncoder passwordEncoder,
            JmsClientService jmsClientService) {
        this.twoFactorAuthService = twoFactorAuthService;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
        this.jmsClientService = jmsClientService;
    }

    public Flux<UserlistDto> getUsers() {
        return userRepository.findAll()
                .flatMap(user -> 
                    Mono.fromRunnable(() -> jmsClientService.sendMessage("get-users-events", user.getUsername() + " retrieved users."))
                        .subscribeOn(Schedulers.boundedElastic())
                        .onErrorResume(e -> {
                            return Mono.empty();
                        })
                        .thenReturn(user)
                )
                .map(user -> modelMapper.map(user, UserlistDto.class));
    }

    public Mono<UserResponseDto> getUserById(UUID id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException(id)))
                .doOnNext(user -> publishJmsEvent("getuserid-events", user.getUsername() + " retrieved userid."))
                .map(user -> UserResponseDto.fromEntity(user, "User details successfully retrieved."));
    }

    public Mono<UserResponseDto> updateUserProfile(UUID id, ProfileDto profileDto) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException(id)))
                .flatMap(user -> {
                    user.setFirstname(profileDto.getFirstname());
                    user.setLastname(profileDto.getLastname());
                    user.setMobile(profileDto.getMobile());
                    return userRepository.save(user);
                })
                .doOnNext(user -> publishJmsEvent("profile-events", user.getUsername() + " updated profile."))
                .map(updated -> UserResponseDto.fromEntity(updated, "Profile updated successfully"));
    }

    public Mono<ChangePasswordResponse> updatePassword(UUID id,  String newPassword) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException(id)))
                .flatMap(user -> {
                    user.setPassword(passwordEncoder.encode(newPassword));
                    return userRepository.save(user);
                })
                .doOnNext(user -> publishJmsEvent("changepassword-events", user.getUsername() + " updated password."))
                .map(updated -> ChangePasswordResponse.fromEntity("You have changed your password successfully"));
    }


    public Mono<UploadResponseDto> uploadAndLinkProfilePicture(UUID userId, FilePart filePart, FileStorageService fileStorageService) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException(userId)))
                .flatMap(user -> 
                    fileStorageService.storeFile(filePart, userId.toString(), user.getUserpic())
                            .flatMap(newFileName -> {
                                user.setUserpic(newFileName);
                                return userRepository.save(user);
                            })
                )
                .doOnNext(updatedUser -> publishJmsEvent("changeprofilepic-events", updatedUser.getUsername() + " updated profilepic."))
                .map(updated -> UploadResponseDto.fromEntity(updated, "You have changed your profile picture successfully"));
    }    

    public Mono<MfaResponseDto> enableMfa(UUID id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException(id)))
                .flatMap(user -> {
                    String secret = twoFactorAuthService.generateSecretKey();
                    String dataUri = twoFactorAuthService.getQRCodeUrl(secret, user.getEmail(), "NIKE INC.");
    
                    // Offload CPU-intensive QR generation to boundedElastic thread pool
                    return generateQRBase64Async(dataUri)
                            .flatMap(qrCodeBase64 -> {
                                user.setSecret(secret);
                                user.setQrcodeurl(qrCodeBase64);
    
                                return userRepository.save(user)
                                        .map(savedUser -> new MfaTuple(savedUser, qrCodeBase64));
                            });
                })
                .doOnNext(tuple -> publishJmsEvent("enable-mfa-events", tuple.user().getUsername() + " mfa enabled."))
                .map(tuple -> MfaResponseDto.fromEntity(tuple.user(), "Multi-Facto Authenticator has been enabled."));
    }
    
    private Mono<String> generateQRBase64Async(String otpAuthUri) {
        return Mono.fromCallable(() -> generateQRBase64(otpAuthUri))
                .subscribeOn(Schedulers.boundedElastic()); // Ensures IO threads aren't blocked
    }
    
    private String generateQRBase64(String otpAuthUri) {
        if (otpAuthUri == null || otpAuthUri.isBlank()) {
            throw new IllegalArgumentException("URI cannot be empty");
        }
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(otpAuthUri, BarcodeFormat.QR_CODE, 200, 200);
    
            // Using pure Java PNG encoder to prevent AWT libawt.dylib issues:
            byte[] pngBytes = matrixToPngByteArray(bitMatrix);
                        return "data:image/png;base64," + Base64.getEncoder().encodeToString(pngBytes);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to generate QR code", e);
                    }
                }
                                        
                private byte[] matrixToPngByteArray(BitMatrix matrix) throws Exception {
                    int width = matrix.getWidth();
                    int height = matrix.getHeight();
                    
                    // PNG format requires 1 byte per pixel for indexed color or 1 bit depth.
                    // For a clean portable implementation without AWT, write a standard PNG file structure:
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    DataOutputStream dos = new DataOutputStream(baos);
                    
                    // PNG Header
                    dos.write(new byte[]{(byte) 137, 80, 78, 71, 13, 10, 26, 10});
                    
                    // IHDR Chunk
                    ByteArrayOutputStream ihdr = new ByteArrayOutputStream();
                    DataOutputStream ihdrDos = new DataOutputStream(ihdr);
                    ihdrDos.writeInt(width);
                    ihdrDos.writeInt(height);
                    ihdrDos.writeByte(1); // 1 bit per pixel (Black/White)
                    ihdrDos.writeByte(3); // Indexed color
                    ihdrDos.writeByte(0); // Compression method
                    ihdrDos.writeByte(0); // Filter method
                    ihdrDos.writeByte(0); // Interlace method
                    writeChunk(dos, "IHDR", ihdr.toByteArray());
                    
                    // PLTE Chunk (Palette: 0 = Black, 1 = White)
                    byte[] palette = new byte[]{
                        0, 0, 0,        // 0 -> Black foreground
                        (byte)255, (byte)255, (byte)255 // 1 -> White background
                    };
                    writeChunk(dos, "PLTE", palette);
                    
                    // IDAT Chunk (ImageData)
                    ByteArrayOutputStream rawData = new ByteArrayOutputStream();
                    int rowBytes = (width + 7) / 8;
                    for (int y = 0; y < height; y++) {
                        rawData.write(0); // Filter type 0 (None)
                        byte[] row = new byte[rowBytes];
                        for (int x = 0; x < width; x++) {
                            if (!matrix.get(x, y)) { // False = white background (index 1)
                                row[x / 8] |= (1 << (7 - (x % 8)));
                            }
                        }
                        rawData.write(row);
                    }
                    
                    ByteArrayOutputStream compressed = new ByteArrayOutputStream();
                    DeflaterOutputStream deflater = new DeflaterOutputStream(compressed, new Deflater(Deflater.BEST_COMPRESSION));
                    deflater.write(rawData.toByteArray());
                    deflater.finish();
                    
                    writeChunk(dos, "IDAT", compressed.toByteArray());
                    
                    // IEND Chunk
                    writeChunk(dos, "IEND", new byte[0]);
                    
                    dos.flush();
                    return baos.toByteArray();
                }
                
                private void writeChunk(DataOutputStream dos, String type, byte[] data) throws Exception {
                    dos.writeInt(data.length);
                    byte[] typeBytes = type.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
                    dos.write(typeBytes);
                    dos.write(data);
                    
                    CRC32 crc = new CRC32();
                    crc.update(typeBytes);
                    crc.update(data);
                    dos.writeInt((int) crc.getValue());
                }            
            
            
            
                private record MfaTuple(User user, String qrCodeBase64) {}    

    public Mono<MfaResponseDto> disableMfa(UUID id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException(id)))
                .flatMap(user -> {
                    user.setSecret(null);
                    user.setQrcodeurl(null);
                    return userRepository.save(user)
                    .map(savedUser -> new MfaTuple(savedUser, ""));
                })
                .doOnNext(user -> publishJmsEvent("disable-mfa-events", " mfa disabled."))
                .map(tuple -> MfaResponseDto.fromEntity(tuple.user(), tuple.qrCodeBase64()));
    }

    /**
    //      * Used in authenticate(): Returns the User entity matching the username.
    //      * Returns Mono.empty() if no user is found (which switchIfEmpty handles).
    //      *
    */
    public Mono<User> getUserinfo(String username) {
        if (username == null || username.isBlank()) {
            return Mono.empty();
        }
        return userRepository.findByUsername(username);
    }


    public Mono<Boolean> existsByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Mono.just(false);
        }
        return userRepository.existsByEmail(email);
    }


    public Mono<Boolean> existsByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Mono.just(false);
        }
        return userRepository.existsByUsername(username);
    }    

    /**
     * Helper method to dispatch blocking JMS tasks to a bounded elastic scheduler 
     * so it won't stall the WebFlux event loop threads.
     */
    private void publishJmsEvent(String destination, String message) {
        Mono.fromRunnable(() -> jmsClientService.sendMessage(destination, message))
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe();
    }
}