package com.example.demo.service;

import com.example.demo.entity.Snack;
import java.util.List;

// 删除 import com.baomidou.mybatisplus.extension.service.IService;
// 不再继承 IService<Snack>
public interface SnackService {

    List<Snack> searchSnack(String keyword);

    List<Snack> getHotSnack();

    Snack getDetailByObjectId(String objectId);

    // 新增：新增零食
    boolean save(Snack snack);

    // 新增：根据objectId修改
    boolean updateById(Snack snack);

    // 新增：根据主键id删除
    boolean removeById(Integer id);
}