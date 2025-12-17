package com.zzyl.controller;

import com.zzyl.base.PageResponse;
import com.zzyl.base.ResponseResult;
import com.zzyl.service.NursingLevelService;
import com.zzyl.vo.NursingLevelVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/nursingLevel")
public class NursingLevelController {

    @Autowired
    private NursingLevelService nursingLevelService;

    @GetMapping("/listAll")
    public ResponseResult<List<NursingLevelVo>> listAll() {
        List<NursingLevelVo> list = nursingLevelService.listAll();
        return ResponseResult.<List<NursingLevelVo>>success(list);
    }

    @PostMapping("/insert")
    public ResponseResult<Integer> insert(@RequestBody NursingLevelVo vo) {
        int r = nursingLevelService.create(vo);
        return ResponseResult.<Integer>success(r);
    }

    @GetMapping("/listByPage")
    public ResponseResult<PageResponse<NursingLevelVo>> listByPage(
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        PageResponse<NursingLevelVo> page = nursingLevelService.listByPage(pageNum, pageSize, name, status);
        return ResponseResult.<PageResponse<NursingLevelVo>>success(page);
    }

    @GetMapping("/{id}")
    public ResponseResult<NursingLevelVo> getById(@PathVariable Long id) {
        NursingLevelVo vo = nursingLevelService.getById(id);
        return ResponseResult.<NursingLevelVo>success(vo);
    }

    @PutMapping("/update")
    public ResponseResult<Integer> update(@RequestBody NursingLevelVo vo) {
        int r = nursingLevelService.update(vo);
        return ResponseResult.<Integer>success(r);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseResult<Integer> delete(@PathVariable Long id) {
        int r = nursingLevelService.deleteById(id);
        return ResponseResult.<Integer>success(r);
    }

    @PutMapping("/{id}/status/{status}")
    public ResponseResult<Integer> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        int r = nursingLevelService.updateStatus(id, status);
        return ResponseResult.<Integer>success(r);
    }
}
