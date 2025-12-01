package com.tianji.aigc.constants;

public interface Constant {

    // 解决 feign 调用 透传userId的问题
    String USER_ID = "userId";
    // toolContext 传递数据的 key
    String REQUEST_ID = "requestId";

    String STOP = "STOP";
    String ID = "id";

    String SUMMARY_SYSTEM_PROMPT_FORMAT = "用户提问:{},大模型回答:{}";

    String TODAY = "当天";
    String LAST_30_DAYS = "最近30天";
    String LAST_YEAR = "最近1年";
    String MORE_THAN_YEAR = "1年以上";

    interface Tools {
        String QUERY_COURSE_BY_ID = "根据课程id查询课程详细信息";
        String PRE_PLACE_ORDER = "购买课程预下单操作";
    }

    interface ToolParams {
        String COURSE_ID = "课程id";
        String COURSE_IDS = "课程id列表";
    }

}