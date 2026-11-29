package com.zodexele.sadaqah;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;


    @RestController
    @RequestMapping("/api/donations")
    public class DonationController {

        private DonationService donationService;

        @Autowired
        public void setDonationService(DonationService donationService) {
            this.donationService = donationService;
        }

        @PostMapping
        public ResponseEntity<?> createDonation(@RequestBody CreateDonationRequest req) {
            try {
                Donation created = donationService.initiateDonation(
                        req.projectId(),
                        req.donorName(),
                        req.donorEmail(),
                        req.donorPhone(),
                        req.amount(),
                        req.currency(),
                        req.paymentGateway(),
                        req.transactionId()
                );

                return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                        "id", created.getId(),
                        "referenceCode", created.getReferenceCode(),
                        "status", created.getStatus(),
                        "amount", created.getAmount(),
                        "currency", created.getCurrency()
                ));
            } catch (IllegalArgumentException | IllegalStateException ex) {
                return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
            }
        }

        @PostMapping("/webhook/complete")
        public ResponseEntity<?> completeDonation(@RequestBody WebhookRequest req) {
            try {
                Donation completed = donationService.markCompletedFromWebhook(req.transactionId());
                return ResponseEntity.ok(Map.of(
                        "referenceCode", completed.getReferenceCode(),
                        "transactionId", completed.getTransactionId(),
                        "status", completed.getStatus()
                ));
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
            }
        }

        public record CreateDonationRequest(
                Long projectId,
                String donorName,
                String donorEmail,
                String donorPhone,
                BigDecimal amount,
                String currency,
                String paymentGateway,
                String transactionId
        ) {}

        public record WebhookRequest(String transactionId) {}
    }

