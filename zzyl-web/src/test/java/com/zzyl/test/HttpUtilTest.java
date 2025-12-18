package com.zzyl.test;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;

public class HttpUtilTest {

    /**
     * 测试GET请求（调用百度）
     */
    @Test
    public void testGet(){
        String result = HttpUtil.get("https://www.baidu.com");
        System.out.println(result); // 打印百度首页的HTML内容
    }

    /**
     * 测试带参数的GET请求（调用本地护理项目分页接口）
     * 注意：需先启动项目（端口9995），确保/nursing_project接口存在
     */
    @Test
    public void testGetByParam(){
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("pageNum", 1);
        paramMap.put("pageSize", 10);
        // 调用本地护理项目分页接口
        String result = HttpUtil.get("http://localhost:9995/nursing_project", paramMap);
        System.out.println(result); // 打印接口返回的分页数据
    }

    /**
     * 测试POST请求（调用本地护理项目新增接口）
     * 注意：需先启动项目，确保/nursing_project的POST接口存在
     */
    @Test
    public void testPost(){
        String url = "http://localhost:9995/nursing_project";
        HashMap<String, Object> paramMap = new HashMap<>();
        paramMap.put("name", "护理项目测试");
        paramMap.put("orderNo", 1);
        paramMap.put("unit", "次");
        paramMap.put("price", 10.00);
        paramMap.put("image", "https://yqy-slwl-oss.oss-cn-hangzhou.aliyuncs.com/ae7cf766-fb7b-49ff-a73c-c86c25f280e1.png");
        paramMap.put("nursingRequirement", "无特殊要求");
        paramMap.put("status", 1);
        // 将参数转为JSON字符串，发送POST请求
        String result = HttpUtil.post(url, JSONUtil.toJsonStr(paramMap));
        System.out.println(result); // 打印新增接口的响应结果
    }
}