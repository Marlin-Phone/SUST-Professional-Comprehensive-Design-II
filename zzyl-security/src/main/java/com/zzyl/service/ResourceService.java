package com.zzyl.service;

import com.zzyl.dto.ResourceDto;
import com.zzyl.vo.MenuVo;
import com.zzyl.vo.ResourceVo;
import com.zzyl.vo.TreeVo;

import java.util.List;


public interface ResourceService {

    /**
     * 多条件列表查询
     * @param resourceDto
     * @return
     */
    public List<ResourceVo> getList(ResourceDto resourceDto);

    /**
     * 封装资源的树形结构
     * @param resourceDto
     * @return
     */
    public TreeVo resourceTreeVo(ResourceDto resourceDto);

    /**
     * 添加资源
     * @param resourceDto
     */
    public void createResource(ResourceDto resourceDto);

    /**
     * 修改资源
     * @param resourceDto
     */
    public void updateResource(ResourceDto resourceDto);

    /**
     * 启用禁用
     * @param resourceVo
     * @return
     */
    void isEnable(ResourceVo resourceVo);

    /**
     * 删除菜单
     * @param menuId
     */
    void deleteByResourceNo(String menuId);

    /**
     * 我的菜单
     * @param userId
     * @return
     */
    public List<MenuVo> menus(Long userId);

    public List<MenuVo> buttons();
}
