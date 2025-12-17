package com.zzyl.service;

import com.zzyl.entity.CheckInConfig;
import java.util.List;

public interface CheckInConfigService {
    void addCheckInConfig(CheckInConfig checkInConfig);
    CheckInConfig getCheckInConfigById(Long id);
    void updateCheckInConfig(CheckInConfig checkInConfig);
    void deleteCheckInConfig(Long id);
    List<CheckInConfig> getCheckInConfigs(int pageNum, int pageSize, String elderName, String idCardNo);
}