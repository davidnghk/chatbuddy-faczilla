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
 * Wiki page entity with versioning and approval workflow.
 */
@Data
@TableName("cb_wiki_page")
@Schema(description = "Wiki page")
public class WikiPageEntity {

    @TableId(type = IdType.ASSIGN_UUID)
    @Schema(description = "Page ID")
    private String id;

    @Schema(description = "Space ID")
    private String spaceId;

    @Schema(description = "URL slug")
    private String slug;

    @Schema(description = "Page title")
    private String title;

    @Schema(description = "Markdown content (current version)")
    private String bodyMd;

    @Schema(description = "Tags array (JSON)")
    private String tags;

    @Schema(description = "Audience: roles, phases, languages (JSON)")
    private String audience;

    @Schema(description = "Approval status: draft/in_review/approved/retired")
    private String status;

    @Schema(description = "Current version number")
    private Integer currentVersion;

    @Schema(description = "Effective date")
    private Date effectiveFrom;

    @Schema(description = "Review due date")
    private Date reviewDueAt;

    @Schema(description = "Owner user ID")
    private Long ownerId;

    @Schema(description = "Approved by user ID")
    private Long approvedBy;

    @Schema(description = "Approved timestamp")
    private Date approvedAt;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "Created timestamp")
    private Date createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "Updated timestamp")
    private Date updatedAt;
}