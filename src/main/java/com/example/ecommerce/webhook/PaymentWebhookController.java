package com.example.ecommerce.webhook;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @PostMapping("/payment")
    public ResponseEntity<Void> handlePaymentWebhook(@RequestBody Map<String, Object> payload) {
        try {
            String event = (String) payload.get("event");
            if ("payment.captured".equals(event)) {
                Map<String, Object> payloadMap = (Map<String, Object>) payload.get("payload");
                Map<String, Object> paymentMap = (Map<String, Object>) payloadMap.get("payment");
                Map<String, Object> entityMap = (Map<String, Object>) paymentMap.get("entity");

                String razorpayOrderId = (String) entityMap.get("order_id");
                String status = (String) entityMap.get("status");

                Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                        .orElseThrow(() -> new RuntimeException("Payment not found for Razorpay Order ID: " + razorpayOrderId));

                payment.setStatus(status.toUpperCase());
                paymentRepository.save(payment);

                if ("captured".equals(status)) {
                    Order order = orderRepository.findById(payment.getOrderId())
                            .orElseThrow(() -> new RuntimeException("Order not found"));
                    order.setStatus("PAID");
                    orderRepository.save(order);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().build();
    }
}
