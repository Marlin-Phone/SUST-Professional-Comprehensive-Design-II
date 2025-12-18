package com.zzyl.service;

import com.zzyl.base.PageResponse;
import com.zzyl.dto.UserLoginRequestDto;
import com.zzyl.entity.Member; // 导入Member实体类
import com.zzyl.vo.LoginVo;

import java.io.IOException;

/**
 * @author sjqn
 */
public interface MemberService {

    /**
     * 小程序端登录
     * @param userLoginRequestDto 登录请求参数
     * @return 登录结果VO
     * @throws IOException 微信接口调用可能抛出的IO异常
     */
    LoginVo login(UserLoginRequestDto userLoginRequestDto) throws IOException;

    /**
     * 新增：会员/家人列表分页查询
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 分页结果（直接返回Member实体类列表）
     */
    PageResponse<Member> getMemberListByPage(Integer pageNum, Integer pageSize);
}