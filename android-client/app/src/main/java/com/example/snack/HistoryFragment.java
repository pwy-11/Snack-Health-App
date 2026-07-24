package com.example.snack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistoryList;
    private LinearLayout layoutEmpty;
    private TextView tvClear;
    private SnackDao snackDao;
    private SnackAdapter snackAdapter;

    public HistoryFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        snackDao = new SnackDao(getContext());

        // 绑定控件
        rvHistoryList = view.findViewById(R.id.rv_history_list);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        tvClear = view.findViewById(R.id.tv_clear);

        // 初始化RecyclerView，pageType=1代表历史页面
        rvHistoryList.setLayoutManager(new LinearLayoutManager(getContext()){
            @Override
            public boolean isAutoMeasureEnabled() {
                return false;
            }
        });
        snackAdapter = new SnackAdapter(new ArrayList<>(), 1);
        rvHistoryList.setAdapter(snackAdapter);

        // 条目点击跳转详情
        snackAdapter.setOnItemClickListener(this::jumpToDetail);
        // 条目长按删除单条历史
        snackAdapter.setOnItemLongClickListener(this::showDeleteDialog);

        // 清空全部历史
        tvClear.setOnClickListener(v -> showClearAllDialog());

        refreshPage();
        return view;
    }

    // 切回页面自动刷新历史数据
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) refreshPage();
    }

    // 统一刷新入口：子线程查询数据库，主线程刷新UI
    private void refreshPage() {
        if (!MainActivity.isUserLogin()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvHistoryList.setVisibility(View.GONE);
            tvClear.setVisibility(View.GONE);
            return;
        }
        tvClear.setVisibility(View.VISIBLE);
        new Thread(() -> {
            int uid = MainActivity.currentLoginUser.getUid();
            List<Snack> historyList = new ArrayList<>();
            try {
                historyList = snackDao.getUserHistoryList(uid);
            } catch (Exception e) {
                e.printStackTrace();
            }
            final List<Snack> finalList = historyList;
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                // 控制空白页/列表显示
                if (finalList.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvHistoryList.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvHistoryList.setVisibility(View.VISIBLE);
                }
                // 更新列表数据
                snackAdapter.refreshData(finalList);
            });
        }).start();
    }

    // 长按删除单条历史弹窗
    private void showDeleteDialog(Snack snack) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("删除记录")
                .setMessage("确定要删除这条浏览记录吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    new Thread(() -> {
                        int uid = MainActivity.currentLoginUser.getUid();
                        snackDao.deleteSingleHistory(snack.getObjectId(), uid);
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(getContext(), "已删除记录", Toast.LENGTH_SHORT).show();
                                refreshPage();
                            });
                        }
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 清空全部历史弹窗
    private void showClearAllDialog() {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("清空历史")
                .setMessage("确定要清空全部浏览历史吗？此操作不可恢复。")
                .setPositiveButton("确定清空", (dialog, which) -> {
                    new Thread(() -> {
                        int uid = MainActivity.currentLoginUser.getUid();
                        snackDao.clearUserHistory(uid);
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(getContext(), "已清空全部历史", Toast.LENGTH_SHORT).show();
                                refreshPage();
                            });
                        }
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 跳转详情（复用MainActivity统一方法，自动隐藏底部导航）
    private void jumpToDetail(Snack snack) {
        if (snack == null || getActivity() == null) return;
        Bundle bundle = new Bundle();
        bundle.putSerializable("snack", snack);
        DetailFragment detailFragment = new DetailFragment();
        detailFragment.setArguments(bundle);

        MainActivity mainActivity = (MainActivity) getActivity();
        if (mainActivity != null) mainActivity.jumpToDetail(detailFragment);
    }
}