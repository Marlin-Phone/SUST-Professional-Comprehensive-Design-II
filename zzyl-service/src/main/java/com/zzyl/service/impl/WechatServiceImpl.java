package com.zzyl.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.zzyl.exception.BaseException;
import com.zzyl.service.WechatService;
import com.zzyl.utils.ObjectUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author sjqn
 */
@Service
public class WechatServiceImpl implements WechatService {

    private static final Logger logger = LoggerFactory.getLogger(WechatServiceImpl.class);

    // 登录接口地址
    private static final String REQUEST_URL = "https://api.weixin.qq.com/sns/jscode2session?grant_type=authorization_code";
    // 获取token接口地址
    private static final String TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential";
    // 获取手机号接口地址
    private static final String PHONE_REQUEST_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=";

    // 从配置文件注入小程序AppID
    @Value("${zzyl.wechat.appId}")
    private String appId;
    // 从配置文件注入小程序AppSecret
    @Value("${zzyl.wechat.appSecret}")
    private String secret;


    /**
     * 获取openid
     * @param code 登录凭证
     * @return openid
     * @throws IOException
     */
    @Override
    public String getOpenid(String code) {
        // log injected config (mask secret)
        logger.info("Wechat getOpenid called - appId={}, secretMask={}", appId, maskSecret(secret));

        // 封装参数
        Map<String, Object> requestUrlParam = getAppConfig();
        requestUrlParam.put("js_code", code);

        // 调用微信登录接口
        String result = HttpUtil.get(REQUEST_URL, requestUrlParam);
        logger.info("wechat jscode2session response: {}", result);
        JSONObject jsonObject = JSONUtil.parseObj(result);

        // 若code错误，抛出异常并携带原始响应
        Integer errcode = jsonObject.getInt("errcode");
        if (errcode != null && errcode != 0) {
            throw new RuntimeException("微信 jscode2session 错误: errcode=" + errcode + ", errmsg=" + jsonObject.getStr("errmsg") + ", response=" + result);
        }

        return jsonObject.getStr("openid");
    }


    /**
     * 封装公共参数（appId、secret）
     * @return 参数Map
     */
    private Map<String, Object> getAppConfig() {
        Map<String, Object> requestUrlParam = new HashMap<>();
        requestUrlParam.put("appid", appId);
        requestUrlParam.put("secret", secret);
        return requestUrlParam;
    }


    /**
     * 获取手机号
     * @param code 手机号凭证
     * @return 用户手机号
     * @throws IOException
     */
    @Override
    public String getPhone(String code) {
        logger.info("Wechat getPhone called - appId={}, secretMask={}, phoneCode={}", appId, maskSecret(secret), code);

        // 获取access_token
        String token = getToken();
        // 拼接请求路径
        String url = PHONE_REQUEST_URL + token;

        // 构造请求参数
        Map<String, Object> param = new HashMap<>();
        param.put("code", code);

        // 调用微信获取手机号接口
        String result = HttpUtil.post(url, JSONUtil.toJsonStr(param));
        logger.info("wechat getuserphonenumber response: {}", result);
        JSONObject jsonObject = JSONUtil.parseObj(result);

        // 若code错误，抛出异常并携带原始响应
        Integer errcode = jsonObject.getInt("errcode");
        if (errcode != null && errcode != 0) {
            throw new RuntimeException("微信 getuserphonenumber 错误: errcode=" + errcode + ", errmsg=" + jsonObject.getStr("errmsg") + ", response=" + result);
        }

        return jsonObject.getJSONObject("phone_info").getStr("phoneNumber");
    }


    /**
     * 获取微信接口的access_token
     * @return access_token
     */
    public String getToken() {
        logger.info("Wechat getToken called - appId={}, secretMask={}", appId, maskSecret(secret));

        Map<String, Object> requestUrlParam = getAppConfig();

        // 调用获取token接口
        String result = HttpUtil.get(TOKEN_URL, requestUrlParam);
        logger.info("wechat token response: {}", result);
        JSONObject jsonObject = JSONUtil.parseObj(result);

        // 若请求失败，抛出异常并携带原始响应
        Integer errcode = jsonObject.getInt("errcode");
        if (errcode != null && errcode != 0) {
            throw new RuntimeException("微信获取access_token失败: errcode=" + errcode + ", errmsg=" + jsonObject.getStr("errmsg") + ", response=" + result);
        }

        return jsonObject.getStr("access_token");
    }

    /**
     * 掩码 secret，最多显示末4位
     */
    private String maskSecret(String s) {
        if (s == null) return null;
        if (s.length() <= 4) return "****";
        return "****" + s.substring(s.length() - 4);
    }
}