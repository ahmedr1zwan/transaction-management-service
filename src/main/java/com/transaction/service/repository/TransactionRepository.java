package com.transaction.service.repository;

import com.transaction.service.model.Account;
import com.transaction.service.model.Transaction;
import com.transaction.service.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    List<Transaction> findByAccountOrderByTimestampDesc(Account account);
    
    Page<Transaction> findByAccountOrderByTimestampDesc(Account account, Pageable pageable);
    
    List<Transaction> findByAccountAndTypeOrderByTimestampDesc(Account account, TransactionType type);
    
    @Query("SELECT t FROM Transaction t WHERE t.account = :account " +
           "AND t.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY t.timestamp DESC")
    List<Transaction> findByAccountAndDateRange(
        @Param("account") Account account,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}

