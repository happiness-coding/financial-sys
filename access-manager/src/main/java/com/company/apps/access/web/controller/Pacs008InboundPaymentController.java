package com.company.apps.access.web.controller;

import com.company.apps.access.application.dto.ReceivePacs008PaymentRequest;
import com.company.apps.access.application.dto.ReceivePaymentMessageResponse;
import com.company.apps.access.application.service.Pacs008InboundPaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/core-bank/payment-messages/pacs008")
public class Pacs008InboundPaymentController {
    private final Pacs008InboundPaymentService service;

    public Pacs008InboundPaymentController(Pacs008InboundPaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ReceivePaymentMessageResponse> receive(@Valid @RequestBody Pacs008InboundPaymentRequest request) {
        ReceivePaymentMessageResponse response = service.receive(new ReceivePacs008PaymentRequest(
                request.coreBankId(),
                request.messageId(),
                request.rawMessage()
        ));
        return ResponseEntity.accepted().body(response);
    }

    public record Pacs008InboundPaymentRequest(
            @NotBlank String coreBankId,
            @NotBlank String messageId,
            @NotBlank String rawMessage
    ) {}
}
