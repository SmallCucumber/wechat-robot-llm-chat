package cn.netintech.robot.controller;

import cn.netintech.robot.service.QyWxMesaageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
public class QyWxMesaageController {

    @Autowired
    private QyWxMesaageService qyWxMesaageService;

    @ResponseBody
    @RequestMapping(value = "/callback-service",method = RequestMethod.GET)
    public String callbackserviceGet(@RequestParam("msg_signature") String signature,
                         @RequestParam("timestamp") String timestamp,
                         @RequestParam("nonce") String nonce,
                         @RequestParam(value = "echostr") String echostr) throws Exception {
        log.info("callbackservice signature={},timestamp={},nonce={},echostr={}",signature,timestamp,nonce,echostr);
        String verifyStr = qyWxMesaageService.verifyUrl(signature, timestamp, nonce, echostr);
        log.info("callbackservice verifyStr={}",verifyStr);
        return verifyStr;
    }

    @ResponseBody
    @RequestMapping(value = "/callback-service",method = RequestMethod.POST)
    public String callbackservicePost(@RequestParam(value = "msg_signature",required = false) String signature,
                                                @RequestParam(value = "timestamp",required = false) String timestamp,
                                                @RequestParam(value = "nonce",required = false) String nonce,
                                                @RequestBody String postData) throws Exception {
        log.info("callbackservice signature={},timestamp={},nonce={},postData={}",signature,timestamp,nonce, postData);
        String encryptMsg = qyWxMesaageService.qywxDecryptMsg(signature, timestamp, nonce, postData);
        //log.info("callbackservice encryptMsg={}",encryptMsg);
        return encryptMsg;
    }

}
