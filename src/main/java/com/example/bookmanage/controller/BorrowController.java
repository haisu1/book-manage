package com.example.bookmanage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bookmanage.common.Result;
import com.example.bookmanage.entity.BorrowRecord;
import com.example.bookmanage.entity.User;
import com.example.bookmanage.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/borrows")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @PostMapping("/{bookId}")
    public Result<BorrowRecord> borrowBook(@PathVariable Long bookId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        return Result.success(borrowService.borrowBook(user.getId(), bookId));
    }

    @PutMapping("/return/{recordId}")
    public Result<BorrowRecord> returnBook(@PathVariable Long recordId) {
        return Result.success(borrowService.returnBook(recordId));
    }

    @PutMapping("/renew/{recordId}")
    public Result<Void> renewBook(@PathVariable Long recordId) {
        borrowService.renewBook(recordId);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<Page<BorrowRecord>> getMyBorrowRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        return Result.success(borrowService.getUserBorrowRecords(user.getId(), pageNum, pageSize));
    }

    @GetMapping
    public Result<Page<BorrowRecord>> getAllBorrowRecords(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(borrowService.getAllBorrowRecords(status, pageNum, pageSize));
    }

    @GetMapping("/overdue")
    public Result<List<BorrowRecord>> getOverdueRecords() {
        return Result.success(borrowService.getOverdueRecords());
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getBorrowStatistics() {
        return Result.success(borrowService.getBorrowStatistics());
    }

    @GetMapping("/user/{userId}")
    public Result<Page<BorrowRecord>> getUserBorrowRecords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(borrowService.getUserBorrowRecords(userId, pageNum, pageSize));
    }
}
