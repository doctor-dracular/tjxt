package com.tianji.aigc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tianji.aigc.entity.ChatRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 对话记录 Mapper 接口
 * </p>
 *
 * @author tans
 * @since 2025-10-17
 */
@Mapper
public interface ChatRecordMapper extends BaseMapper<ChatRecord> {

}
