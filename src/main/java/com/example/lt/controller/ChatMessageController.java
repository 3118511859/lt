package com.example.lt.controller;

import com.example.lt.annotation.Idempotent;
import com.example.lt.annotation.Log;
import com.example.lt.common.Result;
import com.example.lt.dto.ChatMessageDto;
import com.example.lt.dto.LoginUserDTO;
import com.example.lt.dto.RouteDTO;
import com.example.lt.entity.PageQuery;
import com.example.lt.service.ChatMessageService;
import com.example.lt.vo.ChatMessageVO;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.catalina.security.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Tag(name="登录模块",description = "用户登录登出")

@RestController
@RequestMapping("/chat")
public class ChatMessageController {
    @Autowired
    private ChatMessageService messageService;


    /**
     * 发送消息（私信）
     */
    @Operation(summary = "消息发送接口")
    @Log(module = "消息管理", description = "消息发送")
    @Idempotent(expire = 60, msg = "操作频繁，请勿重复提交")
    @PostMapping("/send")
    public Result sendMessage(@RequestBody ChatMessageDto dto) {
        messageService.saveMessage(dto);
        return Result.success("消息发送成功");
    }
    /**
     * 获取和某个好友的聊天历史记录
     */
    @Operation(summary = "消息获取列表接口")
    @Log(module = "消息管理", description = "消息列表")
    @GetMapping("/private")
    public Result getPrivateHistory(@RequestParam Long friendId, @RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUserDTO loginUser = (LoginUserDTO) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId=loginUser.getId();
        PageQuery pageQuery = new PageQuery(pageNum, pageSize);
        List<ChatMessageVO> list = messageService.getPrivateHistory(userId, friendId,pageQuery);
        return Result.success(list);
    }





}
