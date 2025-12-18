package com.zzyl.entity;

import lombok.Data;
import java.time.LocalDateTime; // 关键：添加这行导入！

/**
 * 会员实体类（对应member表）
 */
@Data // Lombok注解，自动生成getter/setter/toString等方法
public class Member {
    /** 主键ID */
    private Long id;
    /** 手机号 */
    private String phone;
    /** 名称 */
    private String name;
    /** 头像 */
    private String avatar;
    /** openID */
    private String openId;
    /** 性别（0:男，1:女） */
    private Integer gender;
    /** 创建时间 */
    private LocalDateTime createTime; // 现在能解析了
    /** 更新时间 */
    private LocalDateTime updateTime; // 现在能解析了
    /** 创建人ID */
    private Long createBy;
    /** 更新人ID */
    private Long updateBy;
    /** 备注 */
    private String remark;
}