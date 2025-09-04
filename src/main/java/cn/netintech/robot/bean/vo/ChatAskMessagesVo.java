package cn.netintech.robot.bean.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ChatAskMessagesVo {

    //是否输出完成
    private boolean finish;

    //推理答案
    private StringBuffer answer;

    private Integer code;
}
