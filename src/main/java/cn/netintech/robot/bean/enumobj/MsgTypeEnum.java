package cn.netintech.robot.bean.enumobj;

public enum MsgTypeEnum {

    TEXT("text","文本消息"),
    STREAM("stream","流式消息");
    private String magTypeText;

    private String magTypeDesc;

    MsgTypeEnum(String magTypeText, String magTypeDesc) {
        this.magTypeText = magTypeText;
        this.magTypeDesc = magTypeDesc;
    }

    public String getMagTypeText() {
        return magTypeText;
    }

    public String getMagTypeDesc() {
        return magTypeDesc;
    }
}
