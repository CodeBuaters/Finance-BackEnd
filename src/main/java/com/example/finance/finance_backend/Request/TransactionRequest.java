package com.example.finance.finance_backend.Request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.finance.finance_backend.Model.TransactionType;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Transaction to create, or the new values of an existing one")
public class TransactionRequest {

    @NotNull(message = "Amount is required")
    @Digits(integer = 10, fraction = 2, message = "Amount can have at most 10 digits and 2 decimals")
    @Schema(description = "Amount in euros", example = "49.99")
    private BigDecimal amount;

    @Schema(description = "Date of the transaction (YYYY-MM-DD). Defaults to today", example = "2026-11-30")
    private LocalDate transactionDate;

    @NotBlank(message = "Merchant is required")
    @Size(max = 150, message = "Merchant can be at most 150 characters")
    @Schema(description = "Merchant name", example = "Coffee Shop")
    private String merchant;

    @Size(max = 500, message = "Description can be at most 500 characters")
    @Schema(description = "Optional description", example = "Morning coffee")
    private String description;

    @NotNull(message = "Transaction type is required")
    @Schema(description = "INCOME, EXPENSE or TRANSFER", example = "EXPENSE")
    private TransactionType transactionType;

    @Schema(description = "ID of a default category or one of the user's own. If left out, the category is picked automatically from the merchant", example = "3")
    private Long categoryId;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getMerchant() {
        return merchant;
    }

    public void setMerchant(String merchant) {
        this.merchant = merchant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
