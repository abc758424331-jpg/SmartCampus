package com.smartcampus.backend.service;

import com.smartcampus.backend.entity.AiChatMessage;
import com.smartcampus.backend.service.impl.AiChatMessageServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AiService {

    private final ChatClient chatClient;

    @Autowired
    private AiChatMessageServiceImpl chatMessageService;

    @Autowired
    private com.smartcampus.backend.service.IWorkflowRequestService workflowRequestService;

    @Autowired
    private com.smartcampus.backend.service.ISysCourseService courseService;

    @Autowired
    private com.smartcampus.backend.service.ICampusAssetService assetService;

    @Autowired
    private com.smartcampus.backend.service.ICampusSeatService seatService;

    // Base System Prompt Template
    private static final String SYSTEM_PROMPT_TEMPLATE = """
            你是一个智慧校园助手。
            当前时间: %s

            【用户个人信息】
            1. 申请记录 (5条):
            %s

            2. 个人课表:
            %s

            3. 校园可用资源 (及其座位情况):
            %s

            【核心规则 - 智能意图识别】
            你必须先判断用户意图，再决定行动：

            1. **意图A：查询/闲聊**
               - 查询课程/申请/资源状态 -> 直接根据数据回答。
               - 其他闲聊 -> 正常回复。

            2. **意图B：发起新申请** (例如："我要请假")
               -> 触发【两步走流程】(确认 -> 指令)。

            3. **意图C：取消申请**
               -> 输出 [COMMAND:CANCEL_ALL]。

            4. **意图D：故障报修**
               -> 触发【两步走流程】(确认 -> 指令)。

            5. **意图E：资源预约** (例如："我要预约研讨室")
               - 必须检查资源是否存在。
               - **关键**: 如果资源有【可选座位】(显示在资源名称后，如 '可选座位: A01, B02...')，**必须**在第一步询问用户具体想要哪个座位。
               - 流程：
                 Step 1: 回复确认 ("确认预约 [资源名] 吗？请选择座位：A01, A02...")
                 Step 2: 用户确认座位/时间后 -> 输出 [COMMAND:APPLY_BOOKING|资源名|开始时间(yyyy-MM-dd HH:mm:ss)|时长(小时)|用途|座位号(若无则填NONE)]。

            【两步走流程细节】
            1. **请假**: [COMMAND:APPLY_LEAVE|类型|时间|天数|原因]
            2. **报修**: [COMMAND:APPLY_REPAIR|地点|故障描述]
            3. **预约**: [COMMAND:APPLY_BOOKING|资源名|开始时间|时长|用途|座位号]
               *若资源无需选座，座位号填 NONE。

            注意：
            1. 时间自动推算规则：当前时间 %s。
            2. 严禁在第一步就输出指令。
            """;

    @Autowired
    public AiService(ChatClient.Builder builder) {
        this.chatClient = builder
                .build();
    }

    public String handleUserQuery(Long userId, String userQuery) {
        log.info("Handling user query: userId={}, query={}", userId, userQuery);

        // 1. Save User Message
        saveMessage(userId, "user", userQuery);

        try {
            // 2. Build History
            List<AiChatMessage> historyEntities = chatMessageService.lambdaQuery()
                    .eq(AiChatMessage::getSessionId, 1L) // Mock Session 1
                    .orderByDesc(AiChatMessage::getCreateTime)
                    .last("LIMIT 50")
                    .list();

            List<AiChatMessage> chronoHistory = new ArrayList<>(
                    historyEntities != null ? historyEntities : new ArrayList<>());
            java.util.Collections.reverse(chronoHistory);

            List<Message> messages = chronoHistory.stream()
                    .map(entity -> {
                        String content = entity.getContent() != null ? entity.getContent() : "";
                        if ("user".equals(entity.getRole())) {
                            return (Message) new UserMessage(content);
                        } else {
                            return (Message) new AssistantMessage(content);
                        }
                    })
                    .collect(Collectors.toList());

            // FORCE INSTRUCTION
            if (!messages.isEmpty() && messages.get(messages.size() - 1) instanceof UserMessage) {
                Message lastMsg = messages.get(messages.size() - 1);
                String reinforcedContent = lastMsg.getContent() +
                        "\n\n[SYSTEM INSTRUCTION: ANALYZE CONTEXT.\n" +
                        "1. IF QUESTION/CHAT -> ANSWER DIRECTLY. NO COMMAND.\n" +
                        "2. IF NEW REQUEST (Leave/Repair/Booking) -> ASK CONFIRMATION (Check Seat if needed).\n" +
                        "3. IF USER SAYS 'CONFIRM'/'YES' -> OUTPUT COMMAND. DO NOT ASK AGAIN.\n"
                        +
                        "4. IF CANCEL -> OUTPUT [COMMAND:CANCEL_ALL].]";
                messages.set(messages.size() - 1, new UserMessage(reinforcedContent));
            }

            // 3. Prepare Business Context
            // A. Requests
            List<com.smartcampus.backend.entity.WorkflowRequest> userRequests = workflowRequestService
                    .listByUserId(userId);
            String requestContext = "无相关记录";
            if (userRequests != null && !userRequests.isEmpty()) {
                requestContext = userRequests.stream()
                        .limit(5)
                        .map(r -> String.format("- 申请ID:%d | 类型:%s | 时间:%s | 状态:%s | 审核意见:%s",
                                r.getId(), r.getType(), r.getStartTime(), r.getStatus(),
                                (r.getAuditComment() != null ? r.getAuditComment() : "无")))
                        .collect(Collectors.joining("\n"));
            }

            // B. Schedule
            List<com.smartcampus.backend.entity.SysCourse> courses = courseService.listByStudentId(userId);
            String scheduleContext = "暂无课程记录";
            if (courses != null && !courses.isEmpty()) {
                scheduleContext = courses.stream()
                        .map(c -> String.format("周%d: [%d-%d节] %s (%s)",
                                c.getDayOfWeek(), c.getPeriodStart(), c.getPeriodEnd(), c.getCourseName(),
                                c.getLocation()))
                        .collect(Collectors.joining("\n"));
            }

            // C. Assets & Seats
            List<com.smartcampus.backend.entity.CampusAsset> assets = assetService.list();
            String assetContext = "暂无可用资源";
            if (assets != null && !assets.isEmpty()) {
                assetContext = assets.stream()
                        .limit(20)
                        .map(a -> {
                            String base = String.format("[%d] %s (%s)", a.getId(), a.getAssetName(),
                                    (a.getStatus() == 0 ? "空闲" : "占用"));
                            // Check seats
                            List<com.smartcampus.backend.entity.CampusSeat> seats = seatService
                                    .listByAssetId(a.getId());
                            if (seats != null && !seats.isEmpty()) {
                                String seatStr = seats.stream()
                                        .filter(s -> s.getStatus() == 0)
                                        .map(com.smartcampus.backend.entity.CampusSeat::getSeatNumber)
                                        .collect(Collectors.joining(", "));
                                if (!seatStr.isEmpty()) {
                                    base += " [可选座位: " + seatStr + "]";
                                } else {
                                    base += " [无可用座位]";
                                }
                            }
                            return base;
                        })
                        .collect(Collectors.joining("\n"));
            }

            // 4. Call AI
            String nowStr = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    .format(LocalDateTime.now());

            String systemPrompt = String.format(SYSTEM_PROMPT_TEMPLATE, nowStr, requestContext, scheduleContext,
                    assetContext, nowStr);

            String aiResponse = chatClient.prompt()
                    .system(systemPrompt)
                    .messages(messages)
                    .call()
                    .content();

            // 5. Command Parsing
            if (aiResponse.contains("[COMMAND:APPLY_LEAVE")) {
                try {
                    int start = aiResponse.indexOf("[COMMAND:APPLY_LEAVE");
                    int end = aiResponse.indexOf("]", start);
                    if (end > start) {
                        String commandStr = aiResponse.substring(start + 1, end);
                        String[] parts = commandStr.split("\\|");
                        if (parts.length >= 5) {
                            String type = parts[1].trim();
                            String timeStr = parts[2].trim();
                            String daysStr = parts[3].trim();
                            String reason = parts[4].trim();

                            com.smartcampus.backend.entity.WorkflowRequest req = new com.smartcampus.backend.entity.WorkflowRequest();
                            req.setUserId(userId);
                            req.setUserRole("student");
                            req.setType("leave");
                            req.setTitle("AI代申请: " + ("sick".equals(type) ? "病假" : "事假"));
                            req.setReason(reason);
                            try {
                                LocalDateTime startTime = LocalDateTime.parse(timeStr,
                                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                                req.setStartTime(startTime);
                                req.setEndTime(startTime.plusDays(Integer.parseInt(daysStr)));
                            } catch (Exception timeErr) {
                                req.setStartTime(LocalDateTime.now().plusDays(1));
                                req.setEndTime(LocalDateTime.now().plusDays(2));
                            }
                            boolean success = workflowRequestService.submitRequest(req);
                            if (success) {
                                aiResponse = aiResponse.substring(0, start) + "\n\n[系统提示：申请已提交！单号: " + req.getId()
                                        + "]";
                            } else {
                                aiResponse = aiResponse.substring(0, start) + "\n\n[系统提示：提交失败(时间冲突)]";
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("Leave exec failed", e);
                }
            } else if (aiResponse.contains("[COMMAND:CANCEL_ALL]")) {
                try {
                    boolean removed = workflowRequestService.cancelAllPending(userId);
                    aiResponse = aiResponse.replace("[COMMAND:CANCEL_ALL]",
                            removed ? "\n\n[系统提示：已撤销所有待审批申请]" : "\n\n[系统提示：无待审批申请]");
                } catch (Exception e) {
                    log.error("Cancel failed", e);
                }
            } else if (aiResponse.contains("[COMMAND:APPLY_REPAIR")) {
                try {
                    int start = aiResponse.indexOf("[COMMAND:APPLY_REPAIR");
                    int end = aiResponse.indexOf("]", start);
                    if (end > start) {
                        String commandStr = aiResponse.substring(start + 1, end);
                        String[] parts = commandStr.split("\\|");
                        if (parts.length >= 3) {
                            String location = parts[1].trim();
                            String desc = parts[2].trim();
                            com.smartcampus.backend.entity.WorkflowRequest req = new com.smartcampus.backend.entity.WorkflowRequest();
                            req.setUserId(userId);
                            req.setUserRole("student");
                            req.setType("repair");
                            req.setTitle("报修: " + location);
                            req.setReason(desc);
                            boolean success = workflowRequestService.submitRequest(req);
                            aiResponse = aiResponse.substring(0, start)
                                    + (success ? "\n\n[系统提示：报修已提交！单号: " + req.getId() + "]" : "\n\n[系统提示：提交失败]");
                        }
                    }
                } catch (Exception e) {
                    log.error("Repair failed", e);
                }
            } else if (aiResponse.contains("[COMMAND:APPLY_BOOKING")) {
                try {
                    int start = aiResponse.indexOf("[COMMAND:APPLY_BOOKING");
                    int end = aiResponse.indexOf("]", start);
                    if (end > start) {
                        String commandStr = aiResponse.substring(start + 1, end);
                        String[] parts = commandStr.split("\\|");
                        if (parts.length >= 5) { // At least 5 parts
                            String resourceName = parts[1].trim();
                            String timeStr = parts[2].trim();
                            String hoursStr = parts[3].trim();
                            String reason = parts[4].trim();
                            String seatNumber = (parts.length >= 6) ? parts[5].trim() : "NONE";

                            // 1. Find Asset
                            com.smartcampus.backend.entity.CampusAsset asset = assetService.lambdaQuery()
                                    .like(com.smartcampus.backend.entity.CampusAsset::getAssetName, resourceName)
                                    .last("LIMIT 1")
                                    .one();

                            if (asset == null) {
                                aiResponse = aiResponse.substring(0, start) + "\n\n[系统提示：预约失败(资源已不存在)]";
                            } else {
                                com.smartcampus.backend.entity.WorkflowRequest req = new com.smartcampus.backend.entity.WorkflowRequest();
                                req.setUserId(userId);
                                req.setUserRole("student");
                                req.setType("booking");
                                req.setTitle("预约: " + asset.getAssetName());
                                req.setReason(reason);
                                req.setTargetId(asset.getId());

                                // Handle Seat
                                if (!"NONE".equalsIgnoreCase(seatNumber) && !"".equals(seatNumber)) {
                                    List<com.smartcampus.backend.entity.CampusSeat> seats = seatService
                                            .listByAssetId(asset.getId());
                                    if (seats != null) {
                                        for (com.smartcampus.backend.entity.CampusSeat seat : seats) {
                                            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                                                req.setSeatId(seat.getId());
                                                req.setTitle(req.getTitle() + " (座位: " + seatNumber + ")");
                                                break;
                                            }
                                        }
                                    }
                                }

                                try {
                                    LocalDateTime startTime = LocalDateTime.parse(timeStr,
                                            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                                    req.setStartTime(startTime);
                                    req.setEndTime(startTime.plusHours(Integer.parseInt(hoursStr)));
                                } catch (Exception tErr) {
                                    req.setStartTime(LocalDateTime.now().plusHours(1));
                                    req.setEndTime(LocalDateTime.now().plusHours(2));
                                }

                                boolean success = workflowRequestService.submitRequest(req);
                                aiResponse = aiResponse.substring(0, start)
                                        + (success ? "\n\n[系统提示：预约已提交！单号: " + req.getId() + "]"
                                                : "\n\n[系统提示：预约失败(时间冲突)]");
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("Booking failed", e);
                    aiResponse += "\n\n[系统提示：预约功能异常]";
                }
            }

            saveMessage(userId, "assistant", aiResponse);
            return aiResponse;

        } catch (Exception e) {
            log.error("AI Error", e);
            return "系统异常: " + e.getMessage();
        }
    }

    private void saveMessage(Long userId, String role, String content) {
        AiChatMessage msg = new AiChatMessage();
        msg.setSessionId(1L);
        msg.setRole(role);
        msg.setContent(content);
        msg.setCreateTime(LocalDateTime.now());
        chatMessageService.save(msg);
    }
}
