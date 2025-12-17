package com.zzyl.mapper;

import com.zzyl.vo.NursingProjectVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NursingProjectMapper {

    @Select("select * from nursing_project")
    List<NursingProjectVo> selectAll();

}
