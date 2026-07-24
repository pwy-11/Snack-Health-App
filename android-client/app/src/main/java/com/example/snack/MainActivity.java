package com.example.snack;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {
    // 全局登录用户
    public static User currentLoginUser = null;

    private Fragment currentFragment;
    private View bottomNav;
    private View navHome, navCollect, navHistory, navMine;

    // 主Tab Fragment缓存，避免重复创建
    private HomeFragment homeFragment;
    private CollectFragment collectFragment;
    private HistoryFragment historyFragment;
    private MineFragment mineFragment;

    private static final String KEY_CURRENT_TAB = "current_tab";
    private int currentTabIndex = 0; // 0=首页 1=收藏 2=历史 3=我的

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // ==================== 新增：启动时先应用主题和字体，必须在 super.onCreate 之前 ====================
        SPUtils.initAppTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 绑定控件
        bottomNav = findViewById(R.id.bottom_nav);
        navHome = findViewById(R.id.nav_home);
        navCollect = findViewById(R.id.nav_collect);
        navHistory = findViewById(R.id.nav_history);
        navMine = findViewById(R.id.nav_mine);

        // 恢复Activity重建前的页面状态
        if (savedInstanceState != null) {
            currentTabIndex = savedInstanceState.getInt(KEY_CURRENT_TAB, 0);
            // 恢复缓存的Fragment实例
            homeFragment = (HomeFragment) getSupportFragmentManager().findFragmentByTag("home");
            collectFragment = (CollectFragment) getSupportFragmentManager().findFragmentByTag("collect");
            historyFragment = (HistoryFragment) getSupportFragmentManager().findFragmentByTag("history");
            mineFragment = (MineFragment) getSupportFragmentManager().findFragmentByTag("mine");
        }

        // 自动登录：读取本地保存的登录状态
        if (currentLoginUser == null) {
            currentLoginUser = LoginFragment.getLocalLoginUser(this);
        }

        // 初始化页面
        if (currentLoginUser == null) {
            jumpToLogin();
        } else {
            switchTab(currentTabIndex);
        }

        // 底部导航点击事件
        navHome.setOnClickListener(v -> switchTab(0));
        navCollect.setOnClickListener(v -> switchTab(1));
        navHistory.setOnClickListener(v -> switchTab(2));
        navMine.setOnClickListener(v -> switchTab(3));

        // 系统返回键处理
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    // 返回上一页（详情页返回）
                    showBottomNav();
                    getSupportFragmentManager().popBackStack();
                    // 返回后同步当前Fragment为当前Tab
                    updateCurrentFragmentAfterBack();
                } else {
                    // 主Tab直接退出应用
                    finish();
                }
            }
        });
    }

    // ==================== 新增：全局字体大小适配 ====================
    @Override
    public android.content.res.Resources getResources() {
        android.content.res.Resources res = super.getResources();
        Configuration config = res.getConfiguration();
        // 读取本地保存的字体缩放比例，默认1.0（标准大小）
        float fontScale = SPUtils.getFloat(this, SPUtils.KEY_FONT_SCALE, 1.0f);
        if (config.fontScale != fontScale) {
            config.fontScale = fontScale;
            res.updateConfiguration(config, res.getDisplayMetrics());
        }
        return res;
    }

    // ==================== 新增：对外公开方法-切换夜间模式 ====================
    public void switchNightMode(int mode) {
        int currentMode = androidx.appcompat.app.AppCompatDelegate.getDefaultNightMode();
        if (currentMode == mode) return;
        // 保存设置
        SPUtils.putInt(this, SPUtils.KEY_NIGHT_MODE, mode);
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode);
        // 重建Activity使主题生效
        recreate();
    }

    // ==================== 新增：对外公开方法-切换字体大小 ====================
    public void switchFontSize(float scale) {
        SPUtils.putFloat(this, SPUtils.KEY_FONT_SCALE, scale);
        recreate();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // 保存当前Tab位置，重建时恢复
        outState.putInt(KEY_CURRENT_TAB, currentTabIndex);
    }

    // ===================== 对外公开方法（完全兼容原有调用） =====================

    /**
     * 判断是否登录
     */
    public static boolean isUserLogin() {
        return currentLoginUser != null;
    }

    /**
     * 切换底部主Tab（保留原有方法名，完全兼容）
     */
    public void switchFragment(Fragment fragment) {
        if (fragment instanceof HomeFragment) {
            switchTab(0);
        } else if (fragment instanceof CollectFragment) {
            switchTab(1);
        } else if (fragment instanceof HistoryFragment) {
            switchTab(2);
        } else if (fragment instanceof MineFragment) {
            switchTab(3);
        } else {
            // 非主Tab页面，走原有替换逻辑（兼容特殊场景）
            replaceFragment(fragment, false);
        }
    }

    /**
     * 跳转详情页（隐藏底部导航，加入返回栈，完全兼容）
     */
    public void jumpToDetail(Fragment detailFragment) {
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.replace(R.id.fragment_container, detailFragment);
        ft.addToBackStack(null);
        ft.commitAllowingStateLoss();
        hideBottomNav();
    }

    /**
     * 跳转登录页面（完全兼容）
     */
    public void jumpToLogin() {
        // 清空返回栈，避免登录页按返回回到之前页面
        getSupportFragmentManager().popBackStackImmediate(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        replaceFragment(new LoginFragment(), false);
        hideBottomNav();
    }

    /**
     * 退出登录（清空本地状态+返回栈，逻辑闭环）
     */
    public void logout() {
        currentLoginUser = null;
        // 清除本地保存的登录状态
        LoginFragment.clearLoginState(this);
        // 清空Fragment缓存
        homeFragment = null;
        collectFragment = null;
        historyFragment = null;
        mineFragment = null;
        jumpToLogin();
    }

    public void showBottomNav() {
        if (bottomNav != null) {
            bottomNav.setVisibility(View.VISIBLE);
        }
    }

    public void hideBottomNav() {
        if (bottomNav != null) {
            bottomNav.setVisibility(View.GONE);
        }
    }

    // ===================== 内部工具方法 =====================

    /**
     * 切换主Tab核心逻辑：hide/show保活，不重建页面
     */
    private void switchTab(int index) {
        if (index < 0 || index > 3) return;
        currentTabIndex = index;
        updateNavSelectedState(index);

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);

        // 先隐藏当前Fragment
        if (currentFragment != null) {
            ft.hide(currentFragment);
        }

        Fragment targetFragment;
        String tag;
        switch (index) {
            case 1:
                if (collectFragment == null) {
                    collectFragment = new CollectFragment();
                    ft.add(R.id.fragment_container, collectFragment, "collect");
                }
                targetFragment = collectFragment;
                tag = "collect";
                break;
            case 2:
                if (historyFragment == null) {
                    historyFragment = new HistoryFragment();
                    ft.add(R.id.fragment_container, historyFragment, "history");
                }
                targetFragment = historyFragment;
                tag = "history";
                break;
            case 3:
                if (mineFragment == null) {
                    mineFragment = new MineFragment();
                    ft.add(R.id.fragment_container, mineFragment, "mine");
                }
                targetFragment = mineFragment;
                tag = "mine";
                break;
            case 0:
            default:
                if (homeFragment == null) {
                    homeFragment = new HomeFragment();
                    ft.add(R.id.fragment_container, homeFragment, "home");
                }
                targetFragment = homeFragment;
                tag = "home";
                break;
        }

        ft.show(targetFragment);
        ft.commitAllowingStateLoss();
        currentFragment = targetFragment;
        showBottomNav();
    }

    /**
     * 普通replace方式切换Fragment（兼容非主Tab场景）
     */
    private void replaceFragment(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        ft.replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            ft.addToBackStack(null);
        }
        ft.commitAllowingStateLoss();
        currentFragment = fragment;
    }

    /**
     * 更新底部导航选中状态
     */
    private void updateNavSelectedState(int index) {
        navHome.setSelected(index == 0);
        navCollect.setSelected(index == 1);
        navHistory.setSelected(index == 2);
        navMine.setSelected(index == 3);
    }

    /**
     * 详情页返回后，同步更新当前Fragment引用
     */
    private void updateCurrentFragmentAfterBack() {
        switch (currentTabIndex) {
            case 0: currentFragment = homeFragment; break;
            case 1: currentFragment = collectFragment; break;
            case 2: currentFragment = historyFragment; break;
            case 3: currentFragment = mineFragment; break;
        }
    }
}