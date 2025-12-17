package com.zzyl.mapper;

import com.zzyl.entity.NursingPlan;
import com.zzyl.vo.NursingPlanVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Mapper
public interface NursingPlanMapper {
    List<NursingPlanVo> listByPage(String name, Integer status);

    void insert(NursingPlan plan);

    NursingPlanVo getById(Long id);

    void update(NursingPlan plan);

    @Delete("delete from nursing_plan where id = #{id}")
    void deleteById(Long id);

    /**
     * 启用或禁用护理计划
     * @param id ID
     * @param status 状态，0：禁用，1：启用
     */
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 查询所有护理计划
     * @return
     */
    @Select("select * from nursing_plan")
    List<NursingPlanVo> listAll();
}