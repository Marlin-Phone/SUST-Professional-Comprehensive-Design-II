package com.zzyl.service;

import com.zzyl.base.PageResponse;
import com.zzyl.dto.RoleDto;
import com.zzyl.vo.RoleVo;

import java.util.List;
import java.util.Set;

public interface RoleService {

    /**
     * 分页查询
     * @param pageNum
     * @param pageSize
     * @param roleDto
     * @return
     */
    public PageResponse<RoleVo> selectPage(Integer pageNum,Integer pageSize,RoleDto roleDto);

    /**
     * 添加角色
     * @param roleDto
     */
    public void createRole(RoleDto roleDto);

    /**
     * 查询当前角色对应的资源数据
     * @param roleId
     * @return
     */
    public Set<String> selectCheckedResource(Long roleId);

    /**
     * 修改角色
     * @param roleDto
     */
    public Boolean updateRole(RoleDto roleDto);

    /**
     * 删除角色
     * @param roleId
     */
    public void deleteByRoleId(Long roleId);

    /***
     *  角色下拉框
     * @return
     */
    List<RoleVo> initRoles();

    List<RoleVo> findRoleVoListInUserId(List<Long> list);
}
