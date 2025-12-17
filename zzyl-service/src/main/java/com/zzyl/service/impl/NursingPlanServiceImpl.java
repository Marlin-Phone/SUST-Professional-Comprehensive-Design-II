package com.zzyl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.zzyl.base.PageResponse;
import com.zzyl.dto.NursingPlanDto;
import com.zzyl.entity.NursingPlan;
import com.zzyl.entity.NursingProjectPlan;
import com.zzyl.mapper.NursingPlanMapper;
import com.zzyl.mapper.NursingProjectPlanMapper;
import com.zzyl.service.NursingPlanService;
import com.zzyl.vo.NursingPlanVo;
import com.zzyl.vo.NursingProjectPlanVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NursingPlanServiceImpl implements NursingPlanService {

    @Autowired
    private NursingPlanMapper nursingPlanMapper;

    /**
     * 分页条件查询
     * @param name
     * @param status
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Override
    public PageResponse<NursingPlanVo> listByPage(String name, Integer status, Integer pageNum, Integer pageSize) {

        // 使用 PageHelper 分页插件
        PageHelper.startPage(pageNum, pageSize);
        // 获取所有护理计划
        List<NursingPlanVo> list = nursingPlanMapper.listByPage(name, status);
        Page<NursingPlanVo> page = (Page<NursingPlanVo>) list;
        return PageResponse.of(page, NursingPlanVo.class);
    }

    @Autowired
    private NursingProjectPlanMapper nursingProjectPlanMapper;

    /**
     * 新增护理计划
     * @param dto
     */
    @Override
    public void add(NursingPlanDto dto) {
        NursingPlan plan = BeanUtil.toBean(dto, NursingPlan.class);
        plan.setStatus(1);
        nursingPlanMapper.insert(plan);
        dto.getProjectPlans().forEach(v -> v.setPlanId(plan.getId()));
        //批量新增
        //类型转换
        List<NursingProjectPlan> nursingProjectPlans = BeanUtil.copyToList(dto.getProjectPlans(), NursingProjectPlan.class);
        nursingProjectPlanMapper.insertList(nursingProjectPlans);
    }

    /**
     * 根据id查询护理计划
     * @param id
     */
    @Override
    public NursingPlanVo getById(Long id) {

        NursingPlanVo nursingPlanVo = nursingPlanMapper.getById(id);

        //根据护理计划查询护理项目列表
        Long planId = nursingPlanVo.getId();
        List<NursingProjectPlanVo> nursingProjectPlans = nursingProjectPlanMapper.getByPlanId(planId);
        nursingPlanVo.setProjectPlans(nursingProjectPlans);
        return nursingPlanVo;
    }

    /**
     * 修改护理计划
     */
    @Override
    public void update(NursingPlanDto dto) {
        NursingPlan plan = BeanUtil.toBean(dto, NursingPlan.class);
        //删除之前的关系
        nursingProjectPlanMapper.deleteByPlanId(dto.getId());

        //重新批量添加
        dto.getProjectPlans().forEach(v -> v.setPlanId(plan.getId()));
        //批量新增
        //类型转换
        List<NursingProjectPlan> nursingProjectPlans = BeanUtil.copyToList(dto.getProjectPlans(), NursingProjectPlan.class);
        nursingProjectPlanMapper.insertList(nursingProjectPlans);

        //修改护理计划
        nursingPlanMapper.update(plan);
    }

    /**
     * 删除护理计划
     * @param id
     */
    @Override
    public void deleteById(Long id) {
        //删除之前的关系
        nursingProjectPlanMapper.deleteByPlanId(id);
        nursingPlanMapper.deleteById(id);
    }

    /**
     * 启用或禁用
     * @param id
     * @param status
     */
    @Override
    public void enableOrDisable(Long id, Integer status) {
        nursingPlanMapper.updateStatus(id, status);
    }

    @Override
    public List<NursingPlanVo> getAllNursingPlan() {
        return nursingPlanMapper.listAll();
    }
}
