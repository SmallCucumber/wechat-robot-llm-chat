package cn.netintech.robot.service;

import cn.netintech.robot.manager.StreamConversationManager;
import com.openai.core.http.AsyncStreamResponse;
import com.openai.models.chat.completions.ChatCompletionChunk;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import reactor.core.Disposable;

import java.util.Optional;

@Slf4j
public class ChatMessageAsyncStreamResponse implements AsyncStreamResponse.Handler<ChatCompletionChunk>, Disposable {

    //private StringBuilder answerBuilder = new StringBuilder();

    private String simpleUUID;

    public ChatMessageAsyncStreamResponse(String simpleUUID) {
        this.simpleUUID=simpleUUID;
    }

    @Override
    public void onNext(ChatCompletionChunk chatCompletionChunk) {
        //log.info("ChatAsyncStreamResponse>>onNext");
        chatCompletionChunk.choices().forEach(choice -> {
            Optional<String> content = choice.delta().content();
            String answer = content.get();
            //log.info(answer);
            //answerBuilder.append(answer);
            if (choice.finishReason().isPresent()) {
                StreamConversationManager.appendStream(simpleUUID,answer,true);
            }else {
                StreamConversationManager.appendStream(simpleUUID,answer,false);
            }
        });
    }

    @Override
    public void dispose() {
        log.info("ChatAsyncStreamResponse>>dispose");
    }

    @Override
    public boolean isDisposed() {
        log.info("ChatAsyncStreamResponse>>isDisposed");
        return Disposable.super.isDisposed();
    }

    @Override
    public void onComplete(@NotNull Optional<Throwable> error) {
        AsyncStreamResponse.Handler.super.onComplete(error);
        log.info("ChatAsyncStreamResponse>onComplete>>>回答完成");

        //String fullAnswer = answerBuilder.toString();

        //log.info("ChatAsyncStreamResponse>onComplete>>>fullAnswer={}",fullAnswer);
    }

}
