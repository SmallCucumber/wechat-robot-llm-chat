package cn.netintech.robot.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.netintech.robot.bean.dto.EchoEncryptMsgDto;
import cn.netintech.robot.bean.enumobj.MsgTypeEnum;
import cn.netintech.robot.bean.vo.ChatAskMessagesVo;
import cn.netintech.robot.bean.vo.QyWxRobotStreamMsgVo;
import cn.netintech.robot.manager.StreamConversationManager;
import cn.netintech.robot.service.ChatMessageAsyncStreamResponse;
import cn.netintech.robot.service.QyWxMesaageService;
import com.alibaba.fastjson.JSON;
import com.openai.client.OpenAIClientAsync;
import com.openai.client.okhttp.OpenAIOkHttpClientAsync;
import com.openai.core.http.AsyncStreamResponse;
import com.openai.models.chat.completions.ChatCompletionChunk;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.chat.completions.ChatCompletionMessageParam;
import com.openai.models.chat.completions.ChatCompletionUserMessageParam;
import com.qq.weixin.mp.aes.AesException;
import com.qq.weixin.mp.aes.WXBizJsonMsgCrypt;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class QyWxMesaageServiceImpl implements QyWxMesaageService {

    //@Value("${wxmcp.qywxCorpid}")
    private String sCorpID="";

    @Value("${wxmcp.qywxMsgReplyToken}")
    private String token;

    @Value("${wxmcp.qywxEncodingAESKey}")
    private String encodingAESKey;

    @Value("${openai.model}")
    private String model;

    @Value("${openai.base-url}")
    private String baseUrl;

    @Value("${openai.api-key}")
    private String apiKey;

    public String verifyUrl(String signature, String timestamp, String nonce,String echostr) throws AesException {
        //企业内部智能机器人场景中，ReceiveId为""
        log.info("verifyUrl sCorpID={},token={},encodingAESKey={}",sCorpID,token,encodingAESKey);
        WXBizJsonMsgCrypt wxcpt = new WXBizJsonMsgCrypt(token, encodingAESKey, sCorpID);

        String verifyEchostr = wxcpt.VerifyURL(signature, timestamp, nonce, echostr);
        return verifyEchostr;
    }




    @Override
    public String qywxDecryptMsg(String signature, String timestamp, String nonce, String postData) throws AesException {
        WXBizJsonMsgCrypt wxcpt = new WXBizJsonMsgCrypt(token, encodingAESKey, sCorpID);
        String decryptMsg = wxcpt.DecryptMsg(signature, timestamp, nonce, postData);
        log.info("qywxDecryptMsg decryptMsg={}",decryptMsg);

        EchoEncryptMsgDto echoEncryptMsgDto = JSON.parseObject(decryptMsg, EchoEncryptMsgDto.class);

        if(MsgTypeEnum.TEXT.getMagTypeText()
                .equals(echoEncryptMsgDto.getMsgtype())){
            EchoEncryptMsgDto.TextDTO msgDtoText = echoEncryptMsgDto.getText();
            String content = msgDtoText.getContent();

            String simpleUUID = IdUtil.simpleUUID();
            OpenAIClientAsync openAIClientAsync = OpenAIOkHttpClientAsync.builder()
                    .baseUrl(baseUrl)
                    .apiKey(apiKey)
                    .build();

            List<ChatCompletionMessageParam> chatCompletionMessageParams=new ArrayList<>();
            ChatCompletionUserMessageParam messageParam=ChatCompletionUserMessageParam.builder()
                    .content(content).build();
            chatCompletionMessageParams.add(ChatCompletionMessageParam.ofUser(messageParam));

            ChatCompletionCreateParams createParams = ChatCompletionCreateParams.builder()
                    .model(model)
                    .messages(chatCompletionMessageParams)
                    .build();

            AsyncStreamResponse<ChatCompletionChunk> streaming = openAIClientAsync
                    .chat().completions()
                    .createStreaming(createParams);

            ChatMessageAsyncStreamResponse streamResponse=new ChatMessageAsyncStreamResponse(simpleUUID);
            streaming.subscribe(streamResponse);

            QyWxRobotStreamMsgVo chatAskMessagesVo = getChatAskMessagesVo(simpleUUID);
            String replyMsg = JSON.toJSONString(chatAskMessagesVo);
            log.info("qywxDecryptMsg TEXT qyWxRobotStreamMsgVo={}",replyMsg);

            String encryptMsg = wxcpt.EncryptMsg(replyMsg, timestamp, nonce);
            return encryptMsg;

        }if(MsgTypeEnum.STREAM.getMagTypeText()
                .equals(echoEncryptMsgDto.getMsgtype())){
            String simpleUUID = echoEncryptMsgDto.getStream().getId();

            QyWxRobotStreamMsgVo chatAskMessagesVo = getChatAskMessagesVo(simpleUUID);
            String replyMsg = JSON.toJSONString(chatAskMessagesVo);
            log.info("qywxDecryptMsg STREAM qyWxRobotStreamMsgVo={}",replyMsg);

            String encryptMsg = wxcpt.EncryptMsg(replyMsg, timestamp, nonce);
            if(chatAskMessagesVo.getStream().getFinish()){
                log.info("删除 STREAM simpleUUID={}",simpleUUID);
                StreamConversationManager.removeStream(simpleUUID);
            }
            return encryptMsg;
        }
        return "";
    }

    public QyWxRobotStreamMsgVo getChatAskMessagesVo(String simpleUUID){
        ChatAskMessagesVo chatAskMessagesVo = StreamConversationManager.getStream(simpleUUID);
        if(chatAskMessagesVo!=null
                && StringUtils.isNotBlank(chatAskMessagesVo.getAnswer())){
            QyWxRobotStreamMsgVo qyWxRobotStreamMsgVo=new QyWxRobotStreamMsgVo();
            qyWxRobotStreamMsgVo.setMsgtype(MsgTypeEnum.STREAM.getMagTypeText());
            QyWxRobotStreamMsgVo.StreamDTO streamDTO=new QyWxRobotStreamMsgVo.StreamDTO();
            streamDTO.setId(simpleUUID);
            streamDTO.setFinish(chatAskMessagesVo.isFinish());
            streamDTO.setContent(chatAskMessagesVo.getAnswer().toString());
            qyWxRobotStreamMsgVo.setStream(streamDTO);

            return qyWxRobotStreamMsgVo;
        }else {
            QyWxRobotStreamMsgVo qyWxRobotStreamMsgVo=new QyWxRobotStreamMsgVo();
            qyWxRobotStreamMsgVo.setMsgtype(MsgTypeEnum.STREAM.getMagTypeText());
            QyWxRobotStreamMsgVo.StreamDTO streamDTO=new QyWxRobotStreamMsgVo.StreamDTO();
            streamDTO.setId(simpleUUID);
            streamDTO.setFinish(false);
            streamDTO.setContent("");
            qyWxRobotStreamMsgVo.setStream(streamDTO);

            return qyWxRobotStreamMsgVo;
        }
    }

}
