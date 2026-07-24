package com.example.snack;
import java.io.Serializable;
public class Snack implements Serializable {
    private int id;
    private String name;
    private String image;
    private float calorie;
    private float sugar;
    private float fat;
    private float protein;
    private int star;
    private float carbs;
    private float sodium;
    private String objectId;
    private boolean isCollect; //true=已收藏 false=未收藏
    private String searchKey;
    private String keyword;
    private long browseTime;
    private String component; // 成分分析
    private String suggest;   // 食用建议
    public Snack() {}

    public Snack(int id, String name, String image, int calorie, int sugar, int fat, int protein, int star, float carbs, float sodium) {
        this.id = id;
        this.name = name;
        this.image = image;
        this.calorie = calorie;
        this.sugar = sugar;
        this.fat = fat;
        this.protein = protein;
        this.star = star;
        this.carbs = carbs;
        this.sodium = sodium;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name == null ? "" : name.trim();
    }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public float getCalorie() { return calorie; }
    public void setCalorie(float calorie) { this.calorie = calorie; }

    public float getSugar() { return sugar; }
    public void setSugar(float sugar) { this.sugar = sugar; }

    public float getFat() { return fat; }
    public void setFat(float fat) { this.fat = fat; }

    public float getProtein() { return protein; }
    public void setProtein(float protein) { this.protein = protein; }

    public int getStar() { return star; }
    public void setStar(int star) { this.star = star; }

    public float getCarbs() { return carbs; }
    public void setCarbs(float carbs) { this.carbs = carbs; }

    public float getSodium() { return sodium; }
    public void setSodium(float sodium) { this.sodium = sodium; }

    public String getObjectId() { return objectId; }
    public void setObjectId(String objectId) { this.objectId = objectId; }
    public boolean isCollect() {
        return isCollect;
    }
    public void setCollect(boolean collect) {
        isCollect = collect;
    }
    public String getSearchKey() {return searchKey;}
    public void setSearchKey(String searchKey) {this.searchKey = searchKey;}
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public long getBrowseTime() {
        return browseTime;
    }
    public void setBrowseTime(long browseTime) {
        this.browseTime = browseTime;
    }
    public String getComponent() {
        return component == null ? "" : component;
    }
    public void setComponent(String component) {
        this.component = component;
    }
    public String getSuggest() {
        return suggest == null ? "" : suggest;
    }
    public void setSuggest(String suggest) {
        this.suggest = suggest;
    }
}
