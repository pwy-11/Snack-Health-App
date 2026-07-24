package com.example.snack;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SnackAdapter extends RecyclerView.Adapter<SnackAdapter.SnackViewHolder> {
    private List<Snack> snackList;
    private OnItemClickListener listener;
    // 区分页面类型：0=收藏/首页(只显示评分) 1=历史(显示时间+评分)
    private OnItemLongClickListener longClickListener;
    private int pageType;

    public interface OnItemClickListener {
        void onItemClick(Snack snack);
    }

    public SnackAdapter(List<Snack> list, int pageType) {
        this.snackList = list;
        this.pageType = pageType;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
    public interface OnItemLongClickListener {
        void onItemLongClick(Snack snack);
    }
    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void refreshData(List<Snack> newList) {
        snackList.clear();
        if (newList != null) {
            snackList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SnackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView;
        // pageType=1 历史页面，加载缩小的 item_history
        if(pageType == 1){
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_history, parent, false);
        }else{
            // 收藏、首页保持原版 item_snack
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_snack, parent, false);
        }
        return new SnackViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SnackViewHolder holder, int position) {
        Snack snack = snackList.get(position);
        Log.d("ITEM_RENDER", "渲染条目："+snack.getName()+" 位置："+position);

        // 1. 零食名称空值兜底
        String snackName = snack.getName();
        if (snackName == null || snackName.isBlank()) {
            holder.tvName.setText("未知零食");
        } else {
            holder.tvName.setText(snackName);
        }

        // 2. 描述文案：区分页面类型
        int score = StarCalculator.calculateStar(snack);
        if (pageType == 1) {
            // 历史页面：浏览时间 + 评分
            String timeText = holder.itemView.getContext().getString(R.string.browse_time,
                    TimeUtil.getRelativeTime(snack.getBrowseTime()), score);
            holder.tvDesc.setText(timeText);
        } else {
            // 收藏/首页热门：仅显示健康评分
            holder.tvDesc.setText(holder.itemView.getContext().getString(R.string.health_score, score));
        }

        // 3. 新增：热量显示 + 空值兜底
        float calorie = snack.getCalorie();
        if (calorie <= 0) {
            holder.tvCalorie.setText("热量：--");
        } else {
            holder.tvCalorie.setText(String.format("热量：%.0f kcal/100g", calorie));
        }

        // 4. 图片空值兜底 + 拼接完整后端图片地址
        String imgFileName = snack.getImage();
        if (imgFileName == null || imgFileName.isBlank()) {
            holder.ivCover.setImageResource(R.drawable.default_snack_img);
        } else {
            String fullImgUrl = HttpUtil.getSnackImageUrl(imgFileName);
            Log.d("IMG_DEBUG", "完整图片地址：" + fullImgUrl);
            NetImageUtil.loadImage(fullImgUrl, holder.ivCover);
        }

        // 5. 条目点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(snack);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(snack);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        Log.d("适配器调试", "当前条目数：" + snackList.size());
        return snackList == null ? 0 : snackList.size();
    }

    public static class SnackViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvName, tvDesc, tvCalorie;

        public SnackViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_snack_cover);
            tvName = itemView.findViewById(R.id.tv_snack_name);
            tvDesc = itemView.findViewById(R.id.tv_snack_desc);
            tvCalorie = itemView.findViewById(R.id.tv_snack_calorie);
        }
    }
}