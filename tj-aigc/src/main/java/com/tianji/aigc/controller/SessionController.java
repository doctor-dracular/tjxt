package com.tianji.aigc.controller;

import com.tianji.aigc.service.ChatSessionService;
import com.tianji.aigc.vo.ChatMessageVO;
import com.tianji.aigc.vo.HistorySessionVO;
import com.tianji.aigc.vo.SessionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/session")
@RequiredArgsConstructor
public class SessionController {

    private final ChatSessionService chatSessionService;

    /**
     * 新建会话
     */
    @PostMapping
    public SessionVO createSession(@RequestParam(value = "n", defaultValue = "3") Integer num) {
        return this.chatSessionService.createSession(num);
    }

    /**
     * 获取热门问题
     */
    @GetMapping("/hot")
    public List<SessionVO.Example> hotExamples(@RequestParam(value = "n", defaultValue = "3") Integer num) {
        return this.chatSessionService.hotExamples(num);
    }

    /**
     * 查询会话详情（历史聊天记录）
     */
    @GetMapping("/{sessionId}")
    public List<ChatMessageVO> querySessionDetail(@PathVariable("sessionId") String sessionId) {
        return this.chatSessionService.querySessionDetail(sessionId);
    }

    /**
     * 查询最近历史会话，按更新时间分组
     */
    @GetMapping("/history")
    public Map<String, List<HistorySessionVO>> queryHistorySession() {
        return this.chatSessionService.queryHistorySession();
    }

    /**
     * 更新历史会话标题
     */
    @PutMapping("/history")
    public void updateHistorySession(@RequestParam("sessionId") String sessionId,
                                     @RequestParam("title") String title) {
        this.chatSessionService.updateHistorySession(sessionId, title);
    }

    /**
     * 删除历史会话
     */
    @DeleteMapping("/history")
    public void deleteHistorySession(@RequestParam("sessionId") String sessionId) {
        this.chatSessionService.deleteHistorySession(sessionId);
    }

}
