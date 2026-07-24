package com.example.snack;

import android.content.Intent;
import android.os.Bundle;
import android.provider.MediaStore;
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

import java.io.File;

public class EditProfileFragment extends Fragment {
    private static final int REQUEST_ALBUM = 1001;
    private ImageView ivAvatar;
    private EditText etNickname;
    private Button btnSave;
    private ImageView ivBack;
    private View rootView;
    private User loginUser;
    private File selectImgFile; // 选中的头像图片文件

    public EditProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_edit_profile, container, false);
        bindView();
        initClick();
        initUserData();
        return rootView;
    }

    private void bindView() {
        ivAvatar = rootView.findViewById(R.id.iv_avatar_edit);
        etNickname = rootView.findViewById(R.id.et_nickname);
        btnSave = rootView.findViewById(R.id.btn_save_profile);
        ivBack = rootView.findViewById(R.id.iv_back);
    }

    private void initUserData() {
        loginUser = SPUtils.getLoginUser(getContext());
        if(loginUser == null && MainActivity.isUserLogin()){
            loginUser = MainActivity.currentLoginUser;
        }
        if (loginUser != null) {
            etNickname.setText(loginUser.getNickname());
            String avatarFileName = loginUser.getAvatarUrl();
            if(avatarFileName != null && !avatarFileName.isBlank()){
                String fullAvatarUrl = HttpUtil.BASE_URL + "/images/" + avatarFileName;
                NetImageUtil.loadImage(fullAvatarUrl, ivAvatar, R.drawable.default_avatar);
            }else{
                ivAvatar.setImageResource(R.drawable.default_avatar);
            }
        }
    }

    private void initClick() {
        ivBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                MainActivity mainActivity = (MainActivity) getActivity();
                mainActivity.showBottomNav();
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        // 头像点击跳转相册
        ivAvatar.setOnClickListener(v -> openAlbum());

        btnSave.setOnClickListener(v -> saveProfile());
    }

    // 打开系统相册
    private void openAlbum(){
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_ALBUM);
    }

    // 相册选择回调
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == REQUEST_ALBUM && resultCode == getActivity().RESULT_OK && data != null){
            // 把Uri转为本地File（需要工具方法）
            selectImgFile = FileUtil.getFileFromUri(getContext(), data.getData());
            if(selectImgFile != null){
                // 本地先预览选中图片
                NetImageUtil.loadImage(selectImgFile.getAbsolutePath(), ivAvatar, R.drawable.default_avatar);
                // 异步上传头像到后端
                uploadAvatar(selectImgFile);
            }
        }
    }

    // 上传头像到后端 /upload/avatar 接口
    private void uploadAvatar(File imgFile){
        new Thread(() -> {
            // 调用Http工具类上传Multipart文件
            String newImgName = HttpUtil.uploadAvatar(imgFile);
            if(getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if(newImgName != null && !newImgName.isBlank()){
                    // 更新用户头像字段
                    loginUser.setAvatarUrl(newImgName);
                    // 同步全局登录用户
                    MainActivity.currentLoginUser = loginUser;
                    // 持久化存入SP缓存
                    SPUtils.saveLoginUser(getContext(), loginUser);
                    Toast.makeText(getContext(), "头像上传成功", Toast.LENGTH_SHORT).show();
                }else{
                    Toast.makeText(getContext(), "头像上传失败", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    // 保存昵称（原有逻辑不变）
    private void saveProfile() {
        String newNick = etNickname.getText().toString().trim();
        if (newNick.isEmpty()) {
            Toast.makeText(getContext(), "昵称不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        if (loginUser == null) {
            Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);
        new Thread(() -> {
            loginUser.setNickname(newNick);
            String userJson = JsonUtil.toJson(loginUser);
            boolean success = HttpUtil.updateUserInfo(userJson);

            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                btnSave.setEnabled(true);
                if (success) {
                    MainActivity.currentLoginUser = loginUser;
                    SPUtils.saveLoginUser(getContext(), loginUser);
                    Toast.makeText(getContext(), "保存成功", Toast.LENGTH_SHORT).show();
                    getActivity().getSupportFragmentManager().popBackStack();
                } else {
                    Toast.makeText(getContext(), "保存失败，请稍后重试", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}