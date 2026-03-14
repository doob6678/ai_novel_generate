package cn.feizhu.aimarket.tools;

import cn.feizhu.aimarket.model.enums.FileDirBizEnums;
import cn.hutool.core.date.DateUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class MinioUtilsTest {

    @Resource
    private MinioUtils minioUtils;

    @Test
    void test() {
        String defaultBucketName = minioUtils.getDefaultBucketName();
        String nowRaw = DateUtil.now();
        String now = generateDateNow(nowRaw);
        System.out.println(now);
    }

    private String generateDateNow(String now) {
        char[] charArray = now.toCharArray();
        StringBuilder sb = new StringBuilder();
        for (char c : charArray) {
            if(c == ' ' || c == ':' || c == '-') {
                continue;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

}
