package com.tianji.aigc.agent;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Slf4j
@Builder
@Data
public class AgentParams implements Serializable {

    // 会话id
    private  String sessionId;

    // 请求id
    private  String requestId;

    // 用户id
    private Long userId;

    private String conversationId;

    // 原始问题
    private String question;
}