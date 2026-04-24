package cn.weirdsky.jx3.jjcbot.component;

import cn.weirdsky.jx3.jjcbot.pojo.Command;
import com.alibaba.fastjson2.JSONObject;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.ScreenshotType;
import com.microsoft.playwright.options.WaitUntilState;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class HtmlCoverPicTools {
    private static final Logger logger = LoggerFactory.getLogger(HtmlCoverPicTools.class);
    private static final Base64.Encoder BASE64_ENCODER = Base64.getEncoder();

    @Resource
    private TemplateEngine templateEngine;

    @Value("${jjcbot.render.viewport-width:1000}")
    private int viewportWidth;
    @Value("${jjcbot.render.viewport-height:460}")
    private int viewportHeight;
    @Value("${jjcbot.render.full-page:true}")
    private boolean fullPage;
    @Value("${jjcbot.render.image-format:jpeg}")
    private String imageFormat;
    @Value("${jjcbot.render.jpeg-quality:72}")
    private int jpegQuality;
    @Value("${jjcbot.render.content-timeout-ms:5000}")
    private int contentTimeoutMs;
    @Value("${jjcbot.render.browser-headless:true}")
    private boolean browserHeadless;
    @Value("${jjcbot.render.browser-no-sandbox:true}")
    private boolean browserNoSandbox;
    @Value("${jjcbot.render.browser-disable-gpu:true}")
    private boolean browserDisableGpu;
    @Value("${jjcbot.render.browser-single-process:false}")
    private boolean browserSingleProcess;
    @Value("${jjcbot.render.browser-extra-args:}")
    private String browserExtraArgs;

    private final ReentrantLock browserInitLock = new ReentrantLock();
    private volatile Playwright sharedPlaywright;
    private volatile Browser sharedBrowser;

    @PostConstruct
    public void warmupBrowser() {
        try {
            Browser browser = getOrCreateBrowser();
            Page page = browser.newPage();
            try {
                page.setContent("<html><body>ok</body></html>");
            } finally {
                page.close();
            }
            logger.info("Playwright browser warmup completed");
        } catch (Exception e) {
            logger.warn("Playwright browser warmup failed: {}", e.getMessage());
        }
    }

    public String coverBase64(Command command, String data) {
        long start = System.nanoTime();
        String htmlLocation = command.getBindTemplate();

        JSONObject dataJson = JSONObject.parseObject(data);
        Context context = new Context();
        context.setVariables(dataJson);

        long t1 = System.nanoTime();
        String html = templateEngine.process(htmlLocation, context);
        long t2 = System.nanoTime();

        Browser browser = getOrCreateBrowser();
        Page page = null;
        try {
            page = browser.newPage();
            page.setViewportSize(viewportWidth, viewportHeight);
            page.setContent(
                    html,
                    new Page.SetContentOptions()
                            .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                            .setTimeout(contentTimeoutMs)
            );

            Page.ScreenshotOptions options = new Page.ScreenshotOptions().setFullPage(fullPage);
            if ("png".equalsIgnoreCase(imageFormat)) {
                options.setType(ScreenshotType.PNG);
            } else {
                options.setType(ScreenshotType.JPEG).setQuality(Math.max(1, Math.min(100, jpegQuality)));
            }

            byte[] imageBytes = page.screenshot(options);
            String result = "base64://" + BASE64_ENCODER.encodeToString(imageBytes);

            long totalMs = (System.nanoTime() - start) / 1_000_000;
            long templateMs = (t2 - t1) / 1_000_000;
            long shotMs = (System.nanoTime() - t2) / 1_000_000;
            if (totalMs > 1200) {
                logger.warn(
                        "Image render slow: total={}ms, template={}ms, screenshot={}ms, bytes={}KB, format={}, fullPage={}",
                        totalMs,
                        templateMs,
                        shotMs,
                        imageBytes.length / 1024,
                        imageFormat,
                        fullPage
                );
            } else {
                logger.debug(
                        "Image render: total={}ms, template={}ms, screenshot={}ms, bytes={}KB, format={}, fullPage={}",
                        totalMs,
                        templateMs,
                        shotMs,
                        imageBytes.length / 1024,
                        imageFormat,
                        fullPage
                );
            }

            return result;
        } catch (Exception e) {
            throw new RuntimeException("Playwright screenshot failed", e);
        } finally {
            if (page != null) {
                try {
                    page.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private Browser getOrCreateBrowser() {
        Browser browser = sharedBrowser;
        if (browser != null && browser.isConnected()) {
            return browser;
        }
        browserInitLock.lock();
        try {
            if (sharedBrowser != null && sharedBrowser.isConnected()) {
                return sharedBrowser;
            }
            closeSharedResources();
            sharedPlaywright = Playwright.create();
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(browserHeadless);
            List<String> args = new ArrayList<>();
            if (browserNoSandbox) {
                args.add("--no-sandbox");
            }
            if (browserDisableGpu) {
                args.add("--disable-gpu");
                args.add("--use-gl=swiftshader");
            }
            if (browserSingleProcess) {
                args.add("--single-process");
            }
            if (browserExtraArgs != null && !browserExtraArgs.isBlank()) {
                for (String raw : browserExtraArgs.split(",")) {
                    String arg = raw.trim();
                    if (!arg.isEmpty()) {
                        args.add(arg);
                    }
                }
            }
            if (!args.isEmpty()) {
                launchOptions.setArgs(args);
            }
            logger.info("Launching Playwright with args: {}", args);
            sharedBrowser = sharedPlaywright.chromium().launch(launchOptions);
            return sharedBrowser;
        } finally {
            browserInitLock.unlock();
        }
    }

    @PreDestroy
    public void destroy() {
        closeSharedResources();
    }

    private void closeSharedResources() {
        if (sharedBrowser != null) {
            try {
                sharedBrowser.close();
            } catch (Exception e) {
                logger.warn("Close shared browser failed: {}", e.getMessage());
            } finally {
                sharedBrowser = null;
            }
        }
        if (sharedPlaywright != null) {
            try {
                sharedPlaywright.close();
            } catch (Exception e) {
                logger.warn("Close shared Playwright failed: {}", e.getMessage());
            } finally {
                sharedPlaywright = null;
            }
        }
    }
}
