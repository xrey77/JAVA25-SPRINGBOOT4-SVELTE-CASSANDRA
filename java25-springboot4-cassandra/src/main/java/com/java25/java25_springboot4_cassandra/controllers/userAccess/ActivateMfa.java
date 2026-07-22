package com.java25.java25_springboot4_cassandra.controllers.userAccess;

import java.util.Map;
import java.util.UUID;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.java25.java25_springboot4_cassandra.dto.MfaActivateDto;
import com.java25.java25_springboot4_cassandra.services.TwoFactorAuthService;
import com.java25.java25_springboot4_cassandra.services.UserService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ActivateMfa {

    private final UserService userService;
    private final TwoFactorAuthService twoFactorAuthService;
	private final JmsClientService jmsClientService;

    public ActivateMfa(
        TwoFactorAuthService twoFactorAuthService, 
        UserService userService,
        JmsClientService jmsClientService) {
        this.userService = userService;
        this.twoFactorAuthService = twoFactorAuthService;
		this.jmsClientService = jmsClientService;
    }

    @PatchMapping(path="/mfa/activate/{id}")
    public Mono<ResponseEntity<Map<String, String>>> mfaActivate(
            @RequestBody MfaActivateDto mfaDto, 
            @PathVariable UUID id) {
        
        return userService.getUserById(id)
                .<ResponseEntity<Map<String, String>>>flatMap(user -> {
                    if (mfaDto.isTwoFactorEnabled()) {
                        String secret = twoFactorAuthService.generateSecretKey();
                        String dataUri = twoFactorAuthService.getQRCodeUrl(secret, user.getEmail(), "NIKE INC.");
                        
                        return Mono.fromCallable(() -> generateQRBase64(dataUri))
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(base64String -> 
                                userService.enableMfa(id, secret, base64String)
                                    .then(Mono.fromRunnable(() -> 
                                        jmsClientService.sendMessage("mfa-activation-events", id + " mfa enabled")
                                    ))
                                    .thenReturn(ResponseEntity.ok(Map.of(
                                        "message", "Multi-Factor Authenticator QR Code generated successfully, please scan, QRCODE using your mobile phone Authenticator",
                                        "qrcodeurl", base64String
                                    )))
                        );

                    } else {
                        return userService.disableMfa(id)
                            .then(Mono.fromRunnable(() -> 
                                jmsClientService.sendMessage("mfa-activation-events", id + " mfa disabled")
                            ))
                            .thenReturn(ResponseEntity.ok(Map.of(
                                "message", "Multi-Factor Authenticator has been disabled."
                            )));
                    }
                })
    	        .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
    		            .body(Map.of("message", "User with ID " + id + " not found."))))
    		        .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
    		            .body(Map.of("message", "Internal error: " + e.getMessage()))));
    	
    }

    private String generateQRBase64(String otpAuthUri) throws Exception {
        if (otpAuthUri == null || otpAuthUri.isBlank()) {
            throw new IllegalArgumentException("URI cannot be empty");
        }
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(otpAuthUri, BarcodeFormat.QR_CODE, 200, 200);
        
        // MatrixToImageWriter and ImageIO are blocking/synchronous
        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(bufferedImage, "PNG", outputStream);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(outputStream.toByteArray());
        }        
    }           
}
