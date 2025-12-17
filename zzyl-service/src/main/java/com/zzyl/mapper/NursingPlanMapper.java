package com.zzyl.mapper;

import com.zzyl.entity.NursingPlan;
import com.zzyl.vo.NursingPlanVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NursingPlanMapper {
    List<NursingPlanVo> listByPage(String name, Integer status);

    void insert(NursingPlan plan);

    NursingPlanVo getById(Long id);

    void update(NursingPlan plan);

    @Delete("delete from nursing_plan where id = #{id}")
    void deleteById(Long id);
}