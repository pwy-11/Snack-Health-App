package com.example.demo.entity;

// 删掉全部 com.baomidou.mybatisplus 相关导入
public class Snack {
    private Integer id;
    private String objectId;
    private String name;
    private String image;
    private Float calorie;
    private Float sugar;
    private Float fat;
    private Float protein;
    private Float carbs;
    private Float sodium;
    private String component;
    private String suggest;
    private Integer hotValue;
    private String keyword;

    public Snack() {}

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getObjectId() {
        return objectId;
    }
    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getImage() {
        return image;
    }
    public void setImage(String image) {
        this.image = image;
    }
    public Float getCalorie() {
        return calorie;
    }
    public void setCalorie(Float calorie) {
        this.calorie = calorie;
    }
    public Float getSugar() {
        return sugar;
    }
    public void setSugar(Float sugar) {
        this.sugar = sugar;
    }
    public Float getFat() {
        return fat;
    }
    public void setFat(Float fat) {
        this.fat = fat;
    }
    public Float getProtein() {
        return protein;
    }
    public void setProtein(Float protein) {
        this.protein = protein;
    }
    public Float getCarbs() {
        return carbs;
    }
    public void setCarbs(Float carbs) {
        this.carbs = carbs;
    }
    public Float getSodium() {
        return sodium;
    }
    public void setSodium(Float sodium) {
        this.sodium = sodium;
    }
    public String getComponent() {
        return component;
    }
    public void setComponent(String component) {
        this.component = component;
    }
    public String getSuggest() {
        return suggest;
    }
    public void setSuggest(String suggest) {
        this.suggest = suggest;
    }
    public Integer getHotValue() {
        return hotValue;
    }
    public void setHotValue(Integer hotValue) {
        this.hotValue = hotValue;
    }
    public String getKeyword() {
        return keyword;
    }
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}