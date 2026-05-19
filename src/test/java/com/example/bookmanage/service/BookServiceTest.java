package com.example.bookmanage.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bookmanage.dto.BookSearchDTO;
import com.example.bookmanage.entity.Book;
import com.example.bookmanage.mapper.BookMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookService bookService;

    private Book testBook;

    @BeforeEach
    void setUp() {
        testBook = new Book();
        testBook.setId(1L);
        testBook.setIsbn("978-7-01-001234-5");
        testBook.setTitle("Java编程思想");
        testBook.setAuthor("Bruce Eckel");
        testBook.setPublisher("机械工业出版社");
        testBook.setCategory("计算机");
        testBook.setPrice(new BigDecimal("109.00"));
        testBook.setStock(10);
        testBook.setAvailableStock(10);
        testBook.setCreateTime(LocalDateTime.now());
        testBook.setUpdateTime(LocalDateTime.now());
        testBook.setDeleted(0);
    }

    @Test
    void searchBooks_WithKeyword_ReturnsPage() {
        BookSearchDTO searchDTO = new BookSearchDTO();
        searchDTO.setKeyword("Java");
        searchDTO.setPageNum(1);
        searchDTO.setPageSize(10);

        Page<Book> expectedPage = new Page<>(1, 10);
        expectedPage.setRecords(Arrays.asList(testBook));
        expectedPage.setTotal(1);

        when(bookMapper.searchBooks(any(Page.class), eq("Java"), eq(null), eq(null), eq(null)))
                .thenReturn(expectedPage);

        Page<Book> result = bookService.searchBooks(searchDTO);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("Java编程思想", result.getRecords().get(0).getTitle());
    }

    @Test
    void addBook_NewBook_Success() {
        Book newBook = new Book();
        newBook.setTitle("新书");
        newBook.setAuthor("作者");
        newBook.setStock(5);

        when(bookMapper.insert(any(Book.class))).thenReturn(1);

        Book result = bookService.addBook(newBook);

        assertNotNull(result);
        assertEquals(5, result.getAvailableStock());
        assertNotNull(result.getCreateTime());
        assertNotNull(result.getUpdateTime());
        verify(bookMapper).insert(any(Book.class));
    }

    @Test
    void updateBook_BookExists_Success() {
        Book updateBook = new Book();
        updateBook.setId(1L);
        updateBook.setTitle("更新后的标题");
        updateBook.setStock(15);

        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(bookMapper.updateById(any(Book.class))).thenReturn(1);
        when(bookMapper.selectById(1L)).thenReturn(updateBook);

        Book result = bookService.updateBook(updateBook);

        assertNotNull(result);
        assertEquals(15, testBook.getStock() + 5);
        verify(bookMapper).updateById(any(Book.class));
    }

    @Test
    void updateBook_BookNotFound_ThrowsException() {
        Book updateBook = new Book();
        updateBook.setId(999L);

        when(bookMapper.selectById(999L)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            bookService.updateBook(updateBook);
        });
    }

    @Test
    void deleteBook_BookExists_Success() {
        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(bookMapper.deleteById(1L)).thenReturn(1);

        boolean result = bookService.deleteBook(1L);

        assertTrue(result);
        verify(bookMapper).deleteById(1L);
    }

    @Test
    void deleteBook_BookNotFound_ThrowsException() {
        when(bookMapper.selectById(999L)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            bookService.deleteBook(999L);
        });
    }

    @Test
    void getAllCategories_ReturnsDistinctCategories() {
        Book book1 = new Book();
        book1.setCategory("计算机");
        Book book2 = new Book();
        book2.setCategory("文学");
        Book book3 = new Book();
        book3.setCategory("计算机");

        when(bookMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(book1, book2, book3));

        List<String> categories = bookService.getAllCategories();

        assertNotNull(categories);
        assertEquals(2, categories.size());
        assertTrue(categories.contains("计算机"));
        assertTrue(categories.contains("文学"));
    }

    @Test
    void decreaseAvailableStock_StockAvailable_Success() {
        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(bookMapper.updateById(any(Book.class))).thenReturn(1);

        boolean result = bookService.decreaseAvailableStock(1L);

        assertTrue(result);
        assertEquals(9, testBook.getAvailableStock());
    }

    @Test
    void decreaseAvailableStock_OutOfStock_ThrowsException() {
        testBook.setAvailableStock(0);
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        assertThrows(RuntimeException.class, () -> {
            bookService.decreaseAvailableStock(1L);
        });
    }

    @Test
    void increaseAvailableStock_NotFull_Success() {
        testBook.setAvailableStock(5);
        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(bookMapper.updateById(any(Book.class))).thenReturn(1);

        boolean result = bookService.increaseAvailableStock(1L);

        assertTrue(result);
        assertEquals(6, testBook.getAvailableStock());
    }

    @Test
    void increaseAvailableStock_FullStock_ThrowsException() {
        testBook.setAvailableStock(testBook.getStock());
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        assertThrows(RuntimeException.class, () -> {
            bookService.increaseAvailableStock(1L);
        });
    }
}
