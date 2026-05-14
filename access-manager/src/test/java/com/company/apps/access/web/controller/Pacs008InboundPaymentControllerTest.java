package com.company.apps.access.web.controller;

import com.company.apps.access.application.dto.ReceivePacs008PaymentRequest;
import com.company.apps.access.application.dto.ReceivePaymentMessageResponse;
import com.company.apps.access.application.service.Pacs008InboundPaymentService;
import com.company.apps.access.domain.model.DuplicateInboundMessageException;
import com.company.apps.access.domain.model.InvalidInboundPaymentMessageException;
import com.company.apps.access.web.error.AccessManagerExceptionHandler;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class Pacs008InboundPaymentControllerTest {

    @Test
    void receivesPacs008PaymentMessage() throws Exception {
        Pacs008InboundPaymentService service = mock(Pacs008InboundPaymentService.class);
        when(service.receive(any())).thenReturn(new ReceivePaymentMessageResponse(
                "wf-001",
                "MSG-20260515-0001",
                "pacs.008",
                "ACCEPTED_FOR_PROCESSING",
                Instant.parse("2026-05-15T01:02:03Z")
        ));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new Pacs008InboundPaymentController(service))
                .setControllerAdvice(new AccessManagerExceptionHandler())
                .build();

        mockMvc.perform(post("/api/core-bank/payment-messages/pacs008")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "coreBankId": "core-bank-a",
                                  "messageId": "MSG-20260515-0001",
                                  "rawMessage": "<Document><FIToFICstmrCdtTrf/></Document>"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.workflowId").value("wf-001"))
                .andExpect(jsonPath("$.messageId").value("MSG-20260515-0001"))
                .andExpect(jsonPath("$.messageType").value("pacs.008"))
                .andExpect(jsonPath("$.status").value("ACCEPTED_FOR_PROCESSING"));

        ArgumentCaptor<ReceivePacs008PaymentRequest> request = ArgumentCaptor.forClass(ReceivePacs008PaymentRequest.class);
        verify(service).receive(request.capture());
        assertThat(request.getValue().coreBankId()).isEqualTo("core-bank-a");
        assertThat(request.getValue().messageId()).isEqualTo("MSG-20260515-0001");
        assertThat(request.getValue().rawMessage()).contains("FIToFICstmrCdtTrf");
    }

    @Test
    void mapsInvalidPacs008PayloadToUnprocessableEntity() throws Exception {
        Pacs008InboundPaymentService service = mock(Pacs008InboundPaymentService.class);
        when(service.receive(any())).thenThrow(new InvalidInboundPaymentMessageException("rawMessage does not look like pacs.008"));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new Pacs008InboundPaymentController(service))
                .setControllerAdvice(new AccessManagerExceptionHandler())
                .build();

        mockMvc.perform(post("/api/core-bank/payment-messages/pacs008")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "coreBankId": "core-bank-a",
                                  "messageId": "MSG-20260515-0001",
                                  "rawMessage": "<Document><FICdtTrf/></Document>"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("AWM-ACCESS-INBOUND-422"));
    }

    @Test
    void mapsDuplicatePacs008PayloadToConflict() throws Exception {
        Pacs008InboundPaymentService service = mock(Pacs008InboundPaymentService.class);
        when(service.receive(any())).thenThrow(new DuplicateInboundMessageException("Inbound pacs.008 message already exists"));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new Pacs008InboundPaymentController(service))
                .setControllerAdvice(new AccessManagerExceptionHandler())
                .build();

        mockMvc.perform(post("/api/core-bank/payment-messages/pacs008")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "coreBankId": "core-bank-a",
                                  "messageId": "MSG-20260515-0001",
                                  "rawMessage": "<Document><FIToFICstmrCdtTrf/></Document>"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("AWM-ACCESS-INBOUND-409"));
    }

    @Test
    void rejectsBlankRequiredFieldsBeforeCallingService() throws Exception {
        Pacs008InboundPaymentService service = mock(Pacs008InboundPaymentService.class);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new Pacs008InboundPaymentController(service))
                .setControllerAdvice(new AccessManagerExceptionHandler())
                .build();

        mockMvc.perform(post("/api/core-bank/payment-messages/pacs008")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "coreBankId": "",
                                  "messageId": "MSG-20260515-0001",
                                  "rawMessage": "<Document><FIToFICstmrCdtTrf/></Document>"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("AWM-ACCESS-REQUEST-001"));
    }
}
