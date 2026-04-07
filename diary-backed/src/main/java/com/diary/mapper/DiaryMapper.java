package com.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.diary.entity.Diary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface DiaryMapper extends BaseMapper<Diary> {

    // 查询已删除超过指定时间的日记
    @Select("SELECT * FROM diary WHERE is_deleted = 1 AND delete_time < #{time}")
    List<Diary> selectDeletedBefore(@Param("time") LocalDateTime time);

    // 物理删除已删除超过指定时间的日记
    @Update("DELETE FROM diary WHERE is_deleted = 1 AND delete_time < #{time}")
    int deleteBefore(@Param("time") LocalDateTime time);
}