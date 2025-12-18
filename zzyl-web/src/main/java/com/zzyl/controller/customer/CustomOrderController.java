package com.zzyl.controller.customer;

import com.zzyl.base.PageResponse;
import com.zzyl.base.ResponseResult;
import com.zzyl.service.NursingProjectService;
import com.zzyl.vo.NursingProjectVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客户订单相关控制器（护理项目查询）
 */
@RestController
@RequestMapping("/customer/orders")
public class CustomOrderController {

    @Autowired
    private NursingProjectService nursingProjectService;

    // 分页查询护理项目（匹配Service的getByPage方法）
    @GetMapping("/project/page")
    public ResponseResult<PageResponse<NursingProjectVo>> getByPage(
            // 可选参数：护理项目名称（不传则为null）
            @RequestParam(value = "name", required = false) String name,
            // 可选参数：状态（不传则为null）
            @RequestParam(value = "status", required = false) Integer status,
            // 可选参数：页码，默认值1
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            // 可选参数：页大小，默认值10（注意参数名从pagesize改为pageSize，符合驼峰规范）
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        // 调用Service的getByPage方法，传递对应参数
        PageResponse<NursingProjectVo> pageResult = nursingProjectService.getByPage(name, status, pageNum, pageSize);
        return ResponseResult.success(pageResult);
    }

    // 根据ID查询护理项目（保持不变，匹配Service的getById方法）
    @GetMapping("/project/{id}")
    public ResponseResult<NursingProjectVo> getById(@PathVariable("id") Long id) {
        NursingProjectVo projectVo = nursingProjectService.getById(id);
        return ResponseResult.success(projectVo);
    }
}