package cn.feizhu.aimarket.ai.service;

public interface AiService {

    /**
     * 并行生成多个文本，给出下载的链接
     * @param userMessage 用户消息
     * @param parallelNum 并行数量
     * @return 下载链接
     */
    String generatePages(Long userId,  Long appId, String userMessage, Integer parallelNum);

}
