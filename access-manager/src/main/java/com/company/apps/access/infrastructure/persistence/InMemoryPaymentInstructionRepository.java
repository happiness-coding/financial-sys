package com.company.apps.access.infrastructure.persistence;

import com.company.apps.access.domain.model.CoreBankPaymentInstruction;
import com.company.apps.access.domain.repository.PaymentInstructionRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryPaymentInstructionRepository implements PaymentInstructionRepository {
    private final ConcurrentMap<String, CoreBankPaymentInstruction> store = new ConcurrentHashMap<>();

    @Override
    public Optional<CoreBankPaymentInstruction> findByWorkflowId(String workflowId) {
        return Optional.ofNullable(store.get(workflowId));
    }

    @Override
    public CoreBankPaymentInstruction save(CoreBankPaymentInstruction instruction) {
        store.put(instruction.workflowId(), instruction);
        return instruction;
    }
}
