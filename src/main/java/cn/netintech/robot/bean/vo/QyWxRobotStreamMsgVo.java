package cn.netintech.robot.bean.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * {
 *     "msgtype": "stream",
 *     "stream": {
 *         "id": "STREAMID",
 *         "finish": false,
 *         "content": "**广州**今日天气：29度，大部分多云，降雨概率：60%",
 *         "msg_item": [
 *             {
 *                 "msgtype": "image",
 *                 "image": {
 *                     "base64": "BASE64",
 *                     "md5": "MD5"
 *                 }
 *             }
 *         ]
 *     }
 * }
 */
@NoArgsConstructor
@Data
public class QyWxRobotStreamMsgVo {

    @JsonProperty("msgtype")
    private String msgtype;
    @JsonProperty("stream")
    private StreamDTO stream;

    @NoArgsConstructor
    @Data
    public static class StreamDTO {
        @JsonProperty("id")
        private String id;
        @JsonProperty("finish")
        private Boolean finish;
        @JsonProperty("content")
        private String content;

        /*
        @JsonProperty("msg_item")
        private List<MsgItemDTO> msgItem;

        @NoArgsConstructor
        @Data
        public static class MsgItemDTO {
            @JsonProperty("msgtype")
            private String msgtype;
            @JsonProperty("image")
            private ImageDTO image;

            @NoArgsConstructor
            @Data
            public static class ImageDTO {
                @JsonProperty("base64")
                private String base64;
                @JsonProperty("md5")
                private String md5;
            }
        }*/
    }
}
