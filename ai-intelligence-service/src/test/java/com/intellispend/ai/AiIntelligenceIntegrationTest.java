package com.intellispend.ai;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.ai.service.AutomationService;
import com.intellispend.common.event.BudgetThresholdEvent;
import com.intellispend.common.security.JwtTokenProvider;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AiIntelligenceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    @Autowired
    private AutomationService automationService;

    private String user1Token;
    private String user2Token;

    @BeforeEach
    void setUp() {
        user1Token = jwtTokenProvider.generateToken(501L, "alice@intellispend.ai", List.of("ROLE_USER"));
        user2Token = jwtTokenProvider.generateToken(502L, "bob@intellispend.ai", List.of("ROLE_USER"));
    }

    @Test
    void rejectsUnauthenticatedAccess() throws Exception {
        mockMvc.perform(get("/api/v1/ai/copilot/conversations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void copilotChatNlpExtractRagIsolationAndAutomations() throws Exception {
        // 1. Copilot affordability chat
        mockMvc.perform(post("/api/v1/ai/copilot/chat")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "question": "Can I afford to purchase a laptop worth ₹75,000 next month?",
                                  "financialContext": {
                                    "monthlyIncome": 85000,
                                    "monthlyExpenses": 35000,
                                    "liquidSavings": 110000,
                                    "upcomingCommitments": 10000,
                                    "topCategories": ["RENT", "FOOD"]
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").isNumber())
                .andExpect(jsonPath("$.answer").value(containsString("Affordability Assessment")));

        mockMvc.perform(get("/api/v1/ai/copilot/conversations")
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // 2. NLP text transaction extraction
        mockMvc.perform(post("/api/v1/ai/transactions/extract-text")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "text": "I spent 450 rupees on dinner yesterday using UPI" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(450))
                .andExpect(jsonPath("$.category").value("FOOD"))
                .andExpect(jsonPath("$.paymentMethod").value("UPI"));

        // 3. RAG upload by user1 & strict tenant isolation check for user2
        mockMvc.perform(post("/api/v1/documents")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Electricity Bills H2 2026",
                                  "documentType": "BILL",
                                  "content": "July electricity bill was 2150 INR. August electricity bill increased to 2840 INR due to AC usage."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.chunkCount").value(1));

        mockMvc.perform(post("/api/v1/documents/ask")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "question": "Compare my electricity bills" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sources.length()").value(1))
                .andExpect(jsonPath("$.answer").value(containsString("2840")));

        // User 2 MUST NOT see User 1's documents
        mockMvc.perform(post("/api/v1/documents/ask")
                        .header("Authorization", "Bearer " + user2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "question": "Compare my electricity bills" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.providerUsed").value("RAG_NO_MATCH"))
                .andExpect(jsonPath("$.sources.length()").value(0));

        // 4. Automation rule & event notification
        mockMvc.perform(post("/api/v1/automations")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Food 80% Alert",
                                  "ruleType": "BUDGET_THRESHOLD",
                                  "category": "FOOD",
                                  "thresholdValue": 80,
                                  "channel": "IN_APP"
                                }
                                """))
                .andExpect(status().isCreated());

        automationService.handleBudgetThresholdEvent(new BudgetThresholdEvent(
                1L, 501L, "FOOD", new BigDecimal("5000"), new BigDecimal("4250"), new BigDecimal("85"), Instant.now()));

        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventType").value("BUDGET_THRESHOLD"))
                .andExpect(jsonPath("$[0].read").value(false));

        // Mark notification read
        String notifs = mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + user1Token))
                .andReturn().getResponse().getContentAsString();
        long notifId = new com.fasterxml.jackson.databind.ObjectMapper().readTree(notifs).get(0).get("id").asLong();

        mockMvc.perform(patch("/api/v1/notifications/" + notifId + "/read")
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));
    }

    @Test
    void uploadsPdfToRagAndExtractsPdfTransactions() throws Exception {
        byte[] pdfBytes;
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.newLineAtOffset(40, 700);
                cs.showText("October Electricity Bill 3120 rupees paid via UPI");
                cs.endText();
            }
            doc.save(out);
            pdfBytes = out.toByteArray();
        }

        MockMultipartFile pdfFile = new MockMultipartFile(
                "file", "october-bill.pdf", MediaType.APPLICATION_PDF_VALUE, pdfBytes);

        mockMvc.perform(multipart("/api/v1/documents/pdf")
                        .file(pdfFile)
                        .param("title", "October Electricity Bill")
                        .param("documentType", "BILL")
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("October Electricity Bill"))
                .andExpect(jsonPath("$.chunkCount").value(1));

        mockMvc.perform(post("/api/v1/documents/ask")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "question": "What was my October electricity bill?" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value(containsString("3120")));

        mockMvc.perform(multipart("/api/v1/ai/transactions/extract-pdf")
                        .file(pdfFile)
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount").value(3120))
                .andExpect(jsonPath("$[0].category").value("UTILITIES"));
    }
}
