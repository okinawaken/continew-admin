
package top.continew.admin.schedule.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 任务调度常量
 *
 * @author KAI
 * @since 3.2.0
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class JobConstants {

    /**
     * 请求头：命名空间 ID
     */
    public static final String NAMESPACE_ID_HEADER = "SNAIL-JOB-NAMESPACE-ID";

    /**
     * 请求头：认证令牌
     */
    public static final String AUTH_TOKEN_HEADER = "Snail-Job-Auth";

}
