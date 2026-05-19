package com.example.bookmanage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bookmanage.common.Result;
import com.example.bookmanage.dto.BookSearchDTO;
import com.example.bookmanage.entity.Book;
import com.example.bookmanage.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping("/search")
    public Result<Page<Book>> searchBooks(BookSearchDTO searchDTO) {
        return Result.success(bookService.searchBooks(searchDTO));
    }

    @GetMapping("/{id}")
    public Result<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getById(id);
        if (book == null || book.getDeleted() == 1) {
            return Result.error(404, "图书不存在");
        }
        return Result.success(book);
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        return Result.success(bookService.getAllCategories());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Result<Book> addBook(@RequestBody Book book) {
        return Result.success(bookService.addBook(book));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public Result<Book> updateBook(@RequestBody Book book) {
        return Result.success(bookService.updateBook(book));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Result<Page<Book>> getAllBooks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        BookSearchDTO searchDTO = new BookSearchDTO();
        searchDTO.setPageNum(pageNum);
        searchDTO.setPageSize(pageSize);
        return Result.success(bookService.searchBooks(searchDTO));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Long id) {
        bookService.offShelf(id);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/on-shelf")
    public Result<Void> onShelf(@PathVariable Long id) {
        bookService.onShelf(id);
        return Result.success();
    }
}
