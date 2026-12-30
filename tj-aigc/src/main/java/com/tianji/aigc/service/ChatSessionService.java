package com.tianji.aigc.service;


import com.tianji.aigc.vo.ChatMessageVO;
import com.tianji.aigc.vo.HistorySessionVO;
import com.tianji.aigc.vo.SessionVO;

import java.util.List;
import java.util.Map;

public interface ChatSessionService {

    /**
     * 创建会话session
     *
     * @param num 热门问题的数量
     * @return 会话信息
     */
    SessionVO createSession(Integer num);

    /**
     * 获取热门问题示例
     *
     * @param num 返回的示例数量
     * @return 热门问题列表
     */
    List<SessionVO.Example> hotExamples(Integer num);

    /**
     * 查询会话详情
     *
     * @param sessionId 会话id
     * @return 按时间顺序排列的聊天消息
     */
    List<ChatMessageVO> querySessionDetail(String sessionId);

    /**
     * 查询当前用户的最近历史会话
     *
     * @return 按时间分组的历史会话，组内按更新时间倒序
     */
    Map<String, List<HistorySessionVO>> queryHistorySession();

    /**
     * 更新当前用户的历史会话标题
     *
     * @param sessionId 会话id
     * @param title     新标题
     */
    void updateHistorySession(String sessionId, String title);

    /**
     * 删除当前用户的历史会话
     *
     * @param sessionId 会话id
     */
    void deleteHistorySession(String sessionId);
}
