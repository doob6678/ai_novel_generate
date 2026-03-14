package cn.feizhu.aimarket.model.dto.ai.outline;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class NovelOutlineResponse implements Serializable {

    /**
     * 文章总览信息
     */
    private NovelOverview overview;

    /**
     * 总章数
     */
    private Integer totalChapters;

    /**
     * 详细章节大纲（从第一章开始）
     */
    private List<ChapterOutline> chapters;

    @Serial
    private static final long serialVersionUID = 1L;

}


