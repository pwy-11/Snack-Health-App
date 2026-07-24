package com.example.snack;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class LoginFragment extends Fragment {
    private EditText etUser, etPwd;
    private ImageView ivPwdEye;
    private boolean isPwdVisible = false;
    private static final String SP_NAME = "login_sp";
    private static final String KEY_USER_JSON = "login_user_json"; // 存储完整User json

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        etUser = view.findViewById(R.id.et_username);
        etPwd = view.findViewById(R.id.et_pwd);
        ivPwdEye = view.findViewById(R.id.iv_pwd_eye);
        Button btnLogin = view.findViewById(R.id.btn_login);
        Button btnReg = view.findViewById(R.id.btn_register);

        ivPwdEye.setOnClickListener(v -> togglePwdVisibility());

        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                hideKeyboard();
                etUser.clearFocus();
                etPwd.clearFocus();
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> {
            String name = etUser.getText().toString().trim();
            String pwd = etPwd.getText().toString().trim();
            if (!checkInputValid(name, pwd)) return;
            hideKeyboard();
            doLoginByHttp(name, pwd); // 改为请求后端登录接口
        });

        btnReg.setOnClickListener(v -> {
            String name = etUser.getText().toString().trim();
            String pwd = etPwd.getText().toString().trim();
            if (!checkInputValid(name, pwd)) return;
            hideKeyboard();
            doRegister(name, pwd);
        });

        return view;
    }

    private void doRegister(String username, String password) {
        new Thread(() -> {
            boolean success = false;
            String msg;
            try {
                // POST接口不能拼接参数在URL，改用JSON传参
                String json = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
                String url = HttpUtil.BASE_URL + "/user/register";
                String resp = HttpUtil.post(url, json);

                if(resp != null && resp.contains("success")){
                    success = true;
                    msg = "注册成功，请登录";
                }else{
                    msg = "用户名已被注册";
                }
            }catch (Exception e){
                e.printStackTrace();
                msg = "网络请求失败";
            }

            final String finalMsg = msg;
            final boolean finalSuccess = success;
            if(getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), finalMsg, Toast.LENGTH_SHORT).show();
                if(finalSuccess){
                    etUser.setText(username);
                    etPwd.setText("");
                    etPwd.requestFocus();
                }
            });
        }).start();
    }

    private boolean checkInputValid(String username, String password) {
        if (username.isEmpty()) {
            Toast.makeText(getContext(), "请输入用户名", Toast.LENGTH_SHORT).show();
            etUser.requestFocus();
            return false;
        }
        if (username.length() < 2 || username.length() > 16) {
            Toast.makeText(getContext(), "用户名长度需在2-16位之间", Toast.LENGTH_SHORT).show();
            etUser.requestFocus();
            return false;
        }
        if (password.isEmpty()) {
            Toast.makeText(getContext(), "请输入密码", Toast.LENGTH_SHORT).show();
            etPwd.requestFocus();
            return false;
        }
        if (password.length() < 6 || password.length() > 20) {
            Toast.makeText(getContext(), "密码长度需在6-20位之间", Toast.LENGTH_SHORT).show();
            etPwd.requestFocus();
            return false;
        }
        return true;
    }

    private void togglePwdVisibility() {
        if (isPwdVisible) {
            etPwd.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            ivPwdEye.setImageResource(android.R.drawable.ic_menu_view);
        } else {
            etPwd.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            ivPwdEye.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        }
        isPwdVisible = !isPwdVisible;
        etPwd.setSelection(etPwd.getText().length());
    }

    // ===================== 核心改造：请求后端登录接口 =====================
    private void doLoginByHttp(String username, String password) {
        new Thread(() -> {
            User loginUser = null;
            try {
                // 拼接登录接口：GET /user/login?username=xxx&password=xxx
                String loginUrl = HttpUtil.BASE_URL + "/user/login?username=" + username + "&password=" + password;
                String respJson = HttpUtil.get(loginUrl);
                if (respJson != null && !respJson.isEmpty()) {
                    loginUser = JsonUtil.parseUser(respJson);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            final User finalUser = loginUser;
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (finalUser == null) {
                    Toast.makeText(getContext(), "账号或密码错误", Toast.LENGTH_SHORT).show();
                } else {
                    // 全局内存保存登录用户
                    MainActivity.currentLoginUser = finalUser;
                    // 持久化完整User到SP（包含uid/username/password/nickname/avatarUrl）
                    saveFullLoginUser(finalUser);
                    Toast.makeText(getContext(), "登录成功", Toast.LENGTH_SHORT).show();
                    MainActivity mainAct = (MainActivity) getActivity();
                    if (mainAct != null) {
                        mainAct.switchFragment(new HomeFragment());
                    }
                }
            });
        }).start();
    }

    // ===================== 持久化完整User（账号+密码+昵称+头像） =====================
    private void saveFullLoginUser(User user) {
        if (getContext() == null) return;
        SharedPreferences sp = getContext().getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        // 直接序列化整个User存入，不再拆分单独字段
        editor.putString(KEY_USER_JSON, JsonUtil.toJson(user));
        editor.apply();
    }

    // 读取完整登录用户（包含nickname、avatarUrl，给编辑资料页面使用）
    public static User getLocalLoginUser(Context context) {
        SharedPreferences sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        String userJson = sp.getString(KEY_USER_JSON, "");
        if (userJson.isEmpty()) return null;
        return JsonUtil.parseUser(userJson);
    }

    // 退出登录清空全部登录信息
    public static void clearLoginState(Context context) {
        SharedPreferences sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        sp.edit().remove(KEY_USER_JSON).apply();
    }

    private void hideKeyboard() {
        if (getContext() == null || getActivity() == null) return;
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        View view = getActivity().getCurrentFocus();
        if (view != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

}