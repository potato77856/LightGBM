package com.appliance.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.appliance.recommend.entity.ChatSession;
import com.appliance.recommend.entity.ChatMessage;
import com.appliance.recommend.mapper.ChatSessionMapper;
import com.appliance.recommend.mapper.ChatMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ChatService {

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    private static final Map<String, String> PRESET_REPLIES = new HashMap<>();
    static {
        PRESET_REPLIES.put("你好", "您好！我是智能家电小助手，很高兴为您服务！请问有什么可以帮助您的？");
        PRESET_REPLIES.put("您好", "您好！我是智能家电小助手，很高兴为您服务！请问有什么可以帮助您的？");
        PRESET_REPLIES.put("推荐", "为您推荐几款热门商品：\n1. 海尔智能冰箱 BCD-520WDGW\n2. 格力空调 KFR-35GW\n3. 小米扫地机器人 1S\n您可以在首页查看更多推荐！");
        PRESET_REPLIES.put("商品", "您可以在首页浏览各种智能家电商品，点击商品卡片可以查看详情哦！");
        PRESET_REPLIES.put("价格", "我们的商品价格实惠，还有限时优惠活动！您可以在商品详情页查看具体价格。");
        PRESET_REPLIES.put("物流", "订单发货后您可以在\"我的订单\"中查看物流跟踪信息，我们使用顺丰速运，通常1-3天可达！");
        PRESET_REPLIES.put("售后", "我们提供完善的售后服务，如有问题请联系客服热线：400-123-4567");
        PRESET_REPLIES.put("支付", "支持微信支付、支付宝等多种支付方式，支付安全有保障！");
        PRESET_REPLIES.put("退款", "如需退款，请在订单详情页申请退款，商家会尽快处理您的申请。");
        PRESET_REPLIES.put("谢谢", "不客气！如果还有其他问题，随时可以问我哦！😊");
        PRESET_REPLIES.put("感谢", "不客气！如果还有其他问题，随时可以问我哦！😊");
    }

    public ChatSession createSession(Long userId) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        chatSessionMapper.insert(session);
        return session;
    }

    public List<ChatSession> getSessionsByUserId(Long userId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getUserId, userId)
                .orderByDesc(ChatSession::getUpdateTime);
        return chatSessionMapper.selectList(wrapper);
    }

    public List<ChatMessage> getMessagesBySessionId(Long sessionId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
                .orderByAsc(ChatMessage::getCreateTime);
        return chatMessageMapper.selectList(wrapper);
    }

    @Transactional
    public ChatMessage addMessage(Long sessionId, Integer sender, String content) {
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSender(sender);
        message.setContent(content);
        chatMessageMapper.insert(message);

        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session != null) {
            session.setUpdateTime(java.time.LocalDateTime.now());
            chatSessionMapper.updateById(session);
        }

        if (sender == 1) {
            String aiReply = generateAIReply(content);
            ChatMessage aiMessage = new ChatMessage();
            aiMessage.setSessionId(sessionId);
            aiMessage.setSender(0);
            aiMessage.setContent(aiReply);
            chatMessageMapper.insert(aiMessage);
        }

        return message;
    }

    private String generateAIReply(String userMessage) {
        String lowerMsg = userMessage.toLowerCase();
        
        for (Map.Entry<String, String> entry : PRESET_REPLIES.entrySet()) {
            if (lowerMsg.contains(entry.getKey().toLowerCase())) {
                return entry.getValue();
            }
        }
        
        return "感谢您的咨询！关于 \"" + userMessage + "\" 的问题，建议您：\n1. 查看商品详情页了解更多信息\n2. 联系在线客服获取帮助\n3. 拨打客服热线：400-123-4567\n祝您购物愉快！";
    }
}
