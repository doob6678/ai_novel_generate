package cn.feizhu.aimarket;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("cn.feizhu.aimarket.mapper")
public class AiMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiMarketApplication.class, args);
    }

}
