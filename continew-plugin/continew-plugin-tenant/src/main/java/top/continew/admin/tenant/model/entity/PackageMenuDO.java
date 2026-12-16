
package top.continew.admin.tenant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 套餐和菜单关联实体
 *
 * @author Charles7c
 * @since 4.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("tenant_package_menu")
public class PackageMenuDO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 套餐 ID
     */
    private Long packageId;

    /**
     * 菜单 ID
     */
    private Long menuId;
}
