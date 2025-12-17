package com.zzyl.controller;

import com.zzyl.base.PageResponse;
import com.zzyl.base.ResponseResult;
import com.zzyl.dto.CheckInApplyDto;
import com.zzyl.service.CheckInService;
import com.zzyl.vo.CheckInDetailVo;
import com.zzyl.vo.CheckInPageQueryVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/check-in")
public class CheckInController {

    @Autowired
    private CheckInService checkInService;


    @GetMapping("/pageQuery")
    public ResponseResult<PageResponse<CheckInPageQueryVo>> pageQuery(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "elderName", required = false) String elderName,
            @RequestParam(value = "idCardNo", required = false) String idCardNo
    ) {
        PageResponse<CheckInPageQueryVo> response = checkInService.pageQuery(pageNum, pageSize, elderName, idCardNo);
        return ResponseResult.success(response);
    }

    @PostMapping("/apply")
    public ResponseResult apply(@RequestBody CheckInApplyDto dto){
        checkInService.apply(dto);
        return ResponseResult.success();
    }

    @GetMapping("/detail/{id}")
    public ResponseResult<CheckInDetailVo> detail(@PathVariable Long id) {
        return ResponseResult.success(checkInService.detail(id));
    }
}