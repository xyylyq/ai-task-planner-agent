package com.liuyuqi.aitaskplanneragent.agent;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public abstract class ReActAgent extends BaseAgent {

    public abstract boolean think();

    public abstract String act();

    @Override
    public String step() {
        try {
            boolean shouldAct = think();
            if (!shouldAct) {
                return "思考完成，无需继续调用工具";
            }
            return act();
        } catch (Exception e) {
            log.error("ReAct step failed", e);
            return "步骤执行失败：" + e.getMessage();
        }
    }
}
