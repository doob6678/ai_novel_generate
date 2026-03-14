package cn.feizhu.aimarket.model.dto.user;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户登录请求 结合注册一起了，如果不存在直接注册
 *
 * @author 飞猪
 */
@Data
public class UserLoginRequest implements Serializable {

    /**
     * 用户账户
     */
    private String userAccount;

    /**
     * 用户密码
     */
    private String userPassword;

    @Serial
    private static final long serialVersionUID = 1L;
}
