package com.example.demo.mapper;

import com.example.demo.entity.Snack;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Delete;
import java.util.List;

@Mapper
public interface SnackMapper {
    // 关键词模糊搜索，按热度降序
    @Select("SELECT * FROM snack_info WHERE name LIKE CONCAT('%',#{keyword},'%') ORDER BY hotValue DESC")
    List<Snack> searchByKeyword(@Param("keyword") String keyword);

    // 查询热度前8热门零食
    @Select("SELECT * FROM snack_info ORDER BY hotValue DESC LIMIT 8")
    List<Snack> selectHotList();

    // 根据objectId单条查询
    @Select("SELECT * FROM snack_info WHERE object_id = #{objectId}")
    Snack selectOneByObjectId(@Param("objectId") String objectId);

    // 更新热度字段
    @Update("UPDATE snack_info SET hotValue = #{hotValue} WHERE object_id = #{objectId}")
    int updateHotValue(@Param("hotValue") Integer hotValue, @Param("objectId") String objectId);

    // 新增插入
    @Insert("INSERT INTO snack_info(object_id,name,image,calorie,sugars,salt,fat,protein,category,suggest,hotValue) " +
            "VALUES(#{objectId},#{name},#{image},#{calorie},#{sugars},#{salt},#{fat},#{protein},#{category},#{suggest},#{hotValue})")
    int insert(Snack snack);

    // 修改整条数据（根据object_id）
    @Update("UPDATE snack_info SET name=#{name},image=#{image},calorie=#{calorie},sugars=#{sugars},salt=#{salt},fat=#{fat},protein=#{protein},category=#{category},suggest=#{suggest} WHERE object_id=#{objectId}")
    int update(Snack snack);

    // 根据主键id删除
    @Delete("DELETE FROM snack_info WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);
}
