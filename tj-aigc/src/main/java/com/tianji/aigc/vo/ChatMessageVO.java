package com.tianji.aigc.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 历史会话中的一条消息。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageVO {

    /**
     * 消息类型：USER 或 ASSISTANT
     */
    private String type;

    /**
     * 消息文本内容
     */
    private String content;

    /**
     * 工具调用参数，例如课程详情、预下单信息。
     * 普通聊天消息没有参数，不输出该字段。
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params;
}
