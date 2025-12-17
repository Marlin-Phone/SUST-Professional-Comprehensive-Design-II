package com.zzyl.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.zzyl.base.PageResponse;
import com.zzyl.mapper.NursingPlanMapper;
import com.zzyl.service.NursingPlanService;
import com.zzyl.vo.NursingPlanVo;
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
}
