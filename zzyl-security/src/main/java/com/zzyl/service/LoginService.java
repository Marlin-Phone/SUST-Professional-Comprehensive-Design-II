package com.zzyl.service;

import com.zzyl.dto.LoginDto;
import com.zzyl.vo.UserVo;

public interface LoginService {

    /**
     * 用户登录
     * @param loginDto
     * @return
     */
    public UserVo login(LoginDto loginDto);
}
