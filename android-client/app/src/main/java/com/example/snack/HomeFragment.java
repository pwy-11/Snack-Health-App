package com.example.snack;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private EditText etSearch;
    private RecyclerView rvHomeList;
    private LinearLayout layoutEmpty;
    // 新增：搜索历史相关控件
    private LinearLayout layoutSearchHistory;
    private LinearLayout layoutHistoryTags;
    private TextView tvClearHistory;
    // 新增：分类标签容器
    private LinearLayout layoutCategoryTags;

    private SnackDao snackDao;
    private SnackAdapter snackAdapter;
    private boolean isRequesting = false;
    private long lastSearchTime = 0; // 搜索防抖时间戳
    private static final int MAX_HISTORY_COUNT = 10; // 最多显示10条搜索历史

    // 分类标签数据，可按需增减
    private final String[] CATEGORY_ARRAY = {"全部", "薯片", "饼干", "坚果", "果干", "巧克力", "香辣"};

    public HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        snackDao = new SnackDao(getContext());
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 绑定原有控件
        etSearch = view.findViewById(R.id.et_search);
        rvHomeList = view.findViewById(R.id.rv_home_list);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        // 绑定新增控件（和优化后的布局对应）
        layoutSearchHistory = view.findViewById(R.id.layout_search_history);
        layoutHistoryTags = view.findViewById(R.id.layout_history_tags);
        tvClearHistory = view.findViewById(R.id.tv_clear_history);
        layoutCategoryTags = view.findViewById(R.id.layout_category_tags);

        // 初始化RecyclerView
        rvHomeList.setLayoutManager(new LinearLayoutManager(getContext()));
        // 关闭嵌套滚动，让父ScrollView测量到列表完整高度
        rvHomeList.setNestedScrollingEnabled(false);
        // 关闭固定尺寸，适配 wrap_content 高度
        rvHomeList.setHasFixedSize(false);
        snackAdapter = new SnackAdapter(new ArrayList<>(), 0);
        rvHomeList.setAdapter(snackAdapter);
        snackAdapter.setOnItemClickListener(this::openDetailFragment);

        // 搜索回车监听
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String key = etSearch.getText().toString().trim();
                if (key.isEmpty()) {
                    Toast.makeText(getContext(), "请输入零食名称", Toast.LENGTH_SHORT).show();
                    return true;
                }
                // 500ms防抖
                long now = System.currentTimeMillis();
                if (now - lastSearchTime < 500) {
                    return true;
                }
                lastSearchTime = now;
                hideKeyboard();
                doSearch(key);
                return true;
            }
            return false;
        });

        // 清空搜索历史
        tvClearHistory.setOnClickListener(v -> {
            if (!MainActivity.isUserLogin()) return;
            new Thread(() -> {
                int uid = MainActivity.currentLoginUser.getUid();
                snackDao.clearSearchHistory(uid);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        layoutSearchHistory.setVisibility(View.GONE);
                        Toast.makeText(getContext(), "已清空搜索历史", Toast.LENGTH_SHORT).show();
                    });
                }
            }).start();
        });

        // 初始化分类标签
        initCategoryTags();
        // 加载搜索历史
        loadSearchHistory();
        // 初始化默认推荐数据
        loadDefaultRecommend();
        return view;
    }

    // 页面切回自动刷新
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            loadDefaultRecommend();
            loadSearchHistory(); // 切回页面刷新搜索历史
        }
    }

    // ========== 分类标签模块 ==========
    private void initCategoryTags() {
        if (getContext() == null) return;
        layoutCategoryTags.removeAllViews();
        for (String category : CATEGORY_ARRAY) {
            TextView tagView = createTagTextView(category);
            tagView.setOnClickListener(v -> {
                if (category.equals("全部")) {
                    loadDefaultRecommend(); // 点击全部回到热门推荐
                } else {
                    doSearch(category); // 点击分类直接搜索对应关键词
                }
            });
            layoutCategoryTags.addView(tagView);
        }
    }

    // 动态生成圆角标签
    private TextView createTagTextView(String text) {
        TextView tv = new TextView(getContext());
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTextColor(getResources().getColor(R.color.text_main));
        tv.setGravity(Gravity.CENTER);
        int paddingH = dp2px(12);
        int paddingV = dp2px(6);
        tv.setPadding(paddingH, paddingV, paddingH, paddingV);

        // 圆角描边背景
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp2px(20));
        bg.setColor(getResources().getColor(R.color.white));
        bg.setStroke(dp2px(1), getResources().getColor(R.color.line_divider));
        tv.setBackground(bg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.rightMargin = dp2px(10);
        tv.setLayoutParams(params);
        return tv;
    }

    private int dp2px(int dp) {
        if (getContext() == null) return dp;
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    // ========== 搜索历史模块 ==========
    private void loadSearchHistory() {
        if (!MainActivity.isUserLogin()) {
            layoutSearchHistory.setVisibility(View.GONE);
            return;
        }
        new Thread(() -> {
            int uid = MainActivity.currentLoginUser.getUid();
            List<String> historyList = snackDao.getSearchHistoryList(uid, MAX_HISTORY_COUNT);
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (historyList == null || historyList.isEmpty()) {
                    layoutSearchHistory.setVisibility(View.GONE);
                    return;
                }
                layoutSearchHistory.setVisibility(View.VISIBLE);
                renderHistoryTags(historyList);
            });
        }).start();
    }

    private void renderHistoryTags(List<String> historyList) {
        layoutHistoryTags.removeAllViews();
        for (String keyword : historyList) {
            TextView tv = new TextView(getContext());
            tv.setText(keyword);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tv.setTextColor(getResources().getColor(R.color.text_secondary));
            tv.setGravity(Gravity.CENTER);
            int paddingH = dp2px(10);
            int paddingV = dp2px(5);
            tv.setPadding(paddingH, paddingV, paddingH, paddingV);

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp2px(16));
            bg.setColor(getResources().getColor(R.color.bg_page));
            tv.setBackground(bg);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.rightMargin = dp2px(8);
            params.bottomMargin = dp2px(8);
            tv.setLayoutParams(params);

            tv.setOnClickListener(v -> doSearch(keyword));
            layoutHistoryTags.addView(tv);
        }
    }

    private void saveSearchHistory(String keyword) {
        if (!MainActivity.isUserLogin() || keyword == null || keyword.trim().isEmpty()) return;
        new Thread(() -> {
            int uid = MainActivity.currentLoginUser.getUid();
            snackDao.addSearchHistory(keyword, uid);
        }).start();
    }

    // 统一搜索入口：保存历史 + 执行搜索
    private void doSearch(String keyword) {
        if (keyword == null) return;
        String cleanKeyword = keyword.trim();
        etSearch.setText(cleanKeyword);
        etSearch.setSelection(cleanKeyword.length());
        saveSearchHistory(cleanKeyword);
        searchSnack(cleanKeyword);
    }

    /**
     * 同步后端全部零食到本地缓存（解决分类筛选空白核心）
     */
    private void syncAllSnackFromServer() {
        if (isRequesting) return;
        isRequesting = true;
        new Thread(() -> {
            Context ctx = getContext();
            if (ctx == null) {
                isRequesting = false;
                return;
            }
            // 先清空旧缓存（旧数据keyword不完整）
            DBHelper dbHelper = new DBHelper(ctx);
            dbHelper.clearAllCacheTable();

            // 请求后端全量零食接口
            List<Snack> serverAllSnack = HttpUtil.getAllSnackFromServer();
            List<Snack> tempList = new ArrayList<>();
            if (serverAllSnack != null && !serverAllSnack.isEmpty()) {
                SnackDao dao = new SnackDao(ctx);
                for (Snack snack : serverAllSnack) {
                    // 保留后端返回完整大类keyword，不再覆盖为name
                    if(snack.getKeyword() == null) snack.setKeyword("");
                    dao.addCache(snack);
                    tempList.add(snack);
                }
            }
            isRequesting = false;
            // 同步完成后刷新首页推荐列表
            if (getActivity() != null) {
                List<Snack> finalData = tempList;
                getActivity().runOnUiThread(() -> refreshUi(finalData.size()>0 ? finalData.subList(0,6) : new ArrayList<>()));
            }
        }).start();
    }

    // ========== 原有核心逻辑（完全保留） ==========
    // 加载全局热门推荐
    private void loadDefaultRecommend() {
        new Thread(() -> {
            Context ctx = getContext();
            if(ctx == null) return;
            if(!MainActivity.isUserLogin()){
                getActivity().runOnUiThread(() -> {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvHomeList.setVisibility(View.GONE);
                });
                return;
            }
            List<Snack> hotData = new ArrayList<>();
            // 有网络请求后端/hot接口
            if(NetUtil.isNetworkAvailable(ctx)){
                syncAllSnackFromServer();
                String hotUrl = HttpUtil.BASE_URL + "/hot";
                hotData = HttpUtil.getSnackList(hotUrl);
                // 后端数据存入本地缓存
                if(hotData != null){
                    for(Snack s : hotData){
                        //s.setKeyword(s.getName());
                        snackDao.addCache(s);
                    }
                }
            }
            // 网络不可用/接口无数据，读取本地缓存
            if(hotData == null || hotData.isEmpty()){
                hotData = snackDao.getGlobalHotRecommend(8);
            }
            if (hotData.size() > 6) hotData = hotData.subList(0, 6);
            final List<Snack> finalHot = hotData;
            getActivity().runOnUiThread(() -> refreshUi(finalHot));
        }).start();
    }

    // 网络搜索逻辑
    private void searchSnack(String key) {
        if (isRequesting) return;
        // 输入清洗：去除首尾空格，空值前置拦截
        final String cleanKey = key.trim();
        if (cleanKey.isEmpty()) {
            Toast.makeText(getContext(), "请输入搜索关键词", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            List<Snack> resultList = new ArrayList<>();
            boolean hasValidApiData = false;

            try {
                // 无网络：直接读取本地缓存
                if (!NetUtil.isNetworkAvailable(getContext())) {
                    resultList = snackDao.getCacheByKeyword(cleanKey);
                } else {
                    // 有网络：请求后端接口
                    String encodeKey = URLEncoder.encode(cleanKey, "UTF-8");
                    String searchUrl = HttpUtil.BASE_URL + "/search?keyword=" + encodeKey;
                    List<Snack> apiData = HttpUtil.getSnackList(searchUrl);

                    // 原有逻辑：读取本地已有缓存，用于后续去重
                    List<Snack> existedSnacks = snackDao.getCacheByKeyword(cleanKey);
                    java.util.Set<String> nameSet = new java.util.HashSet<>();
                    for (Snack item : existedSnacks) {
                        nameSet.add(item.getName());
                    }

                    // 接口返回有效数据：执行原有名称清洗、去重存缓存逻辑
                    if (apiData != null && !apiData.isEmpty()) {
                        hasValidApiData = true;
                        for (Snack s : apiData) {
                            String rawName = s.getName();
                            if(rawName == null || rawName.trim().isEmpty()) continue;
                            String cleanName = rawName.replaceAll("[()\\[\\]]", "").trim();
                            if (!cleanName.isEmpty()) {
                                s.setName(cleanName);
                            } else {
                                s.setName(rawName.trim());
                            }
                            s.setKeyword(cleanKey);
                            if(s.getImage() == null) s.setImage("");
                            // 去重存入本地缓存
                            if (!nameSet.contains(s.getName())) {
                                snackDao.addCache(s);
                                nameSet.add(s.getName());
                            }
                            resultList.add(s);
                        }
                    }

                    // 接口返回空/无数据时，回退读取本地缓存
                    if (!hasValidApiData) {
                        resultList = snackDao.getCacheByKeyword(cleanKey);
                    }
                }

                // 主线程刷新UI：用final临时变量承接
                if (getActivity() != null) {
                    final List<Snack> finalResult = resultList;
                    getActivity().runOnUiThread(() -> refreshUi(finalResult));
                }

            } catch (Exception e) {
                e.printStackTrace();
                // 异常兜底：读取本地缓存并给出网络异常提示
                try {
                    List<Snack> temp = snackDao.getCacheByKeyword(cleanKey);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            refreshUi(temp);
                            Toast.makeText(getContext(), "网络异常，已加载本地缓存", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } finally {
                isRequesting = false;
            }
        }).start();
    }

    // 统一刷新列表、控制空白视图
    private void refreshUi(List<Snack> list) {
        Log.d("UI刷新调试", "传入列表长度：" + (list == null ? 0 : list.size()));
        if (list == null || list.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvHomeList.setVisibility(View.GONE);
            return;
        }
        layoutEmpty.setVisibility(View.GONE);
        rvHomeList.setVisibility(View.VISIBLE);
        snackAdapter.refreshData(list);
        // 主线程打印控件宽高
        rvHomeList.post(() -> {
            int height = rvHomeList.getHeight();
            Log.d("布局高度调试", "RecyclerView实时高度：" + height);
        });
    }

    // 跳转详情
    private void openDetailFragment(Snack snack) {
        if (snack == null) {
            Toast.makeText(getContext(), "暂无数据，无法跳转", Toast.LENGTH_SHORT).show();
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putSerializable("snack", snack);
        DetailFragment detailFragment = new DetailFragment();
        detailFragment.setArguments(bundle);
        if (getActivity() != null) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.jumpToDetail(detailFragment);
        }
    }

    // 隐藏软键盘
    private void hideKeyboard() {
        if (getContext() == null || getActivity() == null) return;
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        View view = getActivity().getCurrentFocus();
        if (view != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
        etSearch.clearFocus();
    }
}