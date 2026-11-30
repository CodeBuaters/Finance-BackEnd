package com.example.finance.finance_backend.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.finance.finance_backend.Model.Category;
import com.example.finance.finance_backend.Model.Transaction;
import com.example.finance.finance_backend.Model.TransactionType;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Query("SELECT t FROM Transaction t WHERE t.category = :category")
    Iterable<Transaction> findByCategory(@Param("category") Category category);

    Iterable<Transaction> findByUserId(Long userId);

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    Iterable<Transaction> findByUserIdIn(List<Long> userIds);

    Iterable<Transaction> findByTransactionType(TransactionType transactionType);

    Iterable<Transaction> findByUserIdAndTransactionDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate);

    // Same as above for several users, e.g. all members of a family
    Iterable<Transaction> findByUserIdInAndTransactionDateBetween(
            List<Long> userIds,
            LocalDate startDate,
            LocalDate endDate);
}
