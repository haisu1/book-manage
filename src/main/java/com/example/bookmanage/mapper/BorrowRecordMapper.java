package com.example.bookmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bookmanage.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    Page<BorrowRecord> selectBorrowRecordsWithDetail(Page<BorrowRecord> page,
                                                     @Param("userId") Long userId,
                                                     @Param("status") Integer status);

    List<BorrowRecord> selectOverdueRecords(@Param("now") LocalDateTime now);
}
