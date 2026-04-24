package cn.weirdsky.jx3.jjcbot.service.impl;

import cn.weirdsky.jx3.jjcbot.consts.CommonStateConst;
import cn.weirdsky.jx3.jjcbot.mapper.CommandMapper;
import cn.weirdsky.jx3.jjcbot.pojo.Command;
import cn.weirdsky.jx3.jjcbot.service.ICommandService;
import cn.weirdsky.jx3.jjcbot.ws.WebSocketServer;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhut
 * @author Kaj
 * @since 2025-05-26
 */
@Service
public class CommandServiceImpl implements ICommandService {

    private static final Logger logger = LoggerFactory.getLogger(CommandServiceImpl.class);

    @Resource
    private CommandMapper commandMapper;

    @Override
    public Command queryCommandByTriggers(String triggerWord) {
        QueryWrapper<Command> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("trigger_word", triggerWord);
        queryWrapper.eq("cmd_state", CommonStateConst.START);
        Command command = null;
        try {
             command = this.commandMapper.selectOne(queryWrapper, true);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return command;
    }

    @Override
    public List<Command> queryAllCommand() {
        QueryWrapper<Command> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("cmd_state", CommonStateConst.START);
        List<Command> commands = null;
        try {
            commands = this.commandMapper.selectList(queryWrapper);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return commands;
    }
}
