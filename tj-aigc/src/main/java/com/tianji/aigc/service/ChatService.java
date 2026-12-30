package com.tianji.aigc.service;

import com.tianji.aigc.vo.ChatEventVO;
import reactor.core.publisher.Flux;

public interface ChatService {

    String AUTHORIZATION_HEADER = "Authorization";

    /**
     * 聊天
     *
     * @param question  问题
     * @param sessionId 会话id
     * @return 回答内容
     */
    Flux<ChatEventVO> chat(String question, String sessionId);

    /**
     * 停止指定会话的流式生成
     *
     * @param sessionId 会话id
     */
    void stop(String sessionId);

    /**
     * 文本对话
     *
     * @param question 问题
     * @return 回答
     */
    String chatText(String question);
}
