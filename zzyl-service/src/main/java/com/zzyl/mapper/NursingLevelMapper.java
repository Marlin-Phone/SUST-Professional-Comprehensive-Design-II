package com.zzyl.mapper;

import com.zzyl.vo.NursingLevelVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NursingLevelMapper {

    int insert(NursingLevelVo vo);

    NursingLevelVo selectById(@Param("id") Long id);

    int update(NursingLevelVo vo);

    int deleteById(@Param("id") Long id);

    int updateStatusById(@Param("id") Long id, @Param("status") Integer status);

    List<NursingLevelVo> selectByCondition(@Param("name") String name, @Param("status") Integer status);

    List<NursingLevelVo> selectAll();
}
