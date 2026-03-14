package cn.feizhu.aimarket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.feizhu.aimarket.model.domain.ChatHistory;
import cn.feizhu.aimarket.service.ChatHistoryService;
import cn.feizhu.aimarket.mapper.ChatHistoryMapper;
import org.springframework.stereotype.Service;

/**
* @author wsdsb
* @description 针对表【chat_history】的数据库操作Service实现
* @createDate 2025-10-12 13:03:42
*/
@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory>
    implements ChatHistoryService{

}




