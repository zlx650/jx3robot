package cn.weirdsky.jx3.jjcbot.controller.biz;

import cn.weirdsky.jx3.jjcbot.controller.AjaxResult;
import cn.weirdsky.jx3.jjcbot.service.IGameCharacterService;
import cn.weirdsky.jx3.jjcbot.to.BindGC;
import jakarta.annotation.Resource;
import jx3api.api.http.ApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * 测试
 *
 * @author zhut
 */
@RestController
@RequestMapping("/app")
public class BizTestController {

    private static final Logger logger = LoggerFactory.getLogger(BizTestController.class);

    @Resource
    private IGameCharacterService gameCharacterService;

    @GetMapping("/test")
    public AjaxResult test() {
        String server = "唯我独尊";
        int limit = 1;
        BindGC bindGC = null;
        try {
//            bindGC = gameCharacterService.BindRole(server, "枸杞红枣茶", limit, 1, 1);
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
//        if (bindGC != null && bindGC.isCode()) {
//            return AjaxResult.success(bindGC.getRoleAttributeData());
//        } else {
//            return AjaxResult.error("绑定失败");
//        }
        return AjaxResult.success(bindGC);
    }

}
