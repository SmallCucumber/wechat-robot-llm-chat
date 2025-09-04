package cn.netintech.robot.service;


import cn.netintech.robot.bean.dto.EchoEncryptMsgDto;
import com.qq.weixin.mp.aes.AesException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface QyWxMesaageService {

    public String verifyUrl(String signature, String timestamp, String nonce,String echostr) throws AesException;

    String qywxDecryptMsg(String signature, String timestamp, String nonce, String postData) throws AesException;

}
