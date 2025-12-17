package com.zzyl.mapper;

import com.zzyl.entity.CheckIn;
import com.zzyl.entity.Elder;
import com.zzyl.vo.CheckInPageQueryVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CheckInMapper {
    void insert(CheckIn checkIn);
    CheckIn selectById(Long id);
    void update(CheckIn checkIn);
    void deleteById(Long id);
    List<CheckIn> selectByConditions(@Param("pageNum") int pageNum, 
                                      @Param("pageSize") int pageSize,
                                      @Param("elderName") String elderName,
                                      @Param("idCardNo") String idCardNo);

    List<CheckInPageQueryVo> selectByPage(String elderName, String idCardNo);

    @Select("select * from elder where id_card_no = #{idCardNo} and status = #{status}")
    Elder selectByIdCardAndStatus(String idCardNo, int status);
}