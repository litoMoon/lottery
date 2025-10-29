package com.example.lotterysystem.service.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.example.lotterysystem.common.config.DirectRabbitConfig.*;
import static com.example.lotterysystem.common.config.DirectRabbitConfig.ROUTING;

//处理死信队列的消息
@Component
@Slf4j
@RabbitListener(queues = DLX_QUEUE_NAME)
/**
 * 这个方法是监听死信队列的，当死信队列中有消息了，进行一个消息的处理
 */
public class DlxReceiver {
    @Autowired
    RabbitTemplate rabbitTemplate;

    @RabbitHandler
    public void process(Map<String, String> message) {
        //处理死信消息--其实就是消息重发
        log.info("开始处理死信队列中的异常消息");
        rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING, message);//转换和发送，会先将消息转换为 json 在发送
    }

}
