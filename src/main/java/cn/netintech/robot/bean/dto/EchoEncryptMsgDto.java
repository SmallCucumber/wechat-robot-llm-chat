package cn.netintech.robot.bean.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * {
 *   "msgid": "adec42c6aff16053653e3105e2c1acf4",
 *   "aibotid": "aibnTcVbjFotooIvUZxbly6pIqxaDFJc6VL",
 *   "chattype": "single",
 *   "from": {
 *     "userid": "qiu-164362612"
 *   },
 *   "msgtype": "text",
 *   "text": {
 *     "content": "这个"
 *   }
 * }
 */
@NoArgsConstructor
@Data
public class EchoEncryptMsgDto {

    @JsonProperty("msgid")
    private String msgid;
    @JsonProperty("aibotid")
    private String aibotid;
    @JsonProperty("chattype")
    private String chattype;
    @JsonProperty("from")
    private FromDTO from;
    @JsonProperty("msgtype")
    private String msgtype;
    @JsonProperty("text")
    private TextDTO text;

    @JsonProperty("stream")
    private StreamDTO stream;

    @NoArgsConstructor
    @Data
    public static class FromDTO {
        @JsonProperty("userid")
        private String userid;
    }

    @NoArgsConstructor
    @Data
    public static class TextDTO {
        @JsonProperty("content")
        private String content;
    }

    @NoArgsConstructor
    @Data
    public static class StreamDTO {
        @JsonProperty("id")
        private String id;
    }
}
