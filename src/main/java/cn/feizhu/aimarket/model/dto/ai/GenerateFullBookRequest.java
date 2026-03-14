package cn.feizhu.aimarket.model.dto.ai;


import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 作为使用工作流生成完整的Book的请求
 * TODO 目前只封装一个userMessage
 */
@Data
public class GenerateFullBookRequest implements Serializable {

    private String userMessage;

    @Serial
    private static final long serialVersionUID = 1L;

}
