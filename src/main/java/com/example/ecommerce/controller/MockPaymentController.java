package com.example.ecommerce.controller;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/mock-payment")
public class MockPaymentController {

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> createPayment(@RequestBody PaymentRequest request) {
        String paymentId = "pay_mock_" + UUID.randomUUID().toString();
        
        // Simulate async webhook call
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(3000); // 3 seconds delay
                
                PaymentWebhookRequest webhookRequest = new PaymentWebhookRequest();
                webhookRequest.setPaymentId(paymentId);
                webhookRequest.setOrderId(request.getOrderId());
                webhookRequest.setStatus("SUCCESS");

                restTemplate.postForEntity("http://localhost:8080/api/webhooks/payment", webhookRequest, Void.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        return ResponseEntity.ok(Map.of(
            "paymentId", paymentId,
            "status", "PENDING"
        ));
    }
}
