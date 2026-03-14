package cn.feizhu.aimarket.ai.client;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class SimpleAiChatClientFactoryTest {

    @Resource
    private SimpleAiChatClientFactory simpleAiChatClientFactory;

    @Test
    void test() {
        ChatClient simpleAiChatClient = simpleAiChatClientFactory.createSimpleAiChatClient();
        String content = simpleAiChatClient.prompt()
                .user("afafa")
                .call()
                .content();
        System.out.println(content);
    }

}
