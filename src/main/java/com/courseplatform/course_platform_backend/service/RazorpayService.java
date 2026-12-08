package com.courseplatform.course_platform_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;

@Service
public class RazorpayService {

    private static final String BASE_URL = "https://api.razorpay.com/v1";

    private final String keyId;
    private final String keySecret;
    private final RestClient restClient;

    public RazorpayService(
            @Value("${razorpay.key-id}") String keyId,
            @Value("${razorpay.key-secret}") String keySecret) {
        this.keyId = keyId;
        this.keySecret = keySecret;
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeaders(headers ->
                        headers.setBasicAuth(keyId, keySecret))
                .build();
    }

    public String getKeyId() {
        return keyId;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> createOrder(
            long amountInPaise, String receipt) {

        Map<String, Object> request = Map.of(
                "amount", amountInPaise,
                "currency", "INR",
                "receipt", receipt
        );

        Map<String, Object> response = restClient.post()
                .uri("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("id") == null) {
            throw new IllegalStateException(
                    "Razorpay did not return an order ID");
        }

        return response;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> fetchPayment(String paymentId) {
        Map<String, Object> response = restClient.get()
                .uri("/payments/{id}", paymentId)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException(
                    "Unable to retrieve payment from Razorpay");
        }

        return response;
    }

    public boolean verifySignature(
            String orderId, String paymentId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;

            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    keySecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");
            mac.init(secretKey);

            byte[] expected = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8));
            byte[] supplied = hexToBytes(signature);

            return MessageDigest.isEqual(expected, supplied);
        } catch (Exception exception) {
            return false;
        }
    }

    private byte[] hexToBytes(String hex) {
        if (hex == null || hex.length() != 64) {
            return new byte[0];
        }

        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            int high = Character.digit(hex.charAt(i), 16);
            int low = Character.digit(hex.charAt(i + 1), 16);

            if (high < 0 || low < 0) {
                return new byte[0];
            }

            bytes[i / 2] = (byte) ((high << 4) + low);
        }
        return bytes;
    }
}