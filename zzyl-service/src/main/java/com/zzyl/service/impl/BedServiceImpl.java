package com.zzyl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.zzyl.dto.BedDto;
import com.zzyl.entity.Bed;
import com.zzyl.exception.BaseException;
import com.zzyl.mapper.BedMapper;
import com.zzyl.service.BedService;
import com.zzyl.utils.ObjectUtil;
import com.zzyl.vo.BedVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.prefs.BackingStoreException;

@Service
public class BedServiceImpl implements BedService {

    @Autowired
    private BedMapper bedMapper;

    @Override
    public List<BedVo> getBedsByRoomId(Long roomId) {
        return bedMapper.getBedsByRoomId(roomId);
    }

    /**
     * 添加新的床位
     * @param bedDto 床位数据传输对象
     */
    @Override
    public void addBed(BedDto bedDto) {
        Bed bed = BeanUtil.toBean(bedDto, Bed.class);
        bed.setCreateTime(LocalDateTime.now());
        bed.setCreateBy(1L);
        bed.setBedStatus(0);
        bedMapper.addBed(bed);
    }

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    @Override
    public BedVo getById(Long id) {
        Bed bed = bedMapper.getBedById(id);
        return BeanUtil.toBean(bed,BedVo.class);
    }

    /**
     * 修改床位
     * @param bedDto
     */
    @Override
    public void updateBed(BedDto bedDto) {

        Bed bed = bedMapper.getBedById(bedDto.getId());
        if(bed == null){
            throw new RuntimeException("床位不存在，不能修改");
        }
        bed.setBedNumber(bedDto.getBedNumber());
        bed.setSort(bedDto.getSort());
        bed.setUpdateTime(LocalDateTime.now());
        bedMapper.updateBed(bed);
    }

    /**
     * 删除床位
     * @param id
     */
    @Override
    public void delBed(Long id) {
        bedMapper.deleteBedById(id);
    }

}

