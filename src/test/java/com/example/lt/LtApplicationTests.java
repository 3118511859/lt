package com.example.lt;

import com.example.lt.dto.ChatMessageDto;
import com.example.lt.entity.ChatFriend;
import com.example.lt.entity.ChatMessage;
import com.example.lt.service.AiRemoteService;
import com.example.lt.service.ChatFriendService;
import com.example.lt.service.ChatMessageService;
import com.example.lt.service.UserService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;



@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LtApplicationTests {
    @Autowired
    ChatMessageService chatMessageService;
    @Autowired
    UserService userService;
    @Autowired
    AiRemoteService aiRemoteService;

    @Test
    void insert() {
       chatMessageService.saveMessage(new ChatMessageDto(1L,4L,"你好"));
    }
    @Test
    void findById() {
        // 参数：用户ID、角色ID集合
        Long userId = 4L;
        List<Long> roleIdList = List.of(1L);

        // 执行分配角色
        userService.assignUserRole(userId, roleIdList);
        System.out.println("✅ 角色分配成功！");
    }
}
