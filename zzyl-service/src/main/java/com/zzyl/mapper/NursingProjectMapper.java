package com.zzyl.mapper;

import com.zzyl.entity.NursingProject;
import com.zzyl.vo.NursingProjectVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NursingProjectMapper {

    public List<NursingProjectVo> selectByPage(String name,Integer status,Integer pageNum,Integer pageSize);

    /**
     * 新增护理项目
     *
     * @param nursingProject 护理项目对象
     * @return int
     */
    int insert(NursingProject nursingProject);

    /**
     * 根据id查询护理项目
     * @param id
     * @return
     */
    NursingProjectVo selectById(Long id);

    /**
     * 更新护理项目
     * @param nursingProject
     */
    void update(NursingProject nursingProject);

    /**
     * 启用和禁用护理项目
     * @param id
     * @param status
     * @return
     */
    void updateStatus(@Param("id") Long id, @Param("status")Integer status);

    /**
     * 删除护理项目
     * @param id
     * @return
     */
    void deleteById(Long id);

    @Select("select * from nursing_project")
    List<NursingProjectVo> selectAll();

}
