package com.tianji.aigc.service.impl;

import cn.hutool.json.JSONUtil;
import com.tianji.aigc.constant.Constant;
import com.tianji.aigc.service.AuthService;
import com.tianji.aigc.service.ChatService;
import com.tianji.aigc.vo.ChatEventVO;
import com.tianji.common.utils.TokenContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    /** WebClient 构建器，用于创建 reactive HTTP 客户端 */
    private final WebClient.Builder webClientBuilder;

    /** AuthService，用于获取访问 AgentCenter 的有效 token */
    private final AuthService authService;

    /** 调用网关的地址，通过配置文件注入 */
    @Value("${ac.gateway-url}")
    private String gatewayUrl;

    /**
     * 执行 AI 对话请求（流式 SSE 返回）
     *
     * @param question   用户输入的问题
     * @param sessionId  会话 ID
     * @return 以 Flux 返回的 SSE 消息流，每条消息均转换为 ChatEventVO
     */
    @Override
    public Flux<ChatEventVO> chat(String question, String sessionId) {

        // 构造请求体，包含用户问题、会话、用户 token、以及 agentId
        var requestBody = Map.of(
                "question", question,
                "sessionId", sessionId,
                "userToken", TokenContext.getToken(),
                "agentId", Constant.AGENT_ID
        );

        return webClientBuilder
                .baseUrl(this.gatewayUrl) // 设置网关地址，通过 Nacos 自动服务发现
                .build()
                .post()
                .uri("/acs/chat") // 发送到网关对应的 AI 聊天接口
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM) // 期望 SSE（流式返回）
                .bodyValue(requestBody) // 设置请求内容
                // 附加访问 AgentCenter 的 token（从 Redis 取）
                .header(AUTHORIZATION_HEADER, authService.getToken())
                .retrieve()
                // 以 Flux<String> 形式接收 SSE 消息
                //.bodyToFlux(String.class)
                .bodyToFlux(ChatEventVO.class);
                // 上面String的话需要将每条 SSE 文本消息反序列化为 ChatEventVO
                //.map(event -> JSONUtil.toBean(event, ChatEventVO.class));
    }
}