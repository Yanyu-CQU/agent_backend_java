# agent_backend_java
[WIP] personal agent backend java

Java 版个人 Agent 后端。使用 JDK 25、Spring Boot 4.2.1、Spring MVC 和内嵌 Tomcat。当前提供与 Go 版相同的回显接口。

## 本地运行

准备 JDK 25 和 Maven 3.9，从当前项目目录执行：

```sh
mvn verify
java -jar target/agent-backend.jar
```

默认地址是 `127.0.0.1:8081`，可与默认使用 `8080` 的 Go 服务同时运行。设置 `SERVER_ADDRESS` 和 `SERVER_PORT` 可覆盖监听地址和端口。已有多个 JDK 时，用 `mvn -version` 和 `java -version` 确认构建和启动使用的版本。

## POST /echo

```sh
curl -i --data-binary '你好，Spring！' http://127.0.0.1:8081/echo
```

成功响应为 HTTP 200，正文为 `你好，Spring！`。接口逐字节回传请求体，保留空格、换行和空正文。响应包含 `Content-Type: text/plain; charset=utf-8` 和 `X-Content-Type-Options: nosniff`。

## Docker

有 Docker 的机器或 CI 可以直接用项目根目录的 Dockerfile 构建。构建阶段运行测试并打包，运行阶段使用 Temurin 25 JRE。

```sh
docker build -t agent-backend-java:local .
docker run --rm -p 127.0.0.1:8081:8081 agent-backend-java:local
```

容器内监听 `0.0.0.0:8081`，上面的映射只发布到宿主机回环地址。如果宿主机的 `8081` 已被占用，可将映射改成 `127.0.0.1:18081:8081`，然后用 `18081` 访问。
