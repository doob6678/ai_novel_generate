package cn.feizhu.aimarket.utils;


import lombok.Getter;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 使用Spring默认的RedisTemplate，通过yaml配置实现的
 * 具体方法还是具体写lua脚本去吧
 */
public class RedisUtils {

    @Getter
    private static StringRedisTemplate stringRedisTemplate;

    static {
        stringRedisTemplate = SpringContextUtils.getBean(StringRedisTemplate.class);
    }

}
