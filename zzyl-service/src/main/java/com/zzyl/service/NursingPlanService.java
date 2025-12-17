package com.zzyl.service;

import com.zzyl.base.PageResponse;
import com.zzyl.dto.NursingPlanDto;
import com.zzyl.vo.NursingPlanVo;

import java.util.List;

public interface NursingPlanService {

    /**
     * 分页条件查询
     * @param name
     * @param status
     * @param pageNum
     * @param pageSize
     * @return
     */
    PageResponse<NursingPlanVo> listByPage(String name, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 新增护理计划
     * @param dto
     */
    void add(NursingPlanDto dto);

    /**
     * 根据id查询护理计划
     */
    NursingPlanVo getById(Long id);

    /**
     * 修改护理计划
     * @param dto
     */
    void update(NursingPlanDto dto);

    /**
     * 删除护理计划
     * @param id
     */
    void deleteById(Long id);

    /**
     * 启用或禁用
     * @param id
     * @param status
     */
    void enableOrDisable(Long id, Integer status);

    /**
     * 查询所有护理计划
     * @return
     */
    public List<NursingPlanVo> getAllNursingPlan();
}