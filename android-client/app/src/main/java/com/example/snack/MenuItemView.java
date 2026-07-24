package com.example.snack;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MenuItemView extends LinearLayout {
    private ImageView ivMenuIcon;
    private TextView tvMenuText;

    // 三个构造器不变
    public MenuItemView(Context context) {
        super(context);
        init(null);
    }
    public MenuItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }
    public MenuItemView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    private void init(AttributeSet attrs) {
        inflate(getContext(), R.layout.item_menu, this);
        ivMenuIcon = findViewById(R.id.iv_menu_icon);
        tvMenuText = findViewById(R.id.tv_menu_text);

        ivMenuIcon.setClickable(false);
        tvMenuText.setClickable(false);

        //点击
        setClickable(true);
        setFocusable(false);
        setBackgroundResource(R.drawable.selector_item_click);

        if (attrs != null) {
            TypedArray ta = getContext().obtainStyledAttributes(attrs, R.styleable.MenuItem);
            int iconRes = ta.getResourceId(R.styleable.MenuItem_menu_icon, 0);
            String text = ta.getString(R.styleable.MenuItem_menu_text);
            if (iconRes != 0) ivMenuIcon.setImageResource(iconRes);
            if (text != null) tvMenuText.setText(text);
            ta.recycle();
        }
    }
}
