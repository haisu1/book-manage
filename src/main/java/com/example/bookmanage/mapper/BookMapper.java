package com.example.bookmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bookmanage.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BookMapper extends BaseMapper<Book> {

    Page<Book> searchBooks(Page<Book> page,
                           @Param("keyword") String keyword,
                           @Param("category") String category,
                           @Param("author") String author,
                           @Param("publisher") String publisher);
}
