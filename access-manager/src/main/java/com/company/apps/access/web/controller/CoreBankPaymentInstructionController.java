package com.company.apps.access.web.controller;

import com.company.apps.access.application.command.SubmitPaymentInstructionCommand;
import com.company.apps.access.application.handler.SubmitPaymentInstructionHandler;
import com.company.apps.access.application.query.PaymentInstructionAcceptedView;
import com.company.apps.access.domain.model.PaymentMessageType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/core-bank/payment-instructions")
public class CoreBankPaymentInstructionController {
    private final SubmitPaymentInstructionHandler handler;

    public CoreBankPaymentInstructionController(SubmitPaymentInstructionHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    public ResponseEntity<PaymentInstructionAcceptedView> submit(@Valid @RequestBody SubmitPaymentInstructionRequest request) {
        PaymentInstructionAcceptedView response = handler.handle(new SubmitPaymentInstructionCommand(
                request.coreBankId(),
                request.messageId(),
                request.messageType(),
                request.rawMessage()
        ));
        return ResponseEntity.accepted().body(response);
    }

    public record SubmitPaymentInstructionRequest(
            @NotBlank String coreBankId,
            @NotBlank String messageId,
            @NotNull PaymentMessageType messageType,
            @NotBlank String rawMessage
    ) {}
}
