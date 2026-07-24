package com.example.snack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class DetailFragment extends Fragment{
    private ImageView ivBack;
    private ImageView ivSnackImage;
    private TextView tvStarScore;
    private RatingBar ratingBar;

    private NutritionItemView itemCalorie, itemFat, itemCarbs, itemSugar, itemProtein, itemSodium;

    private ImageView ivCollect;
    private SnackDao snackDao;
    private Snack currentSnack;
    private TextView tvSnackName;
    private TextView tvComponent;
    private TextView tvSuggest;

    // NRV基准值
    private static final float NRV_CALORIE = 2000f;
    private static final float NRV_FAT = 60f;
    private static final float NRV_SUGAR = 50f;
    private static final float NRV_CARBS = 300f;
    private static final float NRV_SODIUM = 2000f;
    private static final float NRV_PROTEIN = 60f;

    public DetailFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detail, container, false);
        snackDao = new SnackDao(getContext());
        bindViews(view);
        bindBackClick();

        if (getArguments() == null) {
            Toast.makeText(getContext(), R.string.data_error, Toast.LENGTH_SHORT).show();
            if (getActivity() != null) getActivity().onBackPressed();
            return view;
        }
        currentSnack = (Snack) getArguments().getSerializable("snack");
        if (currentSnack == null) {
            Toast.makeText(getContext(), R.string.data_error, Toast.LENGTH_SHORT).show();
            if (getActivity() != null) getActivity().onBackPressed();
            return view;
        }

        // 先渲染本地缓存数据
        showSnackInfo(currentSnack);
        String initImg = currentSnack.getImage();
        if(initImg == null || initImg.isBlank()){
            ivSnackImage.setImageResource(R.drawable.default_snack_img);
        }else{
            String fullInitUrl = HttpUtil.getSnackImageUrl(initImg);
            NetImageUtil.loadImage(fullInitUrl, ivSnackImage, R.drawable.default_snack_img);
        }

        saveBrowseHistory(currentSnack);
        initCollectBtn();
        // 有网络则请求后端最新详情
        if (NetUtil.isNetworkAvailable(getContext())) {
            requestNetData(currentSnack.getObjectId());
        }
        return view;
    }

    private void bindViews(View view) {
        ivBack = view.findViewById(R.id.iv_back);
        ivSnackImage = view.findViewById(R.id.iv_snack_image);
        tvStarScore = view.findViewById(R.id.tv_star_score);
        ratingBar = view.findViewById(R.id.rating_bar);
        ivCollect = view.findViewById(R.id.iv_collect);
        tvSnackName = view.findViewById(R.id.tv_snack_name);

        itemCalorie = view.findViewById(R.id.item_calorie);
        itemFat = view.findViewById(R.id.item_fat);
        itemCarbs = view.findViewById(R.id.item_carbs);
        itemSugar = view.findViewById(R.id.item_sugar);
        itemProtein = view.findViewById(R.id.item_protein);
        itemSodium = view.findViewById(R.id.item_sodium);
        tvComponent = view.findViewById(R.id.tv_component);
        tvSuggest = view.findViewById(R.id.tv_suggest);
    }

    private void bindBackClick() {
        ivBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });
    }

    private void saveBrowseHistory(Snack snack) {
        if (!MainActivity.isUserLogin() || snack == null) return;
        if (snack.getId() <= 0) {
            snack.setId(1000 + (int) (Math.random() * 9000));
        }
        snack.setBrowseTime(System.currentTimeMillis());
        // 去重：同一条零食只保留最新浏览记录
        snackDao.deleteHistoryByObjectId(snack.getObjectId(), MainActivity.currentLoginUser.getUid());
        snackDao.addHistory(snack, MainActivity.currentLoginUser.getUid());
    }

    private void requestNetData(String objectId) {
        new Thread(() -> {
            try {
                String url = HttpUtil.BASE_URL + "/detail?objectId=" + objectId;
                Snack netSnack = HttpUtil.getSnackDetail(url);

                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    if (netSnack != null) {
                        // 更新当前对象完整数据
                        currentSnack.setObjectId(netSnack.getObjectId());
                        currentSnack.setName(netSnack.getName());
                        currentSnack.setImage(netSnack.getImage());
                        currentSnack.setCalorie(netSnack.getCalorie());
                        currentSnack.setFat(netSnack.getFat());
                        currentSnack.setSugar(netSnack.getSugar());
                        currentSnack.setCarbs(netSnack.getCarbs());
                        currentSnack.setProtein(netSnack.getProtein());
                        currentSnack.setSodium(netSnack.getSodium());
                        currentSnack.setComponent(netSnack.getComponent());
                        currentSnack.setSuggest(netSnack.getSuggest());

                        // 更新本地缓存
                        snackDao.addCache(currentSnack);
                        // 刷新UI
                        showSnackInfo(currentSnack);
                        String fullImgUrl = HttpUtil.getSnackImageUrl(currentSnack.getImage());
                        NetImageUtil.loadImage(fullImgUrl, ivSnackImage, R.drawable.default_snack_img);
                        refreshCollectIcon();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                // 网络异常不弹窗打断用户，保留本地数据
            }
        }).start();
    }

    private void initCollectBtn() {
        refreshCollectIcon();
        ivCollect.setOnClickListener(v -> {
            ivCollect.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100)
                    .withEndAction(() -> ivCollect.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                    .start();
            toggleCollect();
        });
    }

    private void toggleCollect() {
        if (!MainActivity.isUserLogin()) {
            Toast.makeText(getContext(), "请先登录后收藏", Toast.LENGTH_SHORT).show();
            return;
        }
        int loginUid = MainActivity.currentLoginUser.getUid();
        String objId = currentSnack.getObjectId();
        if (snackDao.isFavorite(objId, loginUid)) {
            snackDao.deleteFavorite(objId, loginUid);
            Toast.makeText(getContext(), R.string.collect_cancel, Toast.LENGTH_SHORT).show();
        } else {
            snackDao.addFavorite(currentSnack, loginUid);
            Toast.makeText(getContext(), R.string.collect_success, Toast.LENGTH_SHORT).show();
        }
        refreshCollectIcon();
    }

    private void refreshCollectIcon() {
        if (!MainActivity.isUserLogin()) {
            ivCollect.setImageResource(android.R.drawable.btn_star_big_off);
            return;
        }
        int loginUid = MainActivity.currentLoginUser.getUid();
        String objId = currentSnack.getObjectId();
        boolean isFav = snackDao.isFavorite(objId, loginUid);
        ivCollect.setImageResource(isFav ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
    }

    private void showSnackInfo(Snack snack) {
        if (snack == null) return;

        // 名称
        tvSnackName.setText(snack.getName() == null ? "未知零食" : snack.getName());

        // 星级评分
        int star = StarCalculator.calculateStar(snack);
        ratingBar.setRating(star);
        tvStarScore.setText(getString(R.string.score_text, star));

        // 营养数值 + 每日占比
        float cal = Math.max(0, snack.getCalorie());
        float fat = Math.max(0, snack.getFat());
        float carb = Math.max(0, snack.getCarbs());
        float sug = Math.max(0, snack.getSugar());
        float pro = Math.max(0, snack.getProtein());
        float sod = Math.max(0, snack.getSodium());

        itemCalorie.setNutValue(String.format("%.1f kcal", cal));
        itemCalorie.setNutRatio("占每日 " + getRatioText(cal, NRV_CALORIE));

        itemFat.setNutValue(String.format("%.1f g", fat));
        itemFat.setNutRatio("占每日 " + getRatioText(fat, NRV_FAT));

        itemCarbs.setNutValue(String.format("%.1f g", carb));
        itemCarbs.setNutRatio("占每日 " + getRatioText(carb, NRV_CARBS));

        itemSugar.setNutValue(String.format("%.1f g", sug));
        itemSugar.setNutRatio("占每日 " + getRatioText(sug, NRV_SUGAR));

        itemProtein.setNutValue(String.format("%.1f g", pro));
        itemProtein.setNutRatio("占每日 " + getRatioText(pro, NRV_PROTEIN));

        itemSodium.setNutValue(String.format("%.1f mg", sod));
        itemSodium.setNutRatio("占每日 " + getRatioText(sod, NRV_SODIUM));

        // 成分分析
        String componentText = snack.getComponent();
        if (componentText == null || componentText.trim().isEmpty()) {
            tvComponent.setText("暂无成分信息");
        } else {
            tvComponent.setText(componentText);
        }

       // 食用建议
        String suggestText = snack.getSuggest();
        if (suggestText == null || suggestText.trim().isEmpty()) {
            tvSuggest.setText("暂无食用建议");
        } else {
            tvSuggest.setText(suggestText);
        }
    }

    /**
     * 计算占比百分比，返回格式化文本
     */
    private String getRatioText(float value, float nrv) {
        if (value <= 0) return "0%";
        int ratio = Math.round(value / nrv * 100);
        return ratio + "%";
    }
}