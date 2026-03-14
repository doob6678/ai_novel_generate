package cn.feizhu.aimarket.model.dto.ai.outline;

import lombok.Data;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;


/**
 * 这里加了ToString
 */
@Data
@ToString
public class ChapterOutline implements Serializable {
    /**
     * 章节号
     */
    private Integer chapterNumber;

    /**
     * 章节标题
     */
    private String title;

    /**
     * 情节梗概
     */
    private String plotSummary;

    /**
     * 本章核心规则
     */
    private String coreRule;

    /**
     * 细思极恐的钩子
     */
    private String horrorHook;

    /**
     * 核心氛围类型
     */
    private String atmosphereType;

    /**
     * 关键恐怖细节
     */
    private List<String> keyHorrorDetails;

    /**
     * 预估字数
     */
    private String estimatedWordCount;

    /**
     * 恐怖升级位置
     */
    private String horrorEscalationLevel;

    /**
     * 新规则或线索
     */
    private String newRulesOrClues;

    /**
     * 隐藏伏笔
     */
    private String hiddenForeshadowing;

    @Serial
    private static final long serialVersionUID = 1L;

}
