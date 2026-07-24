package com.example.snack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    private MenuItemView viewNightMode;
    private MenuItemView viewFontSize;
    private MenuItemView viewPushSwitch;
    // 新增全局根布局变量
    private View rootView;
    private ImageView ivBack;

    public SettingsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_settings, container, false);
        bindView(rootView);
        initClick();
        return rootView;
    }

    private void bindView(View view) {
        viewNightMode = view.findViewById(R.id.view_night_mode);
        viewFontSize = view.findViewById(R.id.view_font_size);
        viewPushSwitch = view.findViewById(R.id.view_push_switch);
        ivBack = view.findViewById(R.id.iv_back);
    }

    private void initClick() {
        // 深色模式选择
        viewNightMode.setOnClickListener(v -> showNightModeDialog());

        // 字体大小选择
        viewFontSize.setOnClickListener(v -> showFontSizeDialog());

        // 推送开关
        viewPushSwitch.setOnClickListener(v -> {
            boolean current = SPUtils.getBoolean(getContext(), SPUtils.KEY_PUSH_ENABLE, true);
            SPUtils.putBoolean(getContext(), SPUtils.KEY_PUSH_ENABLE, !current);
            Toast.makeText(getContext(), !current ? "推送已开启" : "推送已关闭", Toast.LENGTH_SHORT).show();
        });

        // 隐私政策、用户协议 修复此处
        rootView.findViewById(R.id.view_privacy).setOnClickListener(v ->
                Toast.makeText(getContext(), "隐私政策", Toast.LENGTH_SHORT).show());
        rootView.findViewById(R.id.view_agreement).setOnClickListener(v ->
                Toast.makeText(getContext(), "用户协议", Toast.LENGTH_SHORT).show());

        // 顶部返回按钮点击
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
     * 深色模式选择弹窗
     */
    private void showNightModeDialog() {
        String[] items = {"跟随系统", "浅色模式", "深色模式"};
        int currentMode = SPUtils.getInt(getContext(), SPUtils.KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        int checked = 0;
        switch (currentMode) {
            case AppCompatDelegate.MODE_NIGHT_NO: checked = 1; break;
            case AppCompatDelegate.MODE_NIGHT_YES: checked = 2; break;
            default: checked = 0; break;
        }

        new AlertDialog.Builder(getContext())
                .setTitle("选择深色模式")
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    int mode;
                    switch (which) {
                        case 1: mode = AppCompatDelegate.MODE_NIGHT_NO; break;
                        case 2: mode = AppCompatDelegate.MODE_NIGHT_YES; break;
                        default: mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM; break;
                    }
                    if (getActivity() != null) {
                        ((MainActivity) getActivity()).switchNightMode(mode);
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 字体大小选择弹窗
     */
    private void showFontSizeDialog() {
        String[] items = {"小", "标准", "大", "超大"};
        float currentScale = SPUtils.getFloat(getContext(), SPUtils.KEY_FONT_SCALE, 1.0f);
        int checked = 1;
        if (currentScale <= 0.85f) checked = 0;
        else if (currentScale <= 1.0f) checked = 1;
        else if (currentScale <= 1.15f) checked = 2;
        else checked = 3;

        new AlertDialog.Builder(getContext())
                .setTitle("选择字体大小")
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    float scale;
                    switch (which) {
                        case 0: scale = 0.85f; break;
                        case 2: scale = 1.15f; break;
                        case 3: scale = 1.3f; break;
                        default: scale = 1.0f; break;
                    }
                    if (getActivity() != null) {
                        ((MainActivity) getActivity()).switchFontSize(scale);
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}