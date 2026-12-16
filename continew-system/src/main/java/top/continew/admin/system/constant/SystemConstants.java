
package top.continew.admin.system.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 系统管理相关常量
 *
 * @author Charles7c
 * @since 4.0.0
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SystemConstants {

    /**
     * 超级管理员角色 ID（内置且仅有一位超级管理员用户）
     */
    public static final Long SUPER_ADMIN_ROLE_ID = 1L;

    /**
     * 全部权限标识
     */
    public static final String ALL_PERMISSION = "*:*:*";

}
