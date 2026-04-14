package com.example.app.repository;

import com.example.app.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t JOIN FETCH t.customer JOIN FETCH t.product ORDER BY t.transactionDate DESC")
    List<Transaction> findAllWithDetails();
}