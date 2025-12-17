package com.zzyl.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.zzyl.base.PageResponse;
import com.zzyl.entity.CheckIn;
import com.zzyl.mapper.CheckInMapper;
import com.zzyl.service.CheckInService;
import com.zzyl.vo.CheckInPageQueryVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CheckInServiceImpl implements CheckInService {

    @Autowired
    private CheckInMapper checkInMapper;

    @Override
    public void addCheckIn(CheckIn checkIn) {
        checkInMapper.insert(checkIn);
    }

    @Override
    public CheckIn getCheckInById(Long id) {
        return checkInMapper.selectById(id);
    }

    @Override
    public void updateCheckIn(CheckIn checkIn) {
        checkInMapper.update(checkIn);
    }

    @Override
    public void deleteCheckIn(Long id) {
        checkInMapper.deleteById(id);
    }

    @Override
    public List<CheckIn> getCheckIns(int pageNum, int pageSize, String elderName, String idCardNo) {
        PageHelper.startPage(pageNum, pageSize);
        return checkInMapper.selectByConditions(pageNum, pageSize, elderName, idCardNo);
    }

    /**
     * 分页条件查询
     * @param pageNum
     * @param pageSize
     * @param elderName
     * @param idCardNo
     * @return
     */
    @Override
    public PageResponse<CheckInPageQueryVo> pageQuery(Integer pageNum, Integer pageSize, String elderName, String idCardNo) {
        PageHelper.startPage(pageNum, pageSize);
        List<CheckInPageQueryVo> list =  checkInMapper.selectByPage(elderName, idCardNo);
        Page<CheckInPageQueryVo> page = (Page<CheckInPageQueryVo>) list;
        return PageResponse.of(page, CheckInPageQueryVo.class);
    }
}