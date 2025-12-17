package com.zzyl.service;

import com.zzyl.base.PageResponse;
import com.zzyl.vo.NursingLevelVo;

import java.util.List;

public interface NursingLevelService {

    int create(NursingLevelVo vo);

    NursingLevelVo getById(Long id);

    int update(NursingLevelVo vo);

    int deleteById(Long id);

    int updateStatus(Long id, Integer status);

    PageResponse<NursingLevelVo> listByPage(Integer pageNum, Integer pageSize, String name, Integer status);

    List<NursingLevelVo> listAll();
}
