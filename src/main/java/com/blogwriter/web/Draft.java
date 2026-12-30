package com.blogwriter.web;

import com.blogwriter.form.Category;
import com.blogwriter.form.Memo;
import com.blogwriter.form.Mood;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 작성 중인 글입니다. 로그인 없이 쓰므로 DB가 아니라 세션에 둡니다. */
public class Draft implements Serializable {

    private static final long serialVersionUID = 1L;

    private Category category;
    private Mood mood = Mood.FRIENDLY;
    private String nickname = "";
    private Map<String, String> values = new HashMap<>();
    private List<String> keywords = new ArrayList<>();
    private List<String> customKeywords = new ArrayList<>();
    private String post = "";
    private Set<String> confirmed = new HashSet<>();

    public Memo toMemo() {
        return Memo.of(category, values);
    }

    /** 카테고리를 고르고 필수 칸을 모두 적었으면 다음 단계로 갈 수 있습니다. */
    public boolean isReady() {
        return category != null && toMemo().missingRequired().isEmpty();
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Mood getMood() {
        return mood;
    }

    public void setMood(Mood mood) {
        this.mood = mood;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Map<String, String> getValues() {
        return values;
    }

    public void setValues(Map<String, String> values) {
        this.values = new HashMap<>(values);
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = new ArrayList<>(keywords);
    }

    public List<String> getCustomKeywords() {
        return customKeywords;
    }

    public String getPost() {
        return post;
    }

    public void setPost(String post) {
        this.post = post;
    }

    /** 사용자가 "맞는 내용"이라고 확인한 항목의 id입니다. */
    public Set<String> getConfirmed() {
        return confirmed;
    }
}
