package com.intellispend.finance;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellispend.common.security.JwtTokenProvider;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FinanceCoreIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String user1Token;
    private String user2Token;

    @BeforeEach
    void setUp() {
        user1Token = jwtTokenProvider.generateToken(101L, "user1@intellispend.ai", List.of("ROLE_USER"));
        user2Token = jwtTokenProvider.generateToken(202L, "user2@intellispend.ai", List.of("ROLE_USER"));
    }

    @Test
    void rejectsUnauthenticatedRequests() throws Exception {
        mockMvc.perform(get("/api/v1/accounts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void accountsTransferTransactionsBudgetsGoalsSubscriptionsAnalyticsAndSimulator() throws Exception {
        // 1. Create Savings & Wallet accounts
        long savingsId = createAccount(user1Token, "HDFC Savings", "SAVINGS", 50000);
        long walletId = createAccount(user1Token, "Cash Wallet", "CASH", 2000);

        // 2. Ownership check: user2 cannot read user1's account
        mockMvc.perform(get("/api/v1/accounts/" + savingsId)
                        .header("Authorization", "Bearer " + user2Token))
                .andExpect(status().isNotFound());

        // 3. Atomic transfer
        mockMvc.perform(post("/api/v1/accounts/transfer")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fromAccountId": %d,
                                  "toAccountId": %d,
                                  "amount": 3000.00,
                                  "description": "Cash withdrawal"
                                }
                                """.formatted(savingsId, walletId)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/accounts/net-worth")
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.netWorth").value(52000.0));

        // 4. Create Budget for current month
        LocalDate thisMonth = LocalDate.now().withDayOfMonth(1);
        mockMvc.perform(post("/api/v1/budgets")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "FOOD",
                                  "limitAmount": 5000.00,
                                  "budgetMonth": "%s",
                                  "alertThresholdPercent": 80,
                                  "description": "Food budget"
                                }
                                """.formatted(thisMonth)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("FOOD"));

        // 5. Validation check: negative expense rejected
        mockMvc.perform(post("/api/v1/transactions")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId": %d,
                                  "type": "EXPENSE",
                                  "amount": -100,
                                  "category": "FOOD",
                                  "description": "Invalid"
                                }
                                """.formatted(savingsId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        // 6. Record Income + Expenses + Recurring Subscription transactions
        LocalDateTime now = LocalDateTime.now();
        createTx(user1Token, savingsId, "INCOME", 60000, "SALARY", "Acme Corp", "Salary", now.minusDays(1), false);
        long foodTxId = createTx(user1Token, walletId, "EXPENSE", 4500, "FOOD", "Swiggy", "Dinner party", now, false);

        // Two recurring Netflix charges showing price increase
        createTx(user1Token, savingsId, "EXPENSE", 499, "ENTERTAINMENT", "Netflix", "Netflix May", now.minusDays(30), true);
        createTx(user1Token, savingsId, "EXPENSE", 649, "ENTERTAINMENT", "Netflix", "Netflix June", now, true);

        // 7. Budget utilization now 90% (>= 80% threshold)
        mockMvc.perform(get("/api/v1/budgets")
                        .param("month", thisMonth.toString())
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].spentAmount").value(4500.0))
                .andExpect(jsonPath("$[0].thresholdReached").value(true));

        // 8. Update & Delete transaction
        mockMvc.perform(put("/api/v1/transactions/" + foodTxId)
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId": %d,
                                  "type": "EXPENSE",
                                  "amount": 4200.00,
                                  "category": "FOOD",
                                  "merchant": "Swiggy",
                                  "description": "Updated dinner",
                                  "paymentMethod": "UPI",
                                  "recurring": false
                                }
                                """.formatted(walletId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(4200.0));

        // 9. Detect Subscriptions & price hike
        mockMvc.perform(post("/api/v1/subscriptions/detect")
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].merchant").value("Netflix"))
                .andExpect(jsonPath("$[0].priceIncreaseDetected").value(true));

        // 10. Savings Goal create & contribute
        MvcResult goalRes = mockMvc.perform(post("/api/v1/goals")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "MacBook Pro",
                                  "targetAmount": 150000.00,
                                  "currentAmount": 30000.00,
                                  "targetDate": "%s",
                                  "monthlyContribution": 10000.00
                                }
                                """.formatted(LocalDate.now().plusMonths(12))))
                .andExpect(status().isCreated())
                .andReturn();
        long goalId = objectMapper.readTree(goalRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/goals/" + goalId + "/contribute")
                        .param("amount", "15000")
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentAmount").value(45000.0))
                .andExpect(jsonPath("$.progressPercent").value(30.0));

        // 11. Analytics overview
        mockMvc.perform(get("/api/v1/analytics/overview")
                        .param("year", String.valueOf(now.getYear()))
                        .param("month", String.valueOf(now.getMonthValue()))
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(60000.0))
                .andExpect(jsonPath("$.categoryBreakdown").isArray());

        // 12. What-If Simulator
        mockMvc.perform(post("/api/v1/simulator/what-if")
                        .header("Authorization", "Bearer " + user1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "extraMonthlySavings": 5000,
                                  "incomeChangePercent": 10,
                                  "categoryReductionPercents": { "FOOD": 20 },
                                  "oneTimePurchaseAmount": 75000,
                                  "horizonMonths": 6
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.affordable").value(true))
                .andExpect(jsonPath("$.trajectory.length()").value(6));

        // 13. Delete transaction
        mockMvc.perform(delete("/api/v1/transactions/" + foodTxId)
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isNoContent());
    }

    private long createAccount(String token, String name, String type, double balance) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "accountType": "%s",
                                  "initialBalance": %.2f,
                                  "currency": "INR",
                                  "institution": "Demo Bank"
                                }
                                """.formatted(name, type, balance)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private long createTx(
            String token, long accountId, String type, double amount, String category,
            String merchant, String desc, LocalDateTime occurredAt, boolean recurring) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId": %d,
                                  "type": "%s",
                                  "amount": %.2f,
                                  "category": "%s",
                                  "merchant": "%s",
                                  "description": "%s",
                                  "paymentMethod": "UPI",
                                  "occurredAt": "%s",
                                  "recurring": %s
                                }
                                """.formatted(accountId, type, amount, category, merchant, desc, occurredAt.withNano(0), recurring)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
