package cn.feizhu.aimarket.model.dto.ai;

import java.io.Serial;
import java.io.Serializable;


/**
 * 用户生成多篇短文的请求
 */
public class GeneratePagesRequest implements Serializable {

    /**
     * 用户消息
     */
    private String userMessage;

    /**
     * 并行下载数量
     */
    private Integer parallelNum;

    @Serial
    private static final long serialVersionUID = 1L;

    public String getUserMessage() {
        return userMessage;
    }

    public void setUserMessage(String userMessage) {
        this.userMessage = userMessage;
    }

    public Integer getParallelNum() {
        return parallelNum;
    }

    public void setParallelNum(Integer parallelNum) {
        this.parallelNum = parallelNum;
    }
}
