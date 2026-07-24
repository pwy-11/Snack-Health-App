package com.example.snack;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class JsonUtil {

    // 解析后端返回的零食列表 /search /hot
    public static List<Snack> parseList(String jsonStr){
        List<Snack> list = new ArrayList<>();
        if (jsonStr == null || jsonStr.isBlank()) {
            return list;
        }
        try{
            JSONObject root = new JSONObject(jsonStr);
            int code = root.optInt("code", -1);
            // 后端成功码200
            if (code != 200) {
                return list;
            }
            // 后端data数组
            JSONArray dataArr = root.getJSONArray("data");

            for(int i = 0; i < dataArr.length(); i++){
                JSONObject obj = dataArr.getJSONObject(i);
                Snack snack = new Snack();
                // 后端主键id
                snack.setId(obj.optInt("id", 0));
                snack.setObjectId(obj.optString("objectId",""));
                snack.setName(obj.optString("name",""));
                snack.setImage(obj.optString("image",""));

                // 营养字段
                snack.setCalorie((float)obj.optDouble("calorie", 0));
                snack.setFat((float)obj.optDouble("fat", 0));
                snack.setSugar((float)obj.optDouble("sugar", 0));
                snack.setCarbs((float)obj.optDouble("carbs", 0));
                snack.setProtein((float)obj.optDouble("protein", 0));
                snack.setSodium((float)obj.optDouble("sodium", 0));

                // 成分、食用建议
                snack.setComponent(obj.optString("component", ""));
                snack.setSuggest(obj.optString("suggest", ""));

                // 自动计算星级
                snack.setStar(StarCalculator.calculateStar(snack));
                list.add(snack);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return list;
    }

    // 解析单条零食详情 /detail 接口
    public static Snack parseSingleSnack(String jsonStr){
        if (jsonStr == null || jsonStr.isBlank()) {
            return null;
        }
        try{
            JSONObject root = new JSONObject(jsonStr);
            int code = root.optInt("code", -1);
            if (code != 200) {
                return null;
            }
            JSONObject dataObj = root.getJSONObject("data");
            Snack snack = new Snack();
            snack.setId(dataObj.optInt("id", 0));
            snack.setObjectId(dataObj.optString("objectId",""));
            snack.setName(dataObj.optString("name",""));
            snack.setImage(dataObj.optString("image",""));
            snack.setCalorie((float)dataObj.optDouble("calorie", 0));
            snack.setFat((float)dataObj.optDouble("fat", 0));
            snack.setSugar((float)dataObj.optDouble("sugar", 0));
            snack.setCarbs((float)dataObj.optDouble("carbs", 0));
            snack.setProtein((float)dataObj.optDouble("protein", 0));
            snack.setSodium((float)dataObj.optDouble("sodium", 0));
            snack.setComponent(dataObj.optString("component", ""));
            snack.setSuggest(dataObj.optString("suggest", ""));
            snack.setStar(StarCalculator.calculateStar(snack));
            return snack;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 解析用户信息接口返回
     * 适配后端统一格式：{code:200, data:{uid, username...}}
     */
    public static User parseUser(String jsonStr) {
        if (jsonStr == null || jsonStr.isBlank()) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(jsonStr);
            int code = root.optInt("code", -1);
            if (code != 200) {
                return null;
            }
            JSONObject dataObj = root.getJSONObject("data");
            User user = new User();
            user.setUid(dataObj.optInt("uid", 0));
            user.setUsername(dataObj.optString("username", ""));
            return user;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 对象转JSON字符串（支持 User、Feedback 等实体）
     * 保持原生 org.json 风格，无需引入第三方库
     */
    public static String toJson(Object obj) {
        try {
            JSONObject json = new JSONObject();
            if (obj instanceof User) {
                User user = (User) obj;
                json.put("uid", user.getUid());
                json.put("username", user.getUsername());
                json.put("password", user.getPassword());
            } else if (obj instanceof Feedback) {
                Feedback feedback = (Feedback) obj;
                json.put("uid", feedback.getUid());
                json.put("content", feedback.getContent());
                json.put("contact", feedback.getContact());
            }
            return json.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "{}";
        }
    }
}