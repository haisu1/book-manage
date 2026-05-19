package com.example.bookmanage.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.bookmanage.entity.BorrowRecord;
import com.example.bookmanage.mapper.BorrowRecordMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {

    @Mock
    private BorrowRecordMapper borrowRecordMapper;

    @Mock
    private BookService bookService;

    @InjectMocks
    private BorrowService borrowService;

    private BorrowRecord testRecord;

    @BeforeEach
    void setUp() {
        testRecord = new BorrowRecord();
        testRecord.setId(1L);
        testRecord.setUserId(1L);
        testRecord.setBookId(1L);
        testRecord.setBorrowTime(LocalDateTime.now());
        testRecord.setDueTime(LocalDateTime.now().plusDays(30));
        testRecord.setStatus(0);
    }

    @Test
    void borrowBook_NoExistingBorrow_Success() {
        when(borrowRecordMapper.selectList(any(QueryWrapper.class))).thenReturn(Collections.emptyList());
        when(bookService.decreaseAvailableStock(1L)).thenReturn(true);
        when(borrowRecordMapper.insert(any(BorrowRecord.class))).thenReturn(1);

        BorrowRecord result = borrowService.borrowBook(1L, 1L);

        assertNotNull(result);
        assertEquals(0, result.getStatus());
        assertNotNull(result.getBorrowTime());
        assertNotNull(result.getDueTime());
        verify(bookService).decreaseAvailableStock(1L);
        verify(borrowRecordMapper).insert(any(BorrowRecord.class));
    }

    @Test
    void borrowBook_ExistingBorrow_ThrowsException() {
        when(borrowRecordMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(testRecord));

        assertThrows(RuntimeException.class, () -> {
            borrowService.borrowBook(1L, 1L);
        });
        verify(bookService, never()).decreaseAvailableStock(anyLong());
    }

    @Test
    void returnBook_NotReturned_Success() {
        when(borrowRecordMapper.selectById(1L)).thenReturn(testRecord);
        when(bookService.increaseAvailableStock(1L)).thenReturn(true);
        when(borrowRecordMapper.updateById(any(BorrowRecord.class))).thenReturn(1);

        BorrowRecord result = borrowService.returnBook(1L);

        assertNotNull(result);
        assertEquals(1, result.getStatus());
        assertNotNull(result.getReturnTime());
        verify(bookService).increaseAvailableStock(1L);
    }

    @Test
    void returnBook_AlreadyReturned_ThrowsException() {
        testRecord.setStatus(1);
        when(borrowRecordMapper.selectById(1L)).thenReturn(testRecord);

        assertThrows(RuntimeException.class, () -> {
            borrowService.returnBook(1L);
        });
    }

    @Test
    void returnBook_RecordNotFound_ThrowsException() {
        when(borrowRecordMapper.selectById(999L)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            borrowService.returnBook(999L);
        });
    }

    @Test
    void renewBook_NotOverdue_Success() {
        LocalDateTime originalDueTime = testRecord.getDueTime();
        when(borrowRecordMapper.selectById(1L)).thenReturn(testRecord);
        when(borrowRecordMapper.updateById(any(BorrowRecord.class))).thenReturn(1);

        boolean result = borrowService.renewBook(1L);

        assertTrue(result);
        assertTrue(testRecord.getDueTime().isAfter(originalDueTime));
    }

    @Test
    void renewBook_Overdue_ThrowsException() {
        testRecord.setDueTime(LocalDateTime.now().minusDays(1));
        when(borrowRecordMapper.selectById(1L)).thenReturn(testRecord);

        assertThrows(RuntimeException.class, () -> {
            borrowService.renewBook(1L);
        });
    }

    @Test
    void getBorrowStatistics_ReturnsStats() {
        when(borrowRecordMapper.selectCount(any(QueryWrapper.class))).thenReturn(100L, 80L, 20L);
        when(borrowRecordMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(testRecord));
        when(borrowRecordMapper.selectOverdueRecords(any())).thenReturn(Collections.emptyList());

        Map<String, Object> stats = borrowService.getBorrowStatistics();

        assertNotNull(stats);
        assertTrue(stats.containsKey("totalBorrowed"));
        assertTrue(stats.containsKey("totalReturned"));
        assertTrue(stats.containsKey("totalBorrowing"));
        assertTrue(stats.containsKey("overdueCount"));
        assertTrue(stats.containsKey("topBorrowers"));
        assertTrue(stats.containsKey("topBooks"));
    }
}
