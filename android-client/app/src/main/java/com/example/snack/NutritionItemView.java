package com.example.snack;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NutritionItemView extends LinearLayout {
    private ImageView ivNutIcon;
    private TextView tvNutTitle;
    private TextView tvNutValue;
    // 【新增】每日占比控件
    private TextView tvNutRatio;

    public NutritionItemView(Context context) {
        super(context);
        init(null);
    }

    public NutritionItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    public NutritionItemView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    private void init(AttributeSet attrs) {
        // 加载item_nutrition_unit布局
        inflate(getContext(), R.layout.item_nutrition_unit, this);
        ivNutIcon = findViewById(R.id.iv_nut_icon);
        tvNutTitle = findViewById(R.id.tv_nut_title);
        tvNutValue = findViewById(R.id.tv_nut_value);
        // 【新增】绑定占比控件
        tvNutRatio = findViewById(R.id.tv_nut_ratio);

        // 读取自定义attr图标、文字
        if (attrs != null) {
            TypedArray ta = getContext().obtainStyledAttributes(attrs, R.styleable.NutritionItem);
            int iconRes = ta.getResourceId(R.styleable.NutritionItem_item_icon, 0);
            String titleText = ta.getString(R.styleable.NutritionItem_item_name);
            if (iconRes != 0) ivNutIcon.setImageResource(iconRes);
            if (titleText != null) tvNutTitle.setText(titleText);
            ta.recycle();
        }
    }

    // 对外提供修改数值的方法（原有方法保留，完全兼容）
    public void setNutValue(String value) {
        tvNutValue.setText(value);
    }

    // 【新增】对外设置每日占比
    public void setNutRatio(String ratio) {
        if (tvNutRatio != null) {
            tvNutRatio.setText(ratio);
        }
    }
}