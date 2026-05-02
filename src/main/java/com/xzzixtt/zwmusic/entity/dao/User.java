package com.xzzixtt.zwmusic.entity.dao;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体类 - 对应数据库 user 表
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("user") // 对应表名
public class User {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    private String nickname;
    /**
     * QQ号（decimal 15,0 → 用 BigDecimal 接收）
     */
    private String qq;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 最后登录时间（timestamp → LocalDateTime）
     */
    private Long lastLogin;

    /**
     * 注册时间（timestamp → LocalDateTime）
     */
    private Long registerTime;

    /**
     * 逻辑删除（bit(1) → 布尔类型，显式指定字段名）
     */
    @TableField("is_delete")
    private Boolean isDelete;
}