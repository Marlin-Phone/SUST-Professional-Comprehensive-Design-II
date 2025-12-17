package com.zzyl.mapper;

import com.zzyl.dto.ResourceDto;
import com.zzyl.entity.Resource;
import com.zzyl.vo.MenuVo;
import com.zzyl.vo.ResourceVo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ResourceMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Resource record);

    int insertSelective(Resource record);

    Resource selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Resource record);

    int updateByPrimaryKey(Resource record);

    /**
     * 这是Mybatis Generator拓展插件生成的方法(请勿删除).
     * This method corresponds to the database table sys_resource
     *
     * @mbg.generated
     * @author hewei
     */
    int batchInsert(@Param("list") List<Resource> list);

    List<Resource> selectList(ResourceDto resourceDto);

    @Select("select * from sys_resource where resource_no = #{resourceNo}")
    public Resource selectByResourceNo(String resourceNo);


    @Update("update sys_resource set data_state = #{dataState} where resource_no = #{resourceNo} ")
    void updateByResourceNo(@Param("resourceNo") String resourceNo, @Param("dataState") String dataState);

    @Update("update sys_resource set data_state = #{dataState} where parent_resource_no like concat(#{resourceNo},'%')")
    void updateByParentResourceNo(@Param("resourceNo")String resourceNo,@Param("dataState") String dataState);

    @Select("select count(1) from sys_resource where parent_resource_no = #{resourceNo}")
    int hasChildByMenuId(String resourceNo);

    @Delete("delete from sys_resource where resource_no = #{resourceNo}")
    void deleteByResourceNo(String resourceNo);

    List<Resource> selectByUserId(Long userId);

    List<MenuVo> selectMenuByUserId(Long userId);

    List<ResourceVo> findResourceVoListInRoleId(@Param("roleIds")List<Long> roleIds);

    List<ResourceVo> findButtonVoListInRoleId(@Param("roleIds") List<Long> roleIds);
}