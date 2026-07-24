package com.example.snack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

public class HealthProfileFragment extends Fragment {
    // 新增返回按钮控件
    private ImageView ivBack;
    private TextView tvHealthLevel;
    private TextView tvTotalBrowse;
    private TextView tvAvgCalorie;
    private TextView tvAvgScore;
    private TextView tvHealthTip;

    private SnackDao snackDao;
    private View rootView;

    public HealthProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_health_profile, container, false);
        snackDao = new SnackDao(getContext());
        bindView();
        initClick(); // 初始化返回按钮点击
        loadHealthData();
        return rootView;
    }

    // 绑定所有控件（新增ivBack绑定）
    private void bindView() {
        ivBack = rootView.findViewById(R.id.iv_back);
        tvHealthLevel = rootView.findViewById(R.id.tv_health_level);
        tvTotalBrowse = rootView.findViewById(R.id.tv_total_browse);
        tvAvgCalorie = rootView.findViewById(R.id.tv_avg_calorie);
        tvAvgScore = rootView.findViewById(R.id.tv_avg_score);
        tvHealthTip = rootView.findViewById(R.id.tv_health_tip);
    }

    // 左上角返回按钮点击逻辑
    private void initClick() {
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> {
                if (getActivity() != null) {
                    // 先恢复底部导航栏
                    MainActivity mainActivity = (MainActivity) getActivity();
                    mainActivity.showBottomNav();
                    // 弹出返回栈，回到我的页面
                    getActivity().getSupportFragmentManager().popBackStack();
                }
            });
        }
    }

    /**
     * 基于【收藏零食】计算健康数据，替换原浏览记录逻辑
     */
    private void loadHealthData() {
        if (!MainActivity.isUserLogin()) {
            Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            int uid = MainActivity.currentLoginUser.getUid();
            List<Snack> collectList = snackDao.getUserFavoriteList(uid);

            int total = collectList.size();
            float totalCalorie = 0;
            float totalScore = 0;

            for (Snack snack : collectList) {
                totalCalorie += snack.getCalorie();
                totalScore += StarCalculator.calculateStar(snack);
            }

            float avgCalorie = total == 0 ? 0 : totalCalorie / total;
            float avgScore = total == 0 ? 0 : totalScore / total;

            // 计算健康等级
            String level;
            String tip;
            if (avgScore >= 4.0) {
                level = "优秀";
                tip = "您收藏的零食都非常健康，饮食选择十分科学！";
            } else if (avgScore >= 3.0) {
                level = "良好";
                tip = "收藏整体偏健康，少量高糖零食可适当减少。";
            } else if (avgScore >= 2.0) {
                level = "一般";
                tip = "收藏零食热量偏高，建议多收藏坚果、原味果干类低负担零食。";
            } else {
                level = "需改善";
                tip = "收藏多为高油高糖膨化零食，长期食用不利于身体健康。";
            }

            if (getActivity() == null) return;
            float finalAvgCalorie = avgCalorie;
            float finalAvgScore = avgScore;
            String finalLevel = level;
            String finalTip = tip;
            getActivity().runOnUiThread(() -> {
                // 修改文字说明，匹配收藏逻辑
                tvTotalBrowse.setText(String.valueOf(total));
                tvTotalBrowse.setHint("收藏零食数");
                tvAvgCalorie.setText(String.format("%.1f", finalAvgCalorie));
                tvAvgScore.setText(String.format("%.1f", finalAvgScore));
                tvHealthLevel.setText(finalLevel);
                tvHealthTip.setText(finalTip);
            });
        }).start();
    }
}
