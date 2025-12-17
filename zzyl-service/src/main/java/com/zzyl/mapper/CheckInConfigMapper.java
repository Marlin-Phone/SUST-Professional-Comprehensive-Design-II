package com.zzyl.mapper;

import com.zzyl.entity.CheckInConfig;
import com.zzyl.vo.CheckInConfigVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CheckInConfigMapper {
    void insert(CheckInConfig checkInConfig);
    CheckInConfig selectById(Long id);
    void update(CheckInConfig checkInConfig);
    void deleteById(Long id);
    List<CheckInConfig> selectByConditions(@Param("pageNum") int pageNum, 
                                            @Param("pageSize") int pageSize,
                                            @Param("elderName") String elderName,
                                            @Param("idCardNo") String idCardNo);

    @Select("select * from check_in_config where elder_id = #{elderId}")
    CheckInConfigVo selectByElderId(Long elderId);
}