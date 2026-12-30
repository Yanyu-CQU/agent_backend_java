package io.github.yanyu.agentbackend.echo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** 提供与 Go 版约定相同的 HTTP 回显接口。 */
@RestController
class EchoController {

    private static final Logger LOG = LoggerFactory.getLogger(EchoController.class);
    private static final String CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";
    private static final String NO_SNIFF = "nosniff";

    /** 将原始请求流直接写入响应，保留空正文、二进制和表单的原始表示。 */
    @PostMapping("/echo")
    void echo(InputStream body, HttpServletResponse response) throws IOException {
        response.setContentType(MediaType.TEXT_PLAIN_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(CONTENT_TYPE_OPTIONS, NO_SNIFF);
        try {
            long bytes = body.transferTo(response.getOutputStream());
            // 只记录回显字节数，避免把调用方提交的正文写入日志。
            LOG.info("POST /echo bytes={}", bytes);
        } catch (IOException exception) {
            // 传输可能已经写出部分响应，让容器结束本次请求。
            LOG.error("POST /echo 读写中断", exception);
            throw exception;
        }
    }
}
