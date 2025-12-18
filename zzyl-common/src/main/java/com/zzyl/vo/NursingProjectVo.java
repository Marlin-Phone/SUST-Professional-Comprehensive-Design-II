package com.zzyl.vo;

import com.zzyl.base.BaseVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 护理项目视图对象
 */
@Data
public class NursingProjectVo extends BaseVo {

    /**
     * 护理名称
     */
    private String name;

    /**
     * 排序
     */
    private Integer orderNo;

    /**
     * 单位
     */
    private String unit;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 图片路径
     */
    private String image;

    /**
     * 护理要求
     */
    private String nursingRequirement;

    /**
     * 护理项目绑到计划的个数
     */
    private Integer count;
}