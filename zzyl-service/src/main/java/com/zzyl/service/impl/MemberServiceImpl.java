package com.zzyl.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.zzyl.base.PageResponse;
import com.zzyl.constant.Constants;
import com.zzyl.dto.UserLoginRequestDto;
import com.zzyl.entity.Member;
import com.zzyl.mapper.MemberMapper;
import com.zzyl.properties.JwtTokenManagerProperties;
import com.zzyl.service.MemberService;
import com.zzyl.service.WechatService;
import com.zzyl.utils.JwtUtil;
import com.zzyl.utils.ObjectUtil;
import com.zzyl.utils.StringUtils;
import com.zzyl.vo.LoginVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author sjqn
 */
@Service
public class MemberServiceImpl implements MemberService {

    private static final Logger logger = LoggerFactory.getLogger(MemberServiceImpl.class);

    // 构造器注入
    private final WechatService wechatService;
    private final MemberMapper memberMapper;
    private final JwtTokenManagerProperties jwtTokenManagerProperties;

    @Autowired
    public MemberServiceImpl(WechatService wechatService, MemberMapper memberMapper, JwtTokenManagerProperties jwtTokenManagerProperties) {
        this.wechatService = wechatService;
        this.memberMapper = memberMapper;
        this.jwtTokenManagerProperties = jwtTokenManagerProperties;
    }

    // 默认昵称前缀列表
    static List<String> DEFAULT_NICKNAME_PREFIX = Lists.newArrayList(
            "生活更美好",
            "大吉大利",
            "日富一日",
            "好柿开花",
            "柿柿如意",
            "一椰暴富",
            "大柚所为",
            "杨梅吐气",
            "天生荔技"
    );


    @Override
    public LoginVo login(UserLoginRequestDto userLoginRequestDto) throws IOException {
        // 1. 调用微信接口，根据code获取openid
        String openId = wechatService.getOpenid(userLoginRequestDto.getCode());

        // 2. 根据openId查询用户
        Member member = memberMapper.getByOpenId(openId);

        // 3. 若用户不存在，则新建
        if (ObjectUtil.isEmpty(member)) {
            member = new Member();
            member.setOpenId(openId);
        }

        // 4. 调用微信接口获取用户绑定的手机号（如果前端提供phoneCode）
        String phone = null;
        if (userLoginRequestDto != null && StringUtils.isNotBlank(userLoginRequestDto.getPhoneCode())) {
            try {
                phone = wechatService.getPhone(userLoginRequestDto.getPhoneCode());
            } catch (RuntimeException ex) {
                // 不让整个登录失败，仅记录警告；前端未传或 code 无效时可继续使用无手机号的用户
                logger.warn("获取手机号失败，继续登录流程。原因: {}", ex.getMessage());
            }
        } else {
            logger.info("phoneCode 未提供，跳过获取手机号步骤。");
        }

        // 5. 保存或更新用户信息（phone 可能为 null）
        saveOrUpdate(member, phone);

        // 6. 生成JWT Token并构造返回结果
        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.JWT_USERID, member.getId());
        claims.put(Constants.JWT_USERNAME, member.getName());

        String token = JwtUtil.createJWT(
                jwtTokenManagerProperties.getBase64EncodedSecretKey(),
                jwtTokenManagerProperties.getTtl(),
                claims
        );

        LoginVo loginVo = new LoginVo();
        loginVo.setToken(token);
        loginVo.setNickName(member.getName());
        // 标注手机号是否存在（可选字段，前端可用来提示）
        // loginVo.setPhonePresent(phone != null);
        return loginVo;
    }

    @Override
    public PageResponse<Member> getMemberListByPage(Integer pageNum, Integer pageSize) {
        // 1. 开启PageHelper分页（会自动拦截后续的MyBatis查询语句）
        PageHelper.startPage(pageNum, pageSize);
        // 2. 调用Mapper查询会员列表（MemberMapper中已声明selectMemberList方法）
        List<Member> memberList = memberMapper.selectMemberList();
        // 3. 封装PageInfo（获取分页的完整信息）
        PageInfo<Member> pageInfo = new PageInfo<>(memberList);
        // 4. 转换为PageResponse（适配项目的分页返回对象，修复字段名和类型不匹配问题）
        PageResponse<Member> pageResponse = new PageResponse<>();
        pageResponse.setTotal(pageInfo.getTotal()); // 总记录数（字段匹配，类型为Long）
        pageResponse.setRecords(pageInfo.getList()); // 数据列表（替换原错误的setList → setRecords）
        pageResponse.setPage(pageInfo.getPageNum()); // 页码（替换原错误的setPageNum → setPage）
        pageResponse.setPageSize(pageInfo.getPageSize()); // 页大小（字段匹配，类型为Integer）
        // ========== 核心修改：将int类型的pages转换为Long类型 ==========
        pageResponse.setPages(Long.valueOf(pageInfo.getPages())); // 方式1：推荐，使用Long.valueOf()
        // 或者使用方式2：强制类型转换（简洁）
        // pageResponse.setPages((long) pageInfo.getPages());
        // 5. 返回分页结果
        return pageResponse;
    }

    private void saveOrUpdate(Member member, String phone) {
        // 1. 若手机号有变化且非空，更新手机号
        if (phone != null) {
            if (member.getPhone() == null || !phone.equals(member.getPhone())) {
                member.setPhone(phone);
            }
        }

        // 2. 若用户已存在（有ID），执行更新
        if (ObjectUtil.isNotEmpty(member.getId())) {
            memberMapper.updateById(member);
            return;
        }

        // 3. 若用户不存在，生成昵称并执行新增
        String phoneSuffix;
        if (phone != null && StringUtils.length(phone) >= 4) {
            phoneSuffix = StringUtils.substring(phone, StringUtils.length(phone) - 4);
        } else {
            // 不可用手机号时使用随机4位数作为后缀，避免使用null导致异常
            int rand = (int) (Math.random() * 9000) + 1000;
            phoneSuffix = String.valueOf(rand);
        }
        String nickName = DEFAULT_NICKNAME_PREFIX.get((int) (Math.random() * DEFAULT_NICKNAME_PREFIX.size()))
                + phoneSuffix;
        member.setName(nickName);

        // 保证数据库非空约束：如果 phone 为 null，插入时用空字符串代替
        if (phone == null) {
            member.setPhone("");
        }
        memberMapper.insert(member);
    }
}