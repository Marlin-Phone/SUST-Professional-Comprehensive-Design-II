package com.zzyl.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.zzyl.base.PageResponse;
import com.zzyl.mapper.NursingLevelMapper;
import com.zzyl.service.NursingLevelService;
import com.zzyl.vo.NursingLevelVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NursingLevelServiceImpl implements NursingLevelService {

    @Autowired
    private NursingLevelMapper nursingLevelMapper;

    @Override
    public int create(NursingLevelVo vo) {
        return nursingLevelMapper.insert(vo);
    }

    @Override
    public NursingLevelVo getById(Long id) {
        return nursingLevelMapper.selectById(id);
    }

    @Override
    public int update(NursingLevelVo vo) {
        return nursingLevelMapper.update(vo);
    }

    @Override
    public int deleteById(Long id) {
        return nursingLevelMapper.deleteById(id);
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        return nursingLevelMapper.updateStatusById(id, status);
    }

    @Override
    public PageResponse<NursingLevelVo> listByPage(Integer pageNum, Integer pageSize, String name, Integer status) {
        Page<?> page = PageHelper.startPage(pageNum, pageSize);
        nursingLevelMapper.selectByCondition(name, status);
        return PageResponse.of(page, NursingLevelVo.class);
    }

    @Override
    public List<NursingLevelVo> listAll() {
        return nursingLevelMapper.selectAll();
    }
}
