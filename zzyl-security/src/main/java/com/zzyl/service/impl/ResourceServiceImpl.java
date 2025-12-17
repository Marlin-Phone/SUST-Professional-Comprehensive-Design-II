package com.zzyl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.google.common.collect.Lists;
import com.zzyl.constant.CacheConstants;
import com.zzyl.constant.SuperConstant;
import com.zzyl.dto.ResourceDto;
import com.zzyl.entity.Resource;
import com.zzyl.enums.BasicEnum;
import com.zzyl.exception.BaseException;
import com.zzyl.mapper.ResourceMapper;
import com.zzyl.mapper.RoleResourceMapper;
import com.zzyl.service.ResourceService;
import com.zzyl.service.RoleService;
import com.zzyl.utils.EmptyUtil;
import com.zzyl.utils.NoProcessing;
import com.zzyl.utils.StringUtils;
import com.zzyl.utils.UserThreadLocal;
import com.zzyl.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ResourceServiceImpl implements ResourceService {

    @Autowired
    private ResourceMapper resourceMapper;

    /**
     * 多条件列表查询
     * @param resourceDto
     * @return
     */
    @Cacheable(cacheNames = CacheConstants.LIST,key = "#resourceDto.hashCode()")
    @Override
    public List<ResourceVo> getList(ResourceDto resourceDto) {
        List<Resource> resources = resourceMapper.selectList(resourceDto);
        return BeanUtil.copyToList(resources,ResourceVo.class);
    }

    /**
     * 封装资源的树形结构
     *
     * @param resourceDto
     * @return
     */
    @Cacheable(cacheNames = CacheConstants.TREE)
    @Override
    public TreeVo resourceTreeVo(ResourceDto resourceDto) {

        //根节点的编号：100001000000000
        //根据根节点的编号，查询出来所有的子孙节点，好处：只查一次数据库
        ResourceDto dto = ResourceDto.builder()
                .parentResourceNo(NoProcessing.processString(SuperConstant.ROOT_PARENT_ID))
                .resourceType(SuperConstant.MENU)
                .dataState(SuperConstant.DATA_STATE_0)
                .build();
        //所有的菜单数据,可以认为，表中的所有数据
        List<Resource> resources = resourceMapper.selectList(dto);
        //最终返回的数据结构
        List<TreeItemVo> itemVos = new ArrayList<>();

        //手动构建一个根节点
        Resource root = new Resource();
        root.setResourceNo(SuperConstant.ROOT_PARENT_ID);
        root.setResourceName("智慧养老院");

        //递归调用封装数据
        recursionTreeItem(itemVos,root,resources);


        return TreeVo.builder().items(itemVos).build();
    }

    /**
     * 递归调用封装数据
     * @param itemVos
     * @param root
     * @param resources  所有的数据
     */
    private void recursionTreeItem(List<TreeItemVo> itemVos, Resource root, List<Resource> resources) {
        //第一次：构建根节点（智慧养老院）
        TreeItemVo treeItemVo = TreeItemVo.builder()
                .id(root.getResourceNo())
                .label(root.getResourceName()).build();
        //找根节点的孩子
        List<Resource> childrenList = resources.stream()
                .filter(n -> n.getParentResourceNo().equals(root.getResourceNo()))
                .collect(Collectors.toList());
        //
        /*List<Resource> new_ = new ArrayList<>();
        for (Resource resource : resources) {
            if(resource.getParentResourceNo().equals(root.getResourceNo())){
                new_.add(resource);
            }
        }*/

        if(!EmptyUtil.isNullOrEmpty(childrenList)){
            //根节点的孩子
            List<TreeItemVo> listChildren = new ArrayList<>();
            childrenList.forEach(resource -> {
                recursionTreeItem(listChildren,resource,resources);
            });
            treeItemVo.setChildren(listChildren);
        }
        itemVos.add(treeItemVo);
    }

    /**
     * 添加资源
     * @param resourceDto
     */
    @Caching(evict = {@CacheEvict(cacheNames = CacheConstants.LIST,allEntries = true),
            @CacheEvict(cacheNames = CacheConstants.TREE,allEntries = true)})
    @Override
    public void createResource(ResourceDto resourceDto) {
        //属性拷贝
        Resource resource = BeanUtil.toBean(resourceDto, Resource.class);
        //查询父资源
        Resource parenResource = resourceMapper.selectByResourceNo(resourceDto.getParentResourceNo());
        resource.setDataState(parenResource.getDataState());
        //创建当前资源的编号
        boolean isIgnore = true;
        //判断是否是按钮，如果是按钮，则不限制层级
        if(StringUtils.isNotEmpty(resourceDto.getResourceType())
                && resourceDto.getResourceType().equals(SuperConstant.BUTTON)){
            isIgnore=false;
        }

        String resourceNo = createResourceNo(resourceDto.getParentResourceNo(),isIgnore);
        resource.setResourceNo(resourceNo);

        resourceMapper.insert(resource);

    }

    /**
     * 创建资源的编号
     * @param parentResourceNo
     * @return
     */
    private String createResourceNo(String parentResourceNo,boolean isIgnore) {

        //判断资源编号是否大于三级
        //100 001 000 000 000
        //100 001 001 000 000
        //100 001 001 001 000
        //100 001 001 001 001 001
        if(isIgnore && NoProcessing.processString(parentResourceNo).length() / 3 >= 5){
            throw new BaseException(BasicEnum.RESOURCE_DEPTH_UPPER_LIMIT);
        }

        //根据父资源编号查询子资源
        ResourceDto dto = ResourceDto.builder().parentResourceNo(parentResourceNo).build();
        List<Resource> resources = resourceMapper.selectList(dto);
        if(EmptyUtil.isNullOrEmpty(resources)){
            //无下属节点，创建新的节点编号  100 001 001 001 000--->100 001 001 001 001
            return NoProcessing.createNo(parentResourceNo,false);
        }else {
            //有下属节点，在已有的节点上追加
            //先获取已有节点的最大值--100001003000000
            Long maxNo = resources.stream().map(resource -> {
                return Long.valueOf(resource.getResourceNo());
            }).max(Comparator.comparing(i -> i)).get();

            return NoProcessing.createNo(String.valueOf(maxNo),true);
        }


    }

    /**
     * 修改资源
     * @param resourceDto
     */
    @Caching(evict = {@CacheEvict(cacheNames = CacheConstants.LIST,allEntries = true),
            @CacheEvict(cacheNames = CacheConstants.TREE,allEntries = true)})
    @Override
    public void updateResource(ResourceDto resourceDto) {
        //转换
        Resource resource = BeanUtil.toBean(resourceDto, Resource.class);
        int flag = resourceMapper.updateByPrimaryKeySelective(resource);
        if (flag == 0) {
            throw new RuntimeException("修改资源信息出错");
        }
    }

    /**
     * 启用禁用
     * @param resourceVo
     * @return
     */
    @Caching(evict = {@CacheEvict(cacheNames = CacheConstants.LIST,allEntries = true),
            @CacheEvict(cacheNames = CacheConstants.TREE,allEntries = true)})
    @Override
    public void isEnable(ResourceVo resourceVo) {
        //启用菜单
        if (resourceVo.getDataState().equals("0")) {
            //判断父级菜单是否是禁用，如果是禁用，不允许启用
            String parentResourceNo = resourceVo.getParentResourceNo();
            Resource parentResource = resourceMapper.selectByResourceNo(parentResourceNo);
            if (parentResource != null && parentResource.getDataState().equals("1")) {
                throw new BaseException(BasicEnum.PARENT_MENU_DISABLE);
            }
        }
        //TODO 当按钮被分配的时候，出错误提示：按钮已分配，不允许禁用   已完成
        int count = roleResourceMapper.checkMenuExistRole(resourceVo.getResourceNo());
        if (resourceVo.getDataState().equals("1") && count > 0) {
            Resource resource = resourceMapper.selectByResourceNo(resourceVo.getResourceNo());
            if(resource.getResourceType().equals("m")){
                throw new BaseException(BasicEnum.MENU_DISTRIBUTED);
            }else {
                throw new BaseException(BasicEnum.BUTTON_DISTRIBUTED);
            }
        }


        //判断是否有子菜单，如果有子菜单，则一起启用或禁用
        String resourceNo = resourceVo.getResourceNo();
        resourceMapper.updateByResourceNo(resourceNo, resourceVo.getDataState());
        resourceMapper.updateByParentResourceNo(NoProcessing.processString(resourceNo), resourceVo.getDataState());
    }

    /**
     * 删除菜单
     * @param resourceNo
     */
    @Caching(evict = {@CacheEvict(cacheNames = CacheConstants.LIST,allEntries = true),
            @CacheEvict(cacheNames = CacheConstants.TREE,allEntries = true)})
    @Override
    public void deleteByResourceNo(String resourceNo) {
        if (hasChildByMenuId(resourceNo)) {
            throw new RuntimeException("存在子菜单,不允许删除");
        }

        //TODO 如果当前菜单被角色引用，则不能删除 已完成
        if (checkMenuExistRole(resourceNo)) {
            throw new RuntimeException("菜单已分配,不允许删除");
        }

        Resource resource = resourceMapper.selectByResourceNo(resourceNo);
        if(resource == null || resource.getDataState().equals(SuperConstant.DATA_STATE_0)){
            throw new RuntimeException("菜单启用状态,不能删除");
        }

        resourceMapper.deleteByResourceNo(resourceNo);
    }

    @Autowired
    private RoleResourceMapper roleResourceMapper;

    /**
     * 查询菜单使用数量
     *
     * @param resourceNo 菜单编号
     * @return 结果
     */
    public boolean checkMenuExistRole(String resourceNo) {
        int result = roleResourceMapper.checkMenuExistRole(resourceNo);
        return result > 0 ? true : false;
    }



    /**
     * 判断是否有子菜单
     * @param resourceNo
     * @return
     */
    private boolean hasChildByMenuId(String resourceNo) {
        int result = resourceMapper.hasChildByMenuId(resourceNo);
        return result > 0 ? true : false;
    }

    /**
     * 我的菜单
     * @param userId
     * @return
     *//*
    @Override
    public List<MenuVo> menus(Long userId) {

        //查询数据
        List<MenuVo> menuVoList = resourceMapper.selectMenuByUserId(userId);
        if(EmptyUtil.isNullOrEmpty(menuVoList)){
            throw new BaseException(BasicEnum.USER_ROLE_AND_MENU_EMPTY);
        }

        Map<String, List<MenuVo>> parentMap = menuVoList.stream().collect(Collectors.groupingBy(MenuVo::getParentResourceNo));
        //遍历原始数据
        menuVoList.forEach(menuVo -> {
            //补全数据
            menuVo.setMeta(MenuMetaVo.builder().title(menuVo.getName()).build());
            menuVo.setRedirect("/"+menuVo.getName());
            //根据当前资源编号查询子资源
            List<MenuVo> childrenList = parentMap.get(menuVo.getResourceNo());
            if(!EmptyUtil.isNullOrEmpty(childrenList)){
                childrenList.forEach(m->{
                    m.setMeta(MenuMetaVo.builder().title(m.getName()).build());
                    m.setRedirect("/"+m.getName());
                });
                menuVo.setChildren(childrenList);
            }
        });

        return parentMap.get(SuperConstant.ROOT_PARENT_ID);
    }*/

    @Autowired
    private RoleService roleService;

    /**
     * 我的菜单
     * @param userId
     * @return
     */
    @Override
    public List<MenuVo> menus(Long userId) {
        Long mgtUserId = UserThreadLocal.getMgtUserId();
        //查询对应角色
        List<RoleVo> roleVoList = roleService.findRoleVoListInUserId(Arrays.asList(mgtUserId));
        List<Long> roleIds = roleVoList.stream().map(RoleVo::getId).collect(Collectors.toList());
        if (CollUtil.isEmpty(roleIds)) {
            throw new BaseException(BasicEnum.USER_ROLE_AND_MENU_EMPTY);
        }
        //查询角色对应的所有的菜单数据
        List<ResourceVo> resources = resourceMapper.findResourceVoListInRoleId(roleIds);
        List<MenuVo> list = new ArrayList<>();

        //检索顶级菜单数据
        List<ResourceVo> parentResources = resources.stream().filter(x -> x.getParentResourceNo().equals(SuperConstant.ROOT_PARENT_ID)).collect(Collectors.toList());
        parentResources.forEach(resourceVo -> {
            MenuVo menuVo = new MenuVo();
            menuVo.setName(resourceVo.getResourceName());
            menuVo.setPath(resourceVo.getRequestPath());
            MenuMetaVo menuMetaVo = MenuMetaVo.builder()
                    .icon(resourceVo.getIcon())
                    .title(resourceVo.getResourceName())
                    .build();
            menuVo.setMeta(menuMetaVo);

            menuVo.setRedirect("/" + resourceVo.getResourceName());

            List<ResourceVo> childrenList = resources.stream().filter(x -> x.getParentResourceNo().equals(resourceVo.getResourceNo())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(childrenList)) {
                List<MenuVo> childrens = Lists.newArrayList();
                menuVo.setChildren(recursionMenuVo(childrens, childrenList, resources, resourceVo.getResourceName()));
            }
            list.add(menuVo);
        });
        return list;
    }

    /**
     * 递归构建菜单树形结构
     *
     * @param list            需要返回的树形结构集合
     * @param parentResources 构建树形的菜单集合
     * @param resources       所有的资源列表
     * @return
     */
    public List<MenuVo> recursionMenuVo(List<MenuVo> list, List<ResourceVo> parentResources, List<ResourceVo> resources, String parentResourceName) {
        parentResources.forEach(resourceVo -> {
            MenuVo menuVo = new MenuVo();
            menuVo.setName(resourceVo.getResourceName());
            menuVo.setPath(resourceVo.getRequestPath());

            MenuMetaVo menuMetaVo = MenuMetaVo.builder()
                    .icon(resourceVo.getIcon())
                    .title(resourceVo.getResourceName())
                    .build();
            menuVo.setMeta(menuMetaVo);

            menuVo.setRedirect("/" + parentResourceName + "/" + resourceVo.getResourceName());

            List<ResourceVo> childrenList = resources.stream().filter(x -> x.getParentResourceNo().equals(resourceVo.getResourceNo())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(childrenList)) {
                List<MenuVo> childrens = Lists.newArrayList();
                menuVo.setChildren(recursionMenuVo(childrens, childrenList, resources, resourceVo.getResourceName()));
            }
            list.add(menuVo);
        });
        return list;
    }

    /**
     * 查询当前登录人的按钮
     *
     * @return
     */
    @Override
    public List<MenuVo> buttons() {
        Long mgtUserId = UserThreadLocal.getMgtUserId();
        //查询对应角色
        List<RoleVo> roleVoList = roleService.findRoleVoListInUserId(Arrays.asList(mgtUserId));
        List<Long> roleIds = roleVoList.stream().map(RoleVo::getId).collect(Collectors.toList());
        if (CollUtil.isEmpty(roleIds)) {
            throw new BaseException(BasicEnum.USER_ROLE_AND_MENU_EMPTY);
        }
        //全部的菜单，包含了菜单和按钮
        List<ResourceVo> resources = resourceMapper.findButtonVoListInRoleId(roleIds);

        List<MenuVo> list = new ArrayList<>();
        recursionButtonVo(list, resources);
        return list;
    }

    /**
     * 递归按钮
     */
    public List<MenuVo> recursionButtonVo(List<MenuVo> list, List<ResourceVo> resources) {
        for (ResourceVo resource : resources) {
            if (resource.getParentResourceNo().equals(SuperConstant.ROOT_PARENT_ID)) {
                MenuVo menuVo = new MenuVo();
                menuVo.setPath(resource.getRequestPath());
                menuVo.setName(resource.getResourceName());
                menuVo.setChildren(getAllChildrens(resource, resources));
                list.add(menuVo);
            }
        }
        return list;
    }

    /**
     * 递归获取菜单和按钮
     *
     * @param resource
     * @param resources
     * @return
     */
    private List<MenuVo> getAllChildrens(ResourceVo resource, List<ResourceVo> resources) {

        List<MenuVo> childrenList = Lists.newArrayList();
        for (ResourceVo resourceVo : resources) {
            if (resourceVo.getParentResourceNo().equals(resource.getResourceNo())) {
                MenuVo menuVo = new MenuVo();
                menuVo.setPath(resourceVo.getRequestPath());
                menuVo.setName(resourceVo.getResourceName());
                menuVo.setChildren(getAllChildrens(resourceVo, resources));
                childrenList.add(menuVo);
            }
        }

        return childrenList;
    }
}
