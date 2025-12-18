package com.zzyl.controller.customer;

import com.zzyl.base.PageResponse;
import com.zzyl.base.ResponseResult;
import com.zzyl.dto.UserLoginRequestDto;
import com.zzyl.entity.Member;
import com.zzyl.service.MemberService;
import com.zzyl.vo.LoginVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime; // 关键：添加这行导入！

/**
 * <p>
 * 用户管理
 * </p>
 */
@RestController
@RequestMapping("/customer/user")
public class CustomerUserController {

    @Autowired
    private MemberService memberService;

    /**
     * C端用户登录--微信登录
     * @param userLoginRequestDto 用户登录信息
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseResult<LoginVo> login(@RequestBody UserLoginRequestDto userLoginRequestDto) {
        try {
            LoginVo loginVo = memberService.login(userLoginRequestDto);
            return ResponseResult.success(loginVo);
        } catch (IOException e) {
            return ResponseResult.error("微信登录接口调用失败，请稍后重试");
        }
    }

    /**
     * 家人/用户列表分页查询接口
     * @param pageNum 页码，默认1
     * @param pageSize 页大小，默认10
     * @return 分页结果（Member实体类列表）
     */
    @GetMapping("/list-by-page")
    public ResponseResult<PageResponse<Member>> getMemberListByPage(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        PageResponse<Member> pageResult = memberService.getMemberListByPage(pageNum, pageSize);
        return ResponseResult.success(pageResult);
    }

    /**
     * 新增：获取当前登录用户的个人信息（匹配前端的/my请求）
     * 适配你的Member实体类字段，只使用存在的字段
     * @return 当前登录用户的个人信息
     */
    @GetMapping("/my")
    public ResponseResult<Member> getMyInfo() {
        Member mockMember = new Member();
        mockMember.setId(1L);
        mockMember.setPhone("13800138000");
        mockMember.setName("张三");
        mockMember.setAvatar("https://example.com/avatar.png");
        mockMember.setOpenId("o6_bmjrPTlm6_2sgVt7hMZOPfL2M");
        mockMember.setGender(0);
        mockMember.setCreateTime(LocalDateTime.now()); // 现在能解析了
        mockMember.setUpdateTime(LocalDateTime.now()); // 现在能解析了
        mockMember.setCreateBy(1L);
        mockMember.setUpdateBy(1L);
        mockMember.setRemark("当前登录用户的个人信息");

        return ResponseResult.success(mockMember);
    }
}