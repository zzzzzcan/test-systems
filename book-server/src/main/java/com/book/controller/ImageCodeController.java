package com.book.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.book.common.VerifyCode;

import javax.servlet.http.HttpServletResponse;

/**
 * 生成随机的验证码
 * @Controller就是一个普通控制器 不需要@RestController
 */
@Controller
@Slf4j
public class ImageCodeController {

    /**
     * 系统生成的验证码
     */
    String code = "";

    /**
     * 生成随机验证码图片
     */
    @GetMapping("/createVerify")
    public void createImageCode(HttpServletResponse response) throws Exception {
        //创建工具类对象
        VerifyCode vc = new VerifyCode();
        //把验证码图片作为输出流 响应给浏览器
        vc.drawImage(response.getOutputStream());
        //设置浏览器不缓存,因为验证码是静态图片，一般浏览器有缓存，但是验证码图片内容在随机变化，不需要缓存
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        code = vc.getCode();
        log.info("系统生成的验证码是:" + code);
    }

    /**
     * 验证验证码是否正确
     */
    @ResponseBody
    @PostMapping("/checkVerify")
    public boolean checkVerify(String verify) {
        log.info("用户输入的验证码是:" + verify);
        //verify 是前端传递过来的，str是自动生成的， 系统生成的验证码和用户输入的验证码不区分大小写比较
        if (verify.equalsIgnoreCase(code)) {
            //返回验证码正确
            return true;
        } else {
            //返回验证码错误
            return false;
        }
    }

}
