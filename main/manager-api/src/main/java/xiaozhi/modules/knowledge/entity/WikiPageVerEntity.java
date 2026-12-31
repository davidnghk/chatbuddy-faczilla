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
 * Wiki page version history entity.
 * Primary key is (page_id, version) — composite, so use INSERT ... ON DUPLICATE
 * semantics via the service layer; @TableId here covers page_id for MyBatis-Plus.
 */
@Data
@TableName("cb_wiki_page_ver")
@Schema(description = "Wiki page version")
public class WikiPageVerEntity {

    @TableId(value = "page_id", type = IdType.INPUT)
    @Schema(description = "Page ID")
    private String pageId;

    @TableId(value = "version", type = IdType.INPUT)
    @Schema(description = "Version number")
    private Integer version;

    @Schema(description = "Markdown content")
    private String bodyMd;

    @Schema(description = "Status at this version")
    private String status;

    @Schema(description = "Author user ID")
    private Long authorId;

    @Schema(description = "Summary of changes")
    private String diffSummary;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "Created timestamp")
    private Date createdAt;
}