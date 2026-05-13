package com.company.apps.access.web.controller;

import com.company.apps.access.application.command.SubmitPaymentInstructionCommand;
import com.company.apps.access.application.handler.SubmitPaymentInstructionHandler;
import com.company.apps.access.application.query.PaymentInstructionAcceptedView;
import com.company.apps.access.domain.model.PaymentMessageType;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CoreBankPaymentInstructionControllerTest {

    @Test
    void submitsPaymentInstruction() throws Exception {
        SubmitPaymentInstructionHandler handler = mock(SubmitPaymentInstructionHandler.class);
        when(handler.handle(any())).thenReturn(new PaymentInstructionAcceptedView(
                "wf-001",
                "MSG-20260513-0001",
                "RECEIVED"
        ));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new CoreBankPaymentInstructionController(handler))
                .build();

        mockMvc.perform(post("/api/core-bank/payment-instructions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "coreBankId": "core-bank-a",
                                  "messageId": "MSG-20260513-0001",
                                  "messageType": "PACS_008",
                                  "rawMessage": "<FIToFICstmrCdtTrf/>"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.workflowId").value("wf-001"))
                .andExpect(jsonPath("$.messageId").value("MSG-20260513-0001"))
                .andExpect(jsonPath("$.status").value("RECEIVED"));

        ArgumentCaptor<SubmitPaymentInstructionCommand> command = ArgumentCaptor.forClass(SubmitPaymentInstructionCommand.class);
        verify(handler).handle(command.capture());
        assertThat(command.getValue().coreBankId()).isEqualTo("core-bank-a");
        assertThat(command.getValue().messageType()).isEqualTo(PaymentMessageType.PACS_008);
        assertThat(command.getValue().rawMessage()).contains("FIToFICstmrCdtTrf");
    }
}
