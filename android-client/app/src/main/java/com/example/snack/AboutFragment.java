package com.example.snack;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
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

public class AboutFragment extends Fragment {
    private TextView tvVersion;
    private ImageView ivBack;
    private View rootView;

    public AboutFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_about, container, false);
        bindView();
        initClick();
        initVersionText();
        return rootView;
    }

    // 绑定所有控件
    private void bindView() {
        tvVersion = rootView.findViewById(R.id.tv_version);
        ivBack = rootView.findViewById(R.id.iv_back);
    }

    // 加载版本号
    private void initVersionText() {
        try {
            PackageInfo info = requireContext().getPackageManager().getPackageInfo(requireContext().getPackageName(), 0);
            tvVersion.setText("版本 " + info.versionName);
        } catch (PackageManager.NameNotFoundException e) {
            tvVersion.setText("版本 1.0.0");
        }
    }

    // 统一点击事件
    private void initClick() {
        // 顶部返回箭头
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

        // 功能介绍
        View viewFeedback = rootView.findViewById(R.id.view_feedback);
        if (viewFeedback != null) {
            viewFeedback.setOnClickListener(v ->
                    Toast.makeText(getContext(), "功能介绍", Toast.LENGTH_SHORT).show());
        }

        // 给我们评分
        View viewRate = rootView.findViewById(R.id.view_about);
        if (viewRate != null) {
            viewRate.setOnClickListener(v ->
                    Toast.makeText(getContext(), "前往应用商店评分", Toast.LENGTH_SHORT).show());
        }
    }
}
