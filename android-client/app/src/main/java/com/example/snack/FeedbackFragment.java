package com.example.snack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class FeedbackFragment extends Fragment {
    // 【强制必备】无参空构造，Android重建Fragment必须使用
    public FeedbackFragment() {}

    private EditText etContent;
    private EditText etContact;
    private Button btnSubmit;
    private ImageView ivBack;
    private View rootView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_feedback, container, false);
        bindView();
        initClick();
        return rootView;
    }

    // 统一控件绑定方法（补齐你缺失的bindView）
    private void bindView() {
        etContent = rootView.findViewById(R.id.et_feedback_content);
        etContact = rootView.findViewById(R.id.et_feedback_contact);
        btnSubmit = rootView.findViewById(R.id.btn_submit_feedback);
        // 绑定顶部返回箭头
        ivBack = rootView.findViewById(R.id.iv_back);
    }

    // 统一所有点击事件
    private void initClick() {
        // 提交按钮
        btnSubmit.setOnClickListener(v -> submitFeedback());
        // 左上角返回按钮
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

    private void submitFeedback() {
        String content = etContent.getText().toString().trim();
        String contact = etContact.getText().toString().trim();

        if (content.isEmpty()) {
            Toast.makeText(getContext(), "请输入反馈内容", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!MainActivity.isUserLogin()) {
            Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        int uid = MainActivity.currentLoginUser.getUid();
        // 使用实体类Feedback封装数据
        Feedback feedback = new Feedback(uid, content, contact);
        String feedbackJson = JsonUtil.toJson(feedback);

        btnSubmit.setEnabled(false);
        new Thread(() -> {
            boolean success = HttpUtil.submitFeedback(feedbackJson);
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                btnSubmit.setEnabled(true);
                if (success) {
                    Toast.makeText(getContext(), "反馈提交成功，感谢您的建议", Toast.LENGTH_SHORT).show();
                    etContent.setText("");
                    etContact.setText("");
                    // 提交成功自动返回上一页
                    getActivity().getSupportFragmentManager().popBackStack();
                } else {
                    Toast.makeText(getContext(), "提交失败，请稍后重试", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}