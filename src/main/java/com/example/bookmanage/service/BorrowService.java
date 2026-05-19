package com.example.bookmanage.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.bookmanage.entity.BorrowRecord;
import com.example.bookmanage.mapper.BorrowRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BorrowService extends ServiceImpl<BorrowRecordMapper, BorrowRecord> {

    @Autowired
    private BookService bookService;

    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord borrowBook(Long userId, Long bookId) {
        List<BorrowRecord> existing = list(new QueryWrapper<BorrowRecord>()
                .eq("user_id", userId)
                .eq("book_id", bookId)
                .eq("status", 0));
        if (!existing.isEmpty()) {
            throw new RuntimeException("您已借阅过此书，尚未归还");
        }

        bookService.decreaseAvailableStock(bookId);

        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowTime(LocalDateTime.now());
        record.setDueTime(LocalDateTime.now().plusDays(30));
        record.setStatus(0);
        save(record);

        return record;
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord returnBook(Long recordId) {
        BorrowRecord record = getById(recordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new RuntimeException("该借阅记录已归还");
        }

        bookService.increaseAvailableStock(record.getBookId());

        record.setReturnTime(LocalDateTime.now());
        record.setStatus(1);
        updateById(record);

        return record;
    }

    public Page<BorrowRecord> getUserBorrowRecords(Long userId, Integer pageNum, Integer pageSize) {
        Page<BorrowRecord> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectBorrowRecordsWithDetail(page, userId, null);
    }

    public Page<BorrowRecord> getAllBorrowRecords(Integer status, Integer pageNum, Integer pageSize) {
        Page<BorrowRecord> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectBorrowRecordsWithDetail(page, null, status);
    }

    public List<BorrowRecord> getOverdueRecords() {
        return baseMapper.selectOverdueRecords(LocalDateTime.now());
    }

    public Map<String, Object> getBorrowStatistics() {
        Map<String, Object> stats = new HashMap<>();

        long totalBorrowed = count();
        long totalReturned = count(new QueryWrapper<BorrowRecord>().eq("status", 1));
        long totalBorrowing = count(new QueryWrapper<BorrowRecord>().eq("status", 0));

        List<BorrowRecord> overdueRecords = getOverdueRecords();
        long overdueCount = overdueRecords.size();

        stats.put("totalBorrowed", totalBorrowed);
        stats.put("totalReturned", totalReturned);
        stats.put("totalBorrowing", totalBorrowing);
        stats.put("overdueCount", overdueCount);

        Map<Long, Long> userBorrowCount = list().stream()
                .collect(Collectors.groupingBy(BorrowRecord::getUserId, Collectors.counting()));
        stats.put("topBorrowers", userBorrowCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList()));

        Map<Long, Long> bookBorrowCount = list().stream()
                .collect(Collectors.groupingBy(BorrowRecord::getBookId, Collectors.counting()));
        stats.put("topBooks", bookBorrowCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList()));

        return stats;
    }

    public boolean renewBook(Long recordId) {
        BorrowRecord record = getById(recordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new RuntimeException("该借阅记录已归还，无法续借");
        }

        LocalDateTime now = LocalDateTime.now();
        if (record.getDueTime().isBefore(now)) {
            throw new RuntimeException("该书已逾期，请先归还后再借阅");
        }

        record.setDueTime(record.getDueTime().plusDays(30));
        return updateById(record);
    }

    public long getActiveBorrowCountByUser(Long userId) {
        return count(new QueryWrapper<BorrowRecord>().eq("user_id", userId).eq("status", 0));
    }
}
