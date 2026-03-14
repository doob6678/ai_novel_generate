package cn.feizhu.aimarket.model.dto.ai.outline;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class NovelOverview implements Serializable {
    /**
     * 故事主题
     */
    private String theme;

    /**
     * 核心人物描述
     */
    private String coreCharacters;

    /**
     * 核心场景
     */
    private String coreScenes;

    /**
     * 整体规则体系概述
     */
    private String ruleSystemOverview;

    /**
     * 故事风格定位
     */
    private String styleDescription;

    @Serial
    private static final long serialVersionUID = 1L;

}
