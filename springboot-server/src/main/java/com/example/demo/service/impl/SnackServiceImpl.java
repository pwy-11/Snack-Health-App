package com.example.demo.service.impl;

import com.example.demo.entity.Snack;
import com.example.demo.mapper.SnackMapper;
import com.example.demo.service.SnackService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SnackServiceImpl implements SnackService {
	@Autowired
	private SnackMapper snackMapper;

    @Override
    public List<Snack> searchSnack(String keyword) {
        if(keyword == null || keyword.trim().isEmpty()){
            return snackMapper.selectHotList();
        }
        return snackMapper.searchByKeyword(keyword);
    }

    @Override
    public List<Snack> getHotSnack() {
        return snackMapper.selectHotList();
    }

    @Override
    @Transactional
    public Snack getDetailByObjectId(String objectId) {
        Snack snack = snackMapper.selectOneByObjectId(objectId);
        if(snack != null){
            snack.setHotValue(snack.getHotValue() + 1);
            snackMapper.updateHotValue(snack.getHotValue(), snack.getObjectId());
        }
        return snack;
    }

    // 新增：新增
    @Override
    @Transactional
    public boolean save(Snack snack) {
        return snackMapper.insert(snack) > 0;
    }

    // 新增：修改
    @Override
    @Transactional
    public boolean updateById(Snack snack) {
        return snackMapper.update(snack) > 0;
    }

    // 新增：删除
    @Override
    @Transactional
    public boolean removeById(Integer id) {
        return snackMapper.deleteById(id) > 0;
    }
}
