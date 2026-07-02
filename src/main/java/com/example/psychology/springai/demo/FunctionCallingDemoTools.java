package com.example.psychology.springai.demo;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class FunctionCallingDemoTools {
    @Tool(name = "query_order_status", description = "根据订单号查询订单状态。")
    public String queryOrderStatus(@ToolParam(description = "订单号，例如 10086") String orderNo) {
        return "订单 " + orderNo + " 当前状态：已发货，预计明天 18:00 前送达。";
    }

    @Tool(name = "create_support_ticket", description = "用户遇到系统问题时创建客服工单。")
    public String createSupportTicket(@ToolParam(description = "问题摘要") String issue) {
        String ticketNo = "TICKET-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
        return "已创建工单 " + ticketNo + "，问题摘要：" + issue;
    }

    @Tool(name = "query_member_level", description = "根据用户编号查询会员等级。")
    public String queryMemberLevel(@ToolParam(description = "用户编号") String userId) {
        return "用户 " + userId + " 是 Gold 会员，可享受优先客服和包邮权益。";
    }
}
