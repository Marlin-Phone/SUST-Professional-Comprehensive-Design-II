package com.zzyl.service.impl;

import com.github.pagehelper.PageHelper;
import com.zzyl.entity.CheckInConfig;
import com.zzyl.mapper.CheckInConfigMapper;
import com.zzyl.service.CheckInConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CheckInConfigServiceImpl implements CheckInConfigService {

    @Autowired
    private CheckInConfigMapper checkInConfigMapper;

    @Override
    public void addCheckInConfig(CheckInConfig checkInConfig) {
        checkInConfigMapper.insert(checkInConfig);
    }

    @Override
    public CheckInConfig getCheckInConfigById(Long id) {
        return checkInConfigMapper.selectById(id);
    }

    @Override
    public void updateCheckInConfig(CheckInConfig checkInConfig) {
        checkInConfigMapper.update(checkInConfig);
    }

    @Override
    public void deleteCheckInConfig(Long id) {
        checkInConfigMapper.deleteById(id);
    }

    @Override
    public List<CheckInConfig> getCheckInConfigs(int pageNum, int pageSize, String elderName, String idCardNo) {
        PageHelper.startPage(pageNum, pageSize);
        return checkInConfigMapper.selectByConditions(pageNum, pageSize, elderName, idCardNo);
    }

}