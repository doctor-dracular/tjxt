package com.tianji.api.dto.ac;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AgentCenter 返回的历史会话摘要。
 * <p>
 * AgentCenter 的 python 端点使用 snake_case，并且时间采用 ISO-8601 格式，
 * 这里通过 Jackson 注解完成反序列化，对外再由业务层转换为文档约定的格式。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistorySessionDTO {

    @JsonProperty("session_id")
    private String sessionId;

    private String title;

    @JsonProperty("update_time")
    private String updateTime;
}
