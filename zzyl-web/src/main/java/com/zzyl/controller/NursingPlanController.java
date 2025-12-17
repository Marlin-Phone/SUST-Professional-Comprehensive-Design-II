package com.zzyl.controller;

import com.zzyl.base.PageResponse;
import com.zzyl.base.ResponseResult;
import com.zzyl.dto.NursingPlanDto;
import com.zzyl.service.NursingPlanService;
import com.zzyl.vo.NursingPlanVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/nursing")
public class NursingPlanController {

    @Autowired
    private NursingPlanService nursingPlanService;


    @GetMapping("/plan/search")
    public ResponseResult<PageResponse<NursingPlanVo>> searchNursingPlan(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        PageResponse<NursingPlanVo> planVoPageResponse = nursingPlanService.listByPage(name, status, pageNum, pageSize);
        return ResponseResult.success(planVoPageResponse);
    }

    @PostMapping("/plan")
    public ResponseResult addNursingPlan(@RequestBody NursingPlanDto dto) {
        nursingPlanService.add(dto);
        return ResponseResult.success();
    }

    @GetMapping("/plan/{id}")
    public ResponseResult<NursingPlanVo> getNursingPlanById(@PathVariable Long id) {
        return ResponseResult.success(nursingPlanService.getById(id));
    }

    @PutMapping("/plan")
    public ResponseResult updateNursingPlan(@RequestBody NursingPlanDto dto) {
        nursingPlanService.update(dto);
        return ResponseResult.success();
    }

    @DeleteMapping("/plan/{id}")
    public ResponseResult deleteNursingPlan(@PathVariable Long id) {
        nursingPlanService.deleteById(id);
        return ResponseResult.success();
    }

    @PutMapping("/{id}/status/{status}")
    public ResponseResult enableOrDisable(@PathVariable Long id,@PathVariable Integer status) {
        nursingPlanService.enableOrDisable(id, status);
        return ResponseResult.success();
    }

    @GetMapping("/plan")
    public ResponseResult<List<NursingPlanVo>> getAllNursingPlan() {
        return ResponseResult.success(nursingPlanService.getAllNursingPlan());
    }
}