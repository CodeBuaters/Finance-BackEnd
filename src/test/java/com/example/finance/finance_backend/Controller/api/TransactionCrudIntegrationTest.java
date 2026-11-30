package com.example.finance.finance_backend.Controller.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.example.finance.finance_backend.Model.Transaction;
import com.example.finance.finance_backend.Model.TransactionType;
import com.example.finance.finance_backend.Model.User;
import com.example.finance.finance_backend.Repository.TransactionRepository;
import com.example.finance.finance_backend.Repository.UserRepository;
import com.example.finance.finance_backend.Service.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TransactionCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void createsTransactionForLoggedInUser() throws Exception {
        User alice = createUser("alice");

        mockMvc.perform(post("/api/transactions").header("Authorization", bearerToken(alice))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"amount": 49.99, "transactionDate": "2026-11-01", "merchant": "Coffee Shop",
                         "description": "Morning coffee", "transactionType": "EXPENSE"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.amount").value(49.99))
                .andExpect(jsonPath("$.merchant").value("Coffee Shop"))
                .andExpect(jsonPath("$.transactionDate").value("2026-11-01"));

        Transaction saved = transactionRepository.findByUserId(alice.getId()).iterator().next();
        assertEquals(alice.getId(), saved.getUser().getId());
    }

    @Test
    void rejectsInvalidTransaction() throws Exception {
        User alice = createUser("alice");

        mockMvc.perform(post("/api/transactions").header("Authorization", bearerToken(alice))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"merchant\": \"\", \"transactionType\": \"EXPENSE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatesOwnTransaction() throws Exception {
        User alice = createUser("alice");
        Transaction transaction = createExpense(alice);

        mockMvc.perform(put("/api/transactions/" + transaction.getId()).header("Authorization", bearerToken(alice))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"amount": 75.00, "transactionDate": "2026-11-15", "merchant": "Supermarket",
                         "description": "Weekly groceries", "transactionType": "EXPENSE"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(75.0))
                .andExpect(jsonPath("$.merchant").value("Supermarket"))
                .andExpect(jsonPath("$.transactionDate").value("2026-11-15"));
    }

    @Test
    void cannotUpdateOrDeleteAnotherUsersTransaction() throws Exception {
        User alice = createUser("alice");
        User eve = createUser("eve");
        Transaction transaction = createExpense(alice);

        mockMvc.perform(put("/api/transactions/" + transaction.getId()).header("Authorization", bearerToken(eve))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\": 1, \"merchant\": \"Hacked\", \"transactionType\": \"INCOME\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/transactions/" + transaction.getId()).header("Authorization", bearerToken(eve)))
                .andExpect(status().isNotFound());

        Transaction unchanged = transactionRepository.findById(transaction.getId()).orElseThrow();
        assertEquals("Shop", unchanged.getMerchant());
    }

    @Test
    void deletesOwnTransaction() throws Exception {
        User alice = createUser("alice");
        Transaction transaction = createExpense(alice);

        mockMvc.perform(delete("/api/transactions/" + transaction.getId()).header("Authorization", bearerToken(alice)))
                .andExpect(status().isNoContent());

        assertTrue(transactionRepository.findById(transaction.getId()).isEmpty());
    }

    private User createUser(String username) {
        return userRepository.save(new User(username, username, "Test", username + "@example.com", "hash"));
    }

    private Transaction createExpense(User user) {
        Transaction transaction = new Transaction();
        transaction.setAmount(new BigDecimal("10.00"));
        transaction.setTransactionDate(LocalDate.now());
        transaction.setMerchant("Shop");
        transaction.setTransactionType(TransactionType.EXPENSE);
        transaction.setUser(user);
        return transactionRepository.saveAndFlush(transaction);
    }

    private String bearerToken(User user) {
        return "Bearer " + jwtService.getAccessToken(user.getEmail()).getAccessToken();
    }
}
