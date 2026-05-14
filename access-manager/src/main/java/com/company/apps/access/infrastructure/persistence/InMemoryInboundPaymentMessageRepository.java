package com.company.apps.access.infrastructure.persistence;

import com.company.apps.access.domain.model.CoreBankId;
import com.company.apps.access.domain.model.DuplicateInboundMessageException;
import com.company.apps.access.domain.model.InboundPaymentMessage;
import com.company.apps.access.domain.model.PaymentMessageId;
import com.company.apps.access.domain.repository.InboundPaymentMessageRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryInboundPaymentMessageRepository implements InboundPaymentMessageRepository {
    private final ConcurrentMap<String, InboundPaymentMessage> byWorkflowId = new ConcurrentHashMap<>();
    private final ConcurrentMap<MessageKey, String> workflowIdByMessageKey = new ConcurrentHashMap<>();

    @Override
    public Optional<InboundPaymentMessage> findByWorkflowId(String workflowId) {
        return Optional.ofNullable(byWorkflowId.get(workflowId));
    }

    @Override
    public Optional<InboundPaymentMessage> findByCoreBankIdAndMessageId(CoreBankId coreBankId, PaymentMessageId messageId) {
        String workflowId = workflowIdByMessageKey.get(new MessageKey(coreBankId.value(), messageId.value()));
        return workflowId == null ? Optional.empty() : findByWorkflowId(workflowId);
    }

    @Override
    public InboundPaymentMessage save(InboundPaymentMessage message) {
        MessageKey key = new MessageKey(message.coreBankId().value(), message.messageId().value());
        String existingWorkflowId = workflowIdByMessageKey.putIfAbsent(key, message.workflowId());
        if (existingWorkflowId != null && !existingWorkflowId.equals(message.workflowId())) {
            throw new DuplicateInboundMessageException(
                    "Inbound payment message already exists for coreBankId=%s messageId=%s"
                            .formatted(message.coreBankId().value(), message.messageId().value())
            );
        }

        byWorkflowId.put(message.workflowId(), message);
        return message;
    }

    private record MessageKey(String coreBankId, String messageId) {}
}
