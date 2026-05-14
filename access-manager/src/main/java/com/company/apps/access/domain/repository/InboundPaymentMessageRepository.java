package com.company.apps.access.domain.repository;

import com.company.apps.access.domain.model.CoreBankId;
import com.company.apps.access.domain.model.InboundPaymentMessage;
import com.company.apps.access.domain.model.PaymentMessageId;

import java.util.Optional;

public interface InboundPaymentMessageRepository {
    Optional<InboundPaymentMessage> findByWorkflowId(String workflowId);

    Optional<InboundPaymentMessage> findByCoreBankIdAndMessageId(CoreBankId coreBankId, PaymentMessageId messageId);

    InboundPaymentMessage save(InboundPaymentMessage message);
}
