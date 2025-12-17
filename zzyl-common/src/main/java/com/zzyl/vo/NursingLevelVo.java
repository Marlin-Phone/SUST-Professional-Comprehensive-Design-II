package com.zzyl.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NursingLevelVo {
    private Long id;
    private String name;
    private Long planId; // lplan_id
    private String planName; // optional, may be joined from plan table
    private BigDecimal fee;
    private Integer status;
    private String description;
    private Date createTime;
    private Long createBy;
    private Long updateBy;
    private String remark;
    private Date updateTime;
    // optional display field
    private String creator;
}

