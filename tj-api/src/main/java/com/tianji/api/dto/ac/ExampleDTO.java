package com.tianji.api.dto.ac;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AgentCenter 返回的热门问题/欢迎页示例。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExampleDTO {

    /**
     * 示例标题
     */
    private String title;

    /**
     * 示例问题描述
     */
    private String describe;
}
