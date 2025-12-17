package com.zzyl.service;

import com.zzyl.vo.NursingProjectVo;

import java.util.List;

public interface NursingProjectService {
    /**
     * 查询所有护理项目
     * @return
     */
    List<NursingProjectVo> selectAll();
}
