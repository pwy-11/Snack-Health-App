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

public class CollectFragment extends Fragment {

    private RecyclerView rvCollectList;
    private LinearLayout layoutEmpty;
    private TextView tvManage;
    private SnackDao snackDao;
    private SnackAdapter snackAdapter;

    public CollectFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_collect, container, false);
        snackDao = new SnackDao(getContext());

        // 绑定控件
        rvCollectList = view.findViewById(R.id.rv_collect_list);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        tvManage = view.findViewById(R.id.tv_manage);

        // 初始化RecyclerView
        rvCollectList.setLayoutManager(new LinearLayoutManager(getContext()));
        snackAdapter = new SnackAdapter(new ArrayList<>(), 0);
        rvCollectList.setAdapter(snackAdapter);

        // 条目点击跳转详情
        snackAdapter.setOnItemClickListener(this::jumpToDetail);
        // 条目长按删除收藏
        snackAdapter.setOnItemLongClickListener(this::showDeleteDialog);

        // 管理按钮：清空全部收藏
        tvManage.setOnClickListener(v -> showClearAllDialog());

        refreshPage();
        return view;
    }

    // 切回页面自动刷新收藏
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            refreshPage();
        }
    }

    // 统一刷新入口：子线程查询数据库，主线程刷新UI
    private void refreshPage() {
        if (!MainActivity.isUserLogin()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvCollectList.setVisibility(View.GONE);
            tvManage.setVisibility(View.GONE);
            return;
        }
        tvManage.setVisibility(View.VISIBLE);
        new Thread(() -> {
            int uid = MainActivity.currentLoginUser.getUid();
            List<Snack> favList = new ArrayList<>();
            try {
                favList = snackDao.getUserFavoriteList(uid);
            } catch (Exception e) {
                e.printStackTrace();
            }
            final List<Snack> finalList = favList;
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                // 控制空白/列表显示
                if (finalList.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvCollectList.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvCollectList.setVisibility(View.VISIBLE);
                }
                // 更新适配器数据
                snackAdapter.refreshData(finalList);
            });
        }).start();
    }

    // 长按删除单条收藏弹窗
    private void showDeleteDialog(Snack snack) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("删除收藏")
                .setMessage("确定要移除这款零食的收藏吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    new Thread(() -> {
                        int uid = MainActivity.currentLoginUser.getUid();
                        snackDao.deleteFavorite(snack.getObjectId(), uid);
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(getContext(), "已取消收藏", Toast.LENGTH_SHORT).show();
                                refreshPage();
                            });
                        }
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 清空全部收藏弹窗
    private void showClearAllDialog() {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("清空收藏")
                .setMessage("确定要清空全部收藏记录吗？此操作不可恢复。")
                .setPositiveButton("确定清空", (dialog, which) -> {
                    new Thread(() -> {
                        int uid = MainActivity.currentLoginUser.getUid();
                        // 遍历删除全部收藏
                        List<Snack> allFav = snackDao.getUserFavoriteList(uid);
                        for (Snack s : allFav) {
                            snackDao.deleteFavorite(s.getObjectId(), uid);
                        }
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(getContext(), "已清空全部收藏", Toast.LENGTH_SHORT).show();
                                refreshPage();
                            });
                        }
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 跳转详情页面
    private void jumpToDetail(Snack snack) {
        if(snack == null || getActivity() == null) return;

        Bundle bundle = new Bundle();
        bundle.putSerializable("snack", snack);
        DetailFragment detailFragment = new DetailFragment();
        detailFragment.setArguments(bundle);

        MainActivity mainActivity = (MainActivity) getActivity();
        if (mainActivity != null) {
            mainActivity.jumpToDetail(detailFragment);
        }
    }
}