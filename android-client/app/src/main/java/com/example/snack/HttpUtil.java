package com.example.snack;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class HttpUtil {
    // 安卓模拟器访问本机SpringBoot固定地址
    public static final String BASE_URL = "http://10.0.2.2:8080";
    //真机访问
    //public static final String BASE_URL = "http://10.161.185.103:8080";

    // ==================== 原有GET方法 完全保留 ====================
    // GET通用请求
    public static String get(String urlStr) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setDoInput(true);

            InputStream is = conn.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            is.close();
            conn.disconnect();
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // 请求列表接口返回List<Snack>
    public static List<Snack> getSnackList(String urlStr) {
        String json = get(urlStr);
        if (json == null || json.isEmpty()) {
            return null;
        }
        return JsonUtil.parseList(json);
    }

    // 请求单条详情接口返回Snack对象
    public static Snack getSnackDetail(String urlStr) {
        String json = get(urlStr);
        if (json == null || json.isEmpty()) {
            return null;
        }
        return JsonUtil.parseSingleSnack(json);
    }

    // ==================== 新增：通用POST请求 ====================
    public static String post(String urlStr, String jsonBody) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");

            // 写入请求体
            if (jsonBody != null && !jsonBody.isEmpty()) {
                OutputStream os = conn.getOutputStream();
                os.write(jsonBody.getBytes("UTF-8"));
                os.flush();
                os.close();
            }

            // 读取响应
            InputStream is = conn.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            is.close();
            conn.disconnect();
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ==================== 新增：3个业务接口方法 ====================

    /**
     * 1. 获取用户信息
     * @param uid 用户ID
     */
    public static User getUserInfo(int uid) {
        String url = BASE_URL + "/user/info?uid=" + uid;
        String json = get(url);
        if (json == null || json.isEmpty()) return null;
        return JsonUtil.parseUser(json);
    }

    /**
     * 2. 更新用户信息（昵称、头像）
     * @param userJson 用户信息JSON字符串
     */
    public static boolean updateUserInfo(String userJson) {
        String url = BASE_URL + "/user/update";
        String result = post(url, userJson);
        return result != null && result.contains("success");
    }

    /**
     * 3. 提交意见反馈
     * @param feedbackJson 反馈内容JSON字符串
     */
    public static boolean submitFeedback(String feedbackJson) {
        String url = BASE_URL + "/feedback/submit";
        String result = post(url, feedbackJson);
        return result != null && result.contains("success");
    }

    /**
     * 4. 获取用户健康统计数据
     * @param uid 用户ID
     */
    public static String getHealthStat(int uid) {
        String url = BASE_URL + "/stat/health?uid=" + uid;
        return get(url);
    }
    /**
     * 拉取后端全部零食列表（用来同步本地缓存，解决分类筛选空白）
     */
    public static List<Snack> getAllSnackFromServer() {
        String url = BASE_URL + "/snack/all";
        return getSnackList(url);
    }
    /**
     * 拼接零食完整图片访问地址
     * @param imageFileName 数据库image字段存储的文件名（如 img_chips_01.jpg）
     * @return 完整网络URL
     */
    public static String getSnackImageUrl(String imageFileName){
        if(imageFileName == null || imageFileName.trim().isEmpty()){
            return "";
        }
        return BASE_URL + "/images/" + imageFileName;
    }
    /**
     * 上传头像文件，后端返回图片文件名，失败返回null
     */
    public static String uploadAvatar(File imgFile) {
        if (imgFile == null || !imgFile.exists()) {
            return null;
        }
        try {
            URL url = new URL(BASE_URL + "/upload/avatar");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setDoInput(true);
            conn.setDoOutput(true);

            String boundary = "----AndroidUploadBoundary123456";
            conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);

            OutputStream os = conn.getOutputStream();
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8));

            // 文件参数头
            writer.write("--" + boundary + "\r\n");
            writer.write("Content-Disposition: form-data; name=\"avatar\"; filename=\"" + imgFile.getName() + "\"\r\n");
            writer.write("Content-Type:image/jpeg\r\n\r\n");
            writer.flush();

            // 写入图片字节流
            FileInputStream fis = new FileInputStream(imgFile);
            byte[] buffer = new byte[1024];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            fis.close();

            os.write("\r\n".getBytes(StandardCharsets.UTF_8));
            writer.write("--" + boundary + "--\r\n");
            writer.flush();

            // 读取后端返回
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                InputStream is = conn.getInputStream();
                BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                br.close();
                is.close();
                JSONObject json = new JSONObject(sb.toString());
                return json.getString("data");
            }
            conn.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}