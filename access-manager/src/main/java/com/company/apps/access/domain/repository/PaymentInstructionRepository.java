package com.company.apps.access.domain.repository;

import com.company.apps.access.domain.model.CoreBankPaymentInstruction;

import java.util.Optional;

public interface PaymentInstructionRepository {
    Optional<CoreBankPaymentInstruction> findByWorkflowId(String workflowId);
    CoreBankPaymentInstruction save(CoreBankPaymentInstruction instruction);
}
