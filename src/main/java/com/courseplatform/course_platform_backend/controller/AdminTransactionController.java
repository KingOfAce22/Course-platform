
package com.courseplatform.course_platform_backend.controller;

import com.courseplatform.course_platform_backend.dto.TransactionResponse;
import com.courseplatform.course_platform_backend.service.TransactionService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/transactions")
public class AdminTransactionController {

    private final TransactionService transactionService;

    public AdminTransactionController(
            TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionResponse> getAllTransactions() {
        return transactionService.getAllTransactions();
    }
}
