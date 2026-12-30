package io.github.yanyu.agentbackend;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** 通过真实 Tomcat 连接验证回显接口对外提供的字节和响应头。 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EchoHttpTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    /** 命令行默认发送表单类型，中文、空白、加号和转义字符都要原样返回。 */
    @Test
    void preservesFormBytesAndWhitespace() throws Exception {
        assertEcho(MediaType.APPLICATION_FORM_URLENCODED_VALUE,
                "  你好，Spring！\r\na=1+2&a=%2F  \n".getBytes(StandardCharsets.UTF_8));
    }

    /** 二进制正文中的零字节及无效 UTF-8 字节不会被文本解码替换。 */
    @Test
    void preservesBinaryBytes() throws Exception {
        assertEcho(MediaType.APPLICATION_OCTET_STREAM_VALUE, new byte[] {0, -1, 65, 13, 10});
    }

    /** 文件上传格式也按原始字节回显，保留分隔线和各段头部。 */
    @Test
    void preservesMultipartEnvelope() throws Exception {
        assertEcho("multipart/form-data; boundary=echo",
                "--echo\r\nContent-Disposition: form-data; name=\"note\"\r\n\r\nhello\r\n--echo--\r\n"
                        .getBytes(StandardCharsets.US_ASCII));
    }

    /** 空请求也按同一契约返回 200、空正文和文本响应头。 */
    @Test
    void acceptsEmptyBody() throws Exception {
        assertEcho(MediaType.TEXT_PLAIN_VALUE, new byte[0]);
    }

    /** 发送给真实监听端口，逐字节核对正文，同时检查响应类型与防嗅探头。 */
    private void assertEcho(String contentType, byte[] body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/echo"))
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

        assertEquals(200, response.statusCode());
        assertArrayEquals(body, response.body());
        assertEquals(new MediaType("text", "plain", StandardCharsets.UTF_8),
                MediaType.parseMediaType(response.headers().firstValue("Content-Type").orElseThrow()));
        assertEquals("nosniff", response.headers().firstValue("X-Content-Type-Options").orElseThrow());
    }
}
