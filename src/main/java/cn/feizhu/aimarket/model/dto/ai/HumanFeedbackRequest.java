package cn.feizhu.aimarket.model.dto.ai;


import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 作为工作流中判断人类节点是否继续的一个请求
 * TODO 目前只封装一个userMessage 后期可以添加按钮明确表示拒绝或者同意
 */
@Data
public class HumanFeedbackRequest implements Serializable {

    private String userMessage;

    @Serial
    private static final long serialVersionUID = 1L;

}
