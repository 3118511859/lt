package com.example.lt.controller;

import com.example.lt.annotation.Log;
import com.example.lt.common.Result;
import com.example.lt.dto.LoginUserDTO;
import com.example.lt.entity.ChatFriend;
import com.example.lt.service.ChatFriendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Tag(name="好友模块",description = "好友")
@RequestMapping("/friend")
@RestController
public class ChatFriendController {
    @Autowired
    ChatFriendService chatFriendService;

    @Operation(summary = "好友列表接口")
    @Log(module = "好友管理", description = "获取好友列表")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @GetMapping("/list")
    public Result getFriendList() {
        LoginUserDTO loginUser = (LoginUserDTO) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long loginUserId = loginUser.getId();
        return Result.success(chatFriendService.getFriendList(loginUserId));
    }
}
