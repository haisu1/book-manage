package com.example.bookmanage.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.bookmanage.dto.BookSearchDTO;
import com.example.bookmanage.entity.Book;
import com.example.bookmanage.mapper.BookMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService extends ServiceImpl<BookMapper, Book> {

    public Page<Book> searchBooks(BookSearchDTO searchDTO) {
        Page<Book> page = new Page<>(searchDTO.getPageNum(), searchDTO.getPageSize());
        return baseMapper.searchBooks(page, searchDTO.getKeyword(), searchDTO.getCategory(),
                searchDTO.getAuthor(), searchDTO.getPublisher());
    }

    public Book addBook(Book book) {
        book.setCreateTime(LocalDateTime.now());
        book.setUpdateTime(LocalDateTime.now());
        book.setAvailableStock(book.getStock());
        book.setDeleted(0);
        save(book);
        return book;
    }

    public Book updateBook(Book book) {
        Book existBook = getById(book.getId());
        if (existBook == null) {
            throw new RuntimeException("图书不存在");
        }
        if (book.getStock() != null && existBook.getStock() != null) {
            int stockDiff = book.getStock() - existBook.getStock();
            if (book.getAvailableStock() == null) {
                book.setAvailableStock(existBook.getAvailableStock() + stockDiff);
            }
        }
        book.setUpdateTime(LocalDateTime.now());
        updateById(book);
        return getById(book.getId());
    }

    public boolean deleteBook(Long id) {
        Book book = getById(id);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        return removeById(id);
    }

    public List<String> getAllCategories() {
        List<Book> books = list(new QueryWrapper<Book>().eq("deleted", 0).select("DISTINCT category"));
        return books.stream()
                .map(Book::getCategory)
                .filter(category -> category != null && !category.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public boolean decreaseAvailableStock(Long bookId) {
        Book book = getById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (book.getAvailableStock() <= 0) {
            throw new RuntimeException("图书库存不足");
        }
        book.setAvailableStock(book.getAvailableStock() - 1);
        book.setUpdateTime(LocalDateTime.now());
        return updateById(book);
    }

    public boolean increaseAvailableStock(Long bookId) {
        Book book = getById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (book.getAvailableStock() >= book.getStock()) {
            throw new RuntimeException("图书库存已达上限");
        }
        book.setAvailableStock(book.getAvailableStock() + 1);
        book.setUpdateTime(LocalDateTime.now());
        return updateById(book);
    }

    public boolean offShelf(Long bookId) {
        Book book = getById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        book.setStatus(0);
        book.setUpdateTime(LocalDateTime.now());
        return updateById(book);
    }

    public boolean onShelf(Long bookId) {
        Book book = getById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        book.setStatus(1);
        book.setUpdateTime(LocalDateTime.now());
        return updateById(book);
    }
}
