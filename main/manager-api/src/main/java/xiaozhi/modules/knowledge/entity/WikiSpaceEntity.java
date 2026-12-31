package xiaozhi.modules.knowledge.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Wiki space entity
 */
@Data
@TableName("cb_wiki_space")
@Schema(description = "Wiki space")
public class WikiSpaceEntity {

    @TableId(type = IdType.ASSIGN_UUID)
    @Schema(description = "Space ID")
    private String id;

    @Schema(description = "Space name")
    private String name;

    @Schema(description = "Space description")
    private String description;

    @Schema(description = "Organization ID")
    private String orgId;

    @Schema(description = "Default language")
    private String lang;

    @Schema(description = "Status: active/archived")
    private String status;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "Created timestamp")
    private Date createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "Updated timestamp")
    private Date updatedAt;
}