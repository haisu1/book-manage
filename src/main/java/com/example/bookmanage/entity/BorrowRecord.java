package com.example.bookmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("borrow_record")
public class BorrowRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("book_id")
    private Long bookId;

    @TableField("borrow_time")
    private LocalDateTime borrowTime;

    @TableField("due_time")
    private LocalDateTime dueTime;

    @TableField("return_time")
    private LocalDateTime returnTime;

    private Integer status;

    @TableField(exist = false)
    private String bookTitle;

    @TableField(exist = false)
    private String bookAuthor;

    @TableField(exist = false)
    private String bookIsbn;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String nickname;
}
