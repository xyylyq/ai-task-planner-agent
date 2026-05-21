package com.liuyuqi.aitaskplanneragent.agent.model;

/**
 * Agent 执行状态枚举。
 */
public enum AgentState {

    /**
     * 空闲状态，等待接收任务。
     */
    IDLE,

    /**
     * 运行中状态，正在执行 ReAct 循环。
     */
    RUNNING,

    /**
     * 已完成状态，任务正常结束。
     */
    FINISHED,

    /**
     * 错误状态，执行过程中发生异常。
     */
    ERROR
}
