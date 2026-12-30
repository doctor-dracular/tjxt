package com.tianji.api.dto.ac;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * AgentCenter 返回的单条历史消息。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDTO {

    /**
     * 消息类型：USER 或 ASSISTANT
     */
    private String type;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 工具调用产生的结构化参数，例如课程信息、预下单信息
     */
    private Map<String, Object> params;
}
