package com.example.snack;

public class Feedback {
    private int uid;
    private String content;
    private String contact;

    public Feedback(int uid, String content, String contact) {
        this.uid = uid;
        this.content = content;
        this.contact = contact;
    }

    public int getUid() { return uid; }
    public void setUid(int uid) { this.uid = uid; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}
