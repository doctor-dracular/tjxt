package com.tianji.api.client.ac;

import com.tianji.api.dto.ac.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(contextId = "agentCenter", value = "agent-center-gateway", path = "/acs")
public interface AgentCenterClient {

    String AUTHORIZATION_HEADER = "Authorization";

    /**
     * 认证接口（生成token）
     *
     * @param authRequestDTO 请求参数，包含app_key和app_secret
     * @return 认证结果，包含token
     */
    @PostMapping("/auth/token")
    AuthDTO auth(@RequestBody AuthRequestDTO authRequestDTO);

    /**
     * 创建会话
     *
     * @param num     会话数量
     * @param agentId 代理id
     * @param userId  用户id
     * @param token   认证token
     * @return 会话结果
     */
    @PostMapping("/session")
    SessionDTO createSession(@RequestParam("n") int num,
                             @RequestParam("agent_id") Long agentId,
                             @RequestParam("user_id") Long userId,
                             @RequestHeader(AUTHORIZATION_HEADER) String token);

}