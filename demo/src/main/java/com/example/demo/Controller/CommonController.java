package com.example.demo.Controller;


import com.example.demo.annotation.SystemLog;
import com.example.demo.annotation.SystemLogType;
import com.example.demo.exception.BussinessException;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.util.CaptchCache;
import com.example.demo.util.Captcha;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;
@Tag(name = "提供验证码")
@RestController
@Slf4j
public class CommonController {


    @Resource
    private DefaultKaptcha defaultKaptcha;

    @Resource
    private CaptchCache captchCache;

//    @CrossOrigin
    @Operation(summary = "获取验证码", description = "生成并返回验证码图片和ID")
    @GetMapping("/common/getKaptcha")
    @SystemLog(value = "生成验证码", logType = SystemLogType.SECURITY_SETTINGS)
    public R<Captcha> getKaptcha(){
        String captchText = defaultKaptcha.createText();
        
        // 添加日志输出验证码内容
        log.info("生成验证码: {}", captchText);
        
        BufferedImage image = defaultKaptcha.createImage(captchText);
        String base64Code = "";
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        try {
            ImageIO.write(image,"jpg",os);
            base64Code = Base64.getEncoder().encodeToString(os.toByteArray());
            //将验证码编译成base64位
        } catch (IOException e) {
            throw new BussinessException(ResponseCode.CREATE_CAPTURE_ERROR.getMessage());
        }
        Captcha c = new Captcha();
        c.setCaptureImage("data:image/jpeg;base64," + base64Code);
        String captchid = UUID.randomUUID().toString().replace("-", "");
        c.setCaptureId(captchid);
        captchCache.storeCaptcha(captchid,captchText);

        // 添加日志输出验证码ID
        log.info("验证码ID: {}, 验证码内容: {}", captchid, captchText);

        return R.data(c);

    }

}