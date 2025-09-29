package com.share.device.emqx.factory;

import com.share.device.emqx.annotaion.MyEmqx;
import com.share.device.emqx.handler.MassageHandler;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;


@Service
public class MessageHandlerFactoryImpl implements MessageHandlerFactory, ApplicationContextAware {

    Map<String, MassageHandler> massageHandlerBeanMap = new HashMap<>();

    @Override
    public MassageHandler getMassageHandler(String topic) {
        return massageHandlerBeanMap.get(topic);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, MassageHandler> beans = applicationContext.getBeansOfType(MassageHandler.class);
        for (MassageHandler massageHandler : beans.values()) {
            //            从 massageHandler 的类上查找 @MyEmqx 注解，并获取第一个找到的注解实例。
            MyEmqx myEmqx = AnnotatedElementUtils.findAllMergedAnnotations(massageHandler.getClass(), MyEmqx.class).iterator().next();
            if (myEmqx != null){
                String topic = myEmqx.topic();
                massageHandlerBeanMap.put(topic, massageHandler);
            }
        }
    }
}
