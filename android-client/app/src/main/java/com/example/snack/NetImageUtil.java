package com.example.snack;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class NetImageUtil {
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> memoryCache;

    static {
        long maxMemory = Runtime.getRuntime().maxMemory();
        int cacheSize = (int) (maxMemory / 8);
        memoryCache = new LruCache<String, Bitmap>(cacheSize) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount();
            }
        };
    }

    public static void loadImage(final String imgUrl, final ImageView ivTarget) {
        loadImage(imgUrl, ivTarget, R.drawable.default_snack_img);
    }

    public static void loadImage(final String imgUrl, final ImageView ivTarget, final int placeholderRes) {
        // 1. 空地址直接切主线程显示占位图
        if (imgUrl == null || imgUrl.trim().isEmpty() || !imgUrl.startsWith("http")) {
            mainHandler.post(() -> ivTarget.setImageResource(placeholderRes));
            return;
        }

        // 2. 缓存命中逻辑：必须切主线程更新ImageView
        Bitmap cacheBitmap = memoryCache.get(imgUrl);
        if (cacheBitmap != null && !cacheBitmap.isRecycled()) {
            mainHandler.post(() -> ivTarget.setImageBitmap(cacheBitmap));
            return;
        }

        // 3. 先显示占位图（主线程安全）
        mainHandler.post(() -> ivTarget.setImageResource(placeholderRes));

        // 4. 异步网络加载
        new Thread(() -> {
            Bitmap bitmap = null;
            HttpURLConnection conn = null;
            try {
                URL url = new URL(imgUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestMethod("GET");
                conn.connect();

                if (conn.getResponseCode() == 200) {
                    InputStream is = conn.getInputStream();
                    // 一次性读取全部字节，解决流只能读一次的bug
                    byte[] imageBytes = readStreamToBytes(is);
                    if (imageBytes != null && imageBytes.length > 0) {
                        // 统一用72dp宽高（你的item图片固定72dp），不再依赖控件实时宽高
                        bitmap = decodeSampledBitmap(imageBytes, dp2px(72), dp2px(72));
                        if (bitmap != null) {
                            memoryCache.put(imgUrl, bitmap);
                        }
                    }
                    is.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (conn != null) conn.disconnect();
            }

            // 主线程更新图片
            final Bitmap finalBitmap = bitmap;
            mainHandler.post(() -> {
                if (finalBitmap != null) {
                    ivTarget.setImageBitmap(finalBitmap);
                } else {
                    ivTarget.setImageResource(placeholderRes);
                }
            });
        }).start();
    }

    // 固定尺寸解码，传入字节数组，避免流重复读取失效
    private static Bitmap decodeSampledBitmap(byte[] data, int reqWidth, int reqHeight) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, options);
            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeByteArray(data, 0, data.length, options);
        } catch (Exception e) {
            return null;
        }
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    // 输入流转完整字节数组
    private static byte[] readStreamToBytes(InputStream is) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = is.read(buffer)) != -1) {
            bos.write(buffer, 0, len);
        }
        byte[] result = bos.toByteArray();
        bos.close();
        return result;
    }

    // dp转px，固定图片尺寸72dp，消除控件测量为0的bug
    private static int dp2px(int dpValue) {
        final float scale = android.content.res.Resources.getSystem().getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }
}