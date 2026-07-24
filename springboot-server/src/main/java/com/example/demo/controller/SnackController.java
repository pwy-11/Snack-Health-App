package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.Snack;
import com.example.demo.service.SnackService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;

import java.io.File;
import java.io.IOException;
import java.util.List;

// 关键：必须加此注解，否则接口404
@RestController
public class SnackController {
    @Resource
    private SnackService snackService;

    // 搜索接口 GET /search?keyword=xxx
    @GetMapping("/search")
    public Result<List<Snack>> search(@RequestParam String keyword){
        List<Snack> list = snackService.searchSnack(keyword);
        return Result.success(list);
    }

    // 零食详情 GET /detail?objectId=xxx
    @GetMapping("/detail")
    public Result<Snack> detail(@RequestParam String objectId){
        Snack snack = snackService.getDetailByObjectId(objectId);
        if(snack == null){
            return Result.fail("未查询到零食数据");
        }
        return Result.success(snack);
    }

    // 首页热门推荐 GET /hot
    @GetMapping("/hot")
    public Result<List<Snack>> hot(){
        List<Snack> hotList = snackService.getHotSnack();
        return Result.success(hotList);
    }

    // 新增零食 POST /add
    @PostMapping("/add")
    public Result<String> add(@RequestBody Snack snack){
        String uuid = java.util.UUID.randomUUID().toString();
        snack.setObjectId(uuid);
        snack.setHotValue(0);
        boolean save = snackService.save(snack);
        return save ? Result.success(uuid) : Result.fail("新增失败");
    }

    // 修改零食 POST /update
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody Snack snack){
        boolean b = snackService.updateById(snack);
        return Result.success(b);
    }

    // 删除零食 GET /delete?id=数字
    @GetMapping("/delete")
    public Result<Boolean> delete(@RequestParam Integer id){
        boolean b = snackService.removeById(id);
        return Result.success(b);
    }
 // 图片上传接口 POST /upload
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        // 校验空文件
        if (file.isEmpty()) {
            return Result.fail("上传文件不能为空");
        }

        // 生成唯一文件名（UUID+原后缀），防止重名覆盖
        String originalName = file.getOriginalFilename();
        String suffix = originalName.substring(originalName.lastIndexOf("."));
        String fileName = java.util.UUID.randomUUID() + suffix;

        // 本地保存完整路径
        String fullPath = "D:/snack_images/" + fileName;
        File destFile = new File(fullPath);
        // 目录不存在则自动创建
        if (!destFile.getParentFile().exists()) {
            destFile.getParentFile().mkdirs();
        }

        try {
            // 保存文件到本地
            file.transferTo(destFile);
            // 返回图片访问地址（模拟器用10.0.2.2访问电脑本地）
            String imageUrl = "http://10.0.2.2:8080/images/" + fileName;
            return Result.success(imageUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail("图片上传失败");
        }
    }
}
