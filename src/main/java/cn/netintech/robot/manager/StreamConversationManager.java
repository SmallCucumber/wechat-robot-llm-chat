package cn.netintech.robot.manager;

import cn.netintech.robot.bean.vo.ChatAskMessagesVo;
import com.alibaba.fastjson2.JSON;
import com.openai.core.http.AsyncStreamResponse;
import com.openai.models.chat.completions.ChatCompletionChunk;
import org.springframework.stereotype.Component;
import reactor.core.publisher.FluxSink;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class StreamConversationManager {

    // 私有静态内部类实现单例
    private static class Holder {
        private static final Map<String, ChatAskMessagesVo> ACTIVE_STREAMS =
                new ConcurrentHashMap<>();

    }

    // 私有构造函数防止外部实例化
    private StreamConversationManager() {}

    // 获取单例实例
    public static Map<String, ChatAskMessagesVo> getActiveStreams() {
        return Holder.ACTIVE_STREAMS;
    }


    public static void addStream(String streamId, ChatAskMessagesVo stream) {
        Holder.ACTIVE_STREAMS.put(streamId, stream);
    }


    public static ChatAskMessagesVo getStream(String streamId) {
        return Holder.ACTIVE_STREAMS.get(streamId);
    }


    public static ChatAskMessagesVo removeStream(String streamId) {
        return Holder.ACTIVE_STREAMS.remove(streamId);
    }

    public static boolean containsStream(String streamId) {
        return Holder.ACTIVE_STREAMS.containsKey(streamId);
    }


    public static Set<String> getAllStreamIds() {
        return Holder.ACTIVE_STREAMS.keySet();
    }


    public static int getActiveStreamCount() {
        return Holder.ACTIVE_STREAMS.size();
    }


    public static void appendStream(String streamId,String answer, boolean finish) {
        ChatAskMessagesVo chatAskMessagesVoOld = getStream(streamId);
        if(chatAskMessagesVoOld==null){
            ChatAskMessagesVo chatAskMessagesVo=new ChatAskMessagesVo();
            StringBuffer stringBuffer=new StringBuffer();
            chatAskMessagesVo.setAnswer(stringBuffer.append(answer));
            chatAskMessagesVo.setFinish(finish);
            addStream(streamId,chatAskMessagesVo);
        }else {
            chatAskMessagesVoOld.getAnswer().append(answer);
            chatAskMessagesVoOld.setFinish(finish);
        }
    }
}
