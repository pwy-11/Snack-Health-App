package com.example.snack;

import android.app.Activity;
import android.app.AlertDialog;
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
import androidx.fragment.app.FragmentTransaction;

import java.util.List;

public class MineFragment extends Fragment {
    private ImageView ivAvatar;
    private TextView tvUsername;
    private TextView tvCountInfo;

    // 功能菜单项
    private MenuItemView viewHealthProfile;
    private MenuItemView viewClearCache;
    private MenuItemView viewEditProfile;
    private MenuItemView viewSetting;
    private MenuItemView viewFeedback;
    private MenuItemView viewAbout;
    private MenuItemView viewLogout;
    private View rootView;

    private SnackDao snackDao;

    public MineFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mine, container, false);
        rootView = inflater.inflate(R.layout.fragment_mine, container, false);
        snackDao = new SnackDao(getContext());
        bindView(view);
        return view;
    }

    private void bindView(View view) {
        ivAvatar = view.findViewById(R.id.iv_avatar);
        tvUsername = view.findViewById(R.id.tv_username);
        tvCountInfo = view.findViewById(R.id.tv_count_info);

        // 绑定所有菜单项
        viewHealthProfile = view.findViewById(R.id.view_health_profile);
        viewClearCache = view.findViewById(R.id.view_clear_cache);
        viewEditProfile = view.findViewById(R.id.view_edit_profile);
        viewSetting = view.findViewById(R.id.view_setting);
        viewFeedback = view.findViewById(R.id.view_feedback);
        viewAbout = view.findViewById(R.id.view_about);
        viewLogout = view.findViewById(R.id.view_logout);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindMenuClick();
        refreshUserData();
    }

    private void bindMenuClick() {
        // 用户卡片点击：跳转编辑资料
        rootView.findViewById(R.id.layout_user).setOnClickListener(v -> {
            if (!checkLogin()) return;
            // 改用 jumpToDetail 支持返回
            ((MainActivity) getActivity()).jumpToDetail(new EditProfileFragment());
        });

        // 我的健康档案
        viewHealthProfile.setOnClickListener(v -> {
            if (!checkLogin()) return;
            ((MainActivity) getActivity()).jumpToDetail(new HealthProfileFragment());
        });

        // 清除缓存（无页面跳转，无需修改）
        viewClearCache.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("清除缓存")
                    .setMessage("确定清除所有零食缓存？收藏与浏览记录不会删除")
                    .setPositiveButton("确认", (dialog, which) -> {
                        new Thread(() -> {
                            snackDao.clearAllCache();
                            if (getActivity() == null) return;
                            getActivity().runOnUiThread(() ->
                                    Toast.makeText(getContext(), "缓存清除成功", Toast.LENGTH_SHORT).show());
                        }).start();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        // 编辑个人资料
        viewEditProfile.setOnClickListener(v -> {
            if (!checkLogin()) return;
            ((MainActivity) getActivity()).jumpToDetail(new EditProfileFragment());
        });

        // 系统设置
        viewSetting.setOnClickListener(v -> {
            ((MainActivity) getActivity()).jumpToDetail(new SettingsFragment());
        });

        // 意见反馈
        viewFeedback.setOnClickListener(v -> {
            ((MainActivity) getActivity()).jumpToDetail(new FeedbackFragment());
        });

        // 关于我们
        viewAbout.setOnClickListener(v -> {
            ((MainActivity) getActivity()).jumpToDetail(new AboutFragment());
        });

        // 退出登录（弹窗逻辑，无需修改）
        viewLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("退出登录")
                    .setMessage("确定退出当前账号？")
                    .setPositiveButton("退出", (dialog, which) -> {
                        Activity act = getActivity();
                        if (act != null) {
                            ((MainActivity) act).logout();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
    }

    /**
     * 统一登录校验，减少重复代码
     */
    private boolean checkLogin() {
        if (!MainActivity.isUserLogin()) {
            Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    /**
     * 统一页面跳转方法
     */
    private void switchFragment(Fragment fragment) {
        Activity activity = getActivity();
        if (activity == null) return;
        MainActivity main = (MainActivity) activity;
        FragmentTransaction ft = main.getSupportFragmentManager().beginTransaction();
        ft.replace(R.id.fragment_container, fragment);
        ft.addToBackStack(null); // 加入返回栈，支持点返回回到我的页面
        ft.commit();
    }

    /**
     * 刷新用户数据：子线程查询，主线程更新UI
     */
    private void refreshUserData() {
        if (!MainActivity.isUserLogin()) {
            tvUsername.setText("未登录");
            tvCountInfo.setText("收藏：0 浏览：0");
            return;
        }
        User freshUser = SPUtils.getLoginUser(getContext());
        if(freshUser == null){
            freshUser = MainActivity.currentLoginUser;
        }else{
            MainActivity.currentLoginUser = freshUser;
        }
        final User finalUser = freshUser;
        new Thread(() -> {
            int favCount = 0;
            int historyCount = 0;
            String username = "";
            try {
                int loginUid = MainActivity.currentLoginUser.getUid();
                List<Snack> favList = snackDao.getUserFavoriteList(loginUid);
                List<Snack> historyList = snackDao.getUserHistoryList(loginUid);
                favCount = favList.size();
                historyCount = historyList.size();
                username = MainActivity.currentLoginUser.getUsername();
            } catch (Exception e) {
                e.printStackTrace();
            }

            final String finalUsername = username;
            final int finalFavCount = favCount;
            final int finalHistoryCount = historyCount;
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                tvUsername.setText(finalUsername);
                tvCountInfo.setText(getString(R.string.count_format, finalFavCount, finalHistoryCount));
                String avatarFileName = finalUser.getAvatarUrl();
                if(avatarFileName != null && !avatarFileName.isBlank()){
                    String fullUrl = HttpUtil.BASE_URL + "/images/" + avatarFileName;
                    NetImageUtil.loadImage(fullUrl, ivAvatar, R.drawable.default_avatar);
                }else{
                    ivAvatar.setImageResource(R.drawable.default_avatar);
                }
            });
        }).start();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            refreshUserData();
        }
    }
}