package com.tianji.aigc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.tianji.aigc.constant.Constant;
import com.tianji.aigc.service.AuthService;
import com.tianji.aigc.service.ChatSessionService;
import com.tianji.aigc.vo.ChatMessageVO;
import com.tianji.aigc.vo.HistorySessionVO;
import com.tianji.aigc.vo.SessionVO;
import com.tianji.api.client.ac.AgentCenterClient;
import com.tianji.api.dto.ac.ChatMessageDTO;
import com.tianji.api.dto.ac.ExampleDTO;
import com.tianji.api.dto.ac.HistorySessionDTO;
import com.tianji.common.exceptions.BadRequestException;
import com.tianji.common.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl implements ChatSessionService {

    private static final int DEFAULT_EXAMPLE_COUNT = 3;
    private static final DateTimeFormatter HISTORY_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    /**
     * 与 AgentCenter 的分组顺序保持一致：由远及近。
     */
    private static final List<String> HISTORY_GROUP_ORDER = List.of("1年以上", "最近1年", "最近30天", "当天");

    /** AgentCenter 平台的 Feign 客户端，用于远程调用 */
    private final AgentCenterClient agentCenterClient;

    /** AuthService 用于获取有效 token（带缓存逻辑） */
    private final AuthService authService;

    /**
     * 创建新的对话 session
     *
     * @param num 对话轮数或会话数量（由业务决定）
     * @return 创建完成的 SessionVO 信息
     */
    @Override
    public SessionVO createSession(Integer num) {

        // 1. 获取访问 AgentCenter 的 token（自动从 Redis 缓存获取）
        var token = this.authService.getToken();

        // 2. 获取当前登录用户 ID
        var userId = UserContext.getUser();

        // 3. 调用 AgentCenter 平台创建 session
        //    参数：会话数量、Agent ID、用户 ID、token
        var sessionDTO = this.agentCenterClient.createSession(
                num,
                Constant.AGENT_ID,
                userId,
                token
        );

        // 4. 将远程返回的 SessionDTO 转为 SessionVO 返回给前端
        return BeanUtil.toBean(sessionDTO, SessionVO.class);
    }

    @Override
    public List<SessionVO.Example> hotExamples(Integer num) {
        int count = num == null ? DEFAULT_EXAMPLE_COUNT : num;
        if (count < 0) {
            throw new BadRequestException("热门问题数量不能小于0");
        }

        var token = this.authService.getToken();
        var examples = this.agentCenterClient.hotExamples(count, Constant.AGENT_ID, token);
        if (examples == null || examples.isEmpty()) {
            return List.of();
        }

        List<SessionVO.Example> result = new ArrayList<>(examples.size());
        for (ExampleDTO example : examples) {
            result.add(SessionVO.Example.builder()
                    .title(example.getTitle())
                    .describe(example.getDescribe())
                    .build());
        }
        return result;
    }

    @Override
    public List<ChatMessageVO> querySessionDetail(String sessionId) {
        var token = this.authService.getToken();
        var userId = UserContext.getUser();
        var messages = this.agentCenterClient.querySessionDetail(
                Constant.AGENT_ID,
                userId,
                sessionId,
                token
        );
        if (messages == null || messages.isEmpty()) {
            return List.of();
        }

        List<ChatMessageVO> result = new ArrayList<>(messages.size());
        for (ChatMessageDTO message : messages) {
            Map<String, Object> params = message.getParams();
            result.add(ChatMessageVO.builder()
                    .type(message.getType())
                    .content(message.getContent())
                    .params(params == null || params.isEmpty() ? null : new LinkedHashMap<>(params))
                    .build());
        }
        return result;
    }

    @Override
    public Map<String, List<HistorySessionVO>> queryHistorySession() {
        var token = this.authService.getToken();
        var userId = UserContext.getUser();
        var remoteGroups = this.agentCenterClient.queryHistorySession(Constant.AGENT_ID, userId, token);

        Map<String, List<HistorySessionVO>> result = new LinkedHashMap<>();
        if (remoteGroups == null || remoteGroups.isEmpty()) {
            return result;
        }

        // 先按文档约定的分组顺序处理，再兼容 AgentCenter 后续新增的分组。
        List<String> groupNames = new ArrayList<>(HISTORY_GROUP_ORDER);
        for (String groupName : remoteGroups.keySet()) {
            if (!groupNames.contains(groupName)) {
                groupNames.add(groupName);
            }
        }
        for (String groupName : groupNames) {
            List<HistorySessionDTO> remoteSessions = remoteGroups.get(groupName);
            if (remoteSessions == null) {
                continue;
            }
            List<HistorySessionVO> sessions = new ArrayList<>(remoteSessions.size());
            for (HistorySessionDTO remoteSession : remoteSessions) {
                sessions.add(HistorySessionVO.builder()
                        .sessionId(remoteSession.getSessionId())
                        .title(remoteSession.getTitle())
                        .updateTime(formatHistoryTime(remoteSession.getUpdateTime()))
                        .build());
            }
            result.put(groupName, sessions);
        }
        return result;
    }

    @Override
    public void updateHistorySession(String sessionId, String title) {
        var token = this.authService.getToken();
        var userId = UserContext.getUser();
        this.agentCenterClient.updateHistorySession(
                Constant.AGENT_ID,
                userId,
                sessionId,
                title,
                token
        );
    }

    @Override
    public void deleteHistorySession(String sessionId) {
        var token = this.authService.getToken();
        var userId = UserContext.getUser();
        this.agentCenterClient.deleteHistorySession(
                Constant.AGENT_ID,
                userId,
                sessionId,
                token
        );
    }

    /**
     * AgentCenter 返回 ISO-8601 时间，接口文档要求 yyyy-MM-dd HH:mm:ss。
     * 对无法识别的值保留原样，避免仅因为显示格式导致整个历史列表不可用。
     */
    private String formatHistoryTime(String updateTime) {
        if (updateTime == null || updateTime.isBlank()) {
            return updateTime;
        }
        try {
            return LocalDateTime.parse(updateTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    .format(HISTORY_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("无法解析历史会话更新时间，保留原值：{}", updateTime);
            return updateTime;
        }
    }

}
