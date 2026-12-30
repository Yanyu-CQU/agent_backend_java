package io.github.yanyu.agentbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Java 版 Agent 后端的 Spring Boot 启动入口。 */
@SpringBootApplication
public class AgentBackendApplication {

    /** 加载应用配置并启动内嵌 Tomcat。 */
    public static void main(String[] args) {
        SpringApplication.run(AgentBackendApplication.class, args);
    }
}
