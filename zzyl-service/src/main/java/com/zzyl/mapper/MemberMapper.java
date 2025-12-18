package com.zzyl.mapper;

import com.zzyl.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 会员Mapper接口（MyBatis数据访问层）
 */
@Mapper // 标识为MyBatis Mapper接口
public interface MemberMapper {
    /**
     * 新增会员
     * @param member 会员实体
     * @return 影响行数
     */
    int insert(Member member);

    /**
     * 根据ID删除会员
     * @param id 会员ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 根据ID修改会员（非空字段更新）
     * @param member 会员实体（含ID）
     * @return 影响行数
     */
    int updateById(Member member);

    /**
     * 根据ID查询会员
     * @param id 会员ID
     * @return 会员实体
     */
    Member selectById(Long id);

    /**
     * 条件查询会员列表（支持手机号/名称模糊查询）
     * @param member 查询条件（phone/name）
     * @return 会员列表
     */
    List<Member> selectList(Member member);

    // ========== 新增：根据openId查询会员（关键缺失方法） ==========
    Member getByOpenId(String openId);

    // ========== 新增：查询所有会员列表（适配Service层的分页查询方法） ==========
    List<Member> selectMemberList();
}