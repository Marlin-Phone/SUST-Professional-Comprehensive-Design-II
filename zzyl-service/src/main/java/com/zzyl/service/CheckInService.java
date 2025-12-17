package com.zzyl.service;

import com.zzyl.base.PageResponse;
import com.zzyl.dto.CheckInApplyDto;
import com.zzyl.entity.CheckIn;
import com.zzyl.vo.CheckInDetailVo;
import com.zzyl.vo.CheckInPageQueryVo;

import java.util.List;

public interface CheckInService {
    void addCheckIn(CheckIn checkIn);
    CheckIn getCheckInById(Long id);
    void updateCheckIn(CheckIn checkIn);
    void deleteCheckIn(Long id);
    List<CheckIn> getCheckIns(int pageNum, int pageSize, String elderName, String idCardNo);
    /**
     * 分页条件查询
     * @param pageNum
     * @param pageSize
     * @param elderName
     * @param idCardNo
     * @return
     */
    PageResponse<CheckInPageQueryVo> pageQuery(Integer pageNum, Integer pageSize, String elderName, String idCardNo);

    /**
     * 申请入住
     * @param dto
     */
    void apply(CheckInApplyDto dto);

    /**
     * 入住详情
     *
     * @param id 入住id
     * @return 入住详情
     */
    CheckInDetailVo detail(Long id);
}
