
package top.continew.admin.schedule.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;

/**
 * 任务执行请求参数
 *
 * @author Charles7c
 * @since 3.6.0
 */
@Data
@Schema(description = "任务执行请求参数")
public class JobTriggerReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Schema(description = "ID", example = "1")
    @NotNull(message = "ID不能为空")
    private Long jobId;

    /**
     * 方法参数
     */
    @Schema(description = "方法参数")
    private String tmpArgsStr;
}
