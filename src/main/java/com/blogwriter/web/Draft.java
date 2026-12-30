package com.blogwriter.web;

import com.blogwriter.form.Category;
import com.blogwriter.form.Memo;
import com.blogwriter.form.Mood;
import com.blogwriter.writing.InfoBlock;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 작성 중인 글입니다. 로그인 없이 쓰므로 DB가 아니라 세션에 두고, 브라우저에도 맡겨 둡니다. */
public class Draft implements Serializable {

    private static final long serialVersionUID = 1L;

    private Category category;
    private Mood mood = Mood.MINE;
    private String nickname = "";
    private Map<String, String> values = new HashMap<>();
    private List<String> keywords = new ArrayList<>();
    private List<String> customKeywords = new ArrayList<>();
    private String post = "";
    private String placedInfo = "";
    private Set<String> confirmed = new HashSet<>();

    public Memo toMemo() {
        return Memo.of(category, values);
    }

    /** 카테고리를 고르고 필수 칸을 모두 적었으면 다음 단계로 갈 수 있습니다. */
    public boolean isReady() {
        return category != null && toMemo().missingRequired().isEmpty();
    }

    /** 받은 글이 있어야 마무리를 쓸 수 있습니다. */
    public boolean hasPost() {
        return isReady() && !post.isEmpty();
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

    String getPlacedInfo() {
        return placedInfo;
    }

    /** 브라우저에 맡겨 둔 글을 그대로 되살립니다. */
    void restorePost(String post, String placedInfo) {
        this.post = post;
        this.placedInfo = post.contains(placedInfo) ? placedInfo : "";
    }

    /** 받은 글을 저장하면서 위치·주차 안내를 넣습니다. */
    public void setPost(String post) {
        this.post = post;
        if (post.isEmpty() || InfoBlock.isMarked(post)) {
            placedInfo = "";
        }
        updateInfo();
    }

    /** 글에 넣어 둔 안내를 지금 메모에 맞춥니다. 사용자가 글에서 고치거나 지운 안내는 건드리지 않습니다. */
    public void updateInfo() {
        InfoBlock info = InfoBlock.of(toMemo());
        if (post.isEmpty() || (!placedInfo.isEmpty() && placedInfo.equals(info.text()))) {
            return;
        }
        if (placedInfo.isEmpty() && !info.isEmpty() && post.contains(info.text())) {
            // 전에 안내까지 넣어 완성한 글을 다시 붙여넣은 경우입니다.
            placedInfo = info.text();
            return;
        }
        post = placedInfo.isEmpty()
                ? info.placeIn(post)
                : post.replace(placedInfo, info.text()).replaceAll("\\n{3,}", "\n\n").strip();
        placedInfo = info.text();
    }

    /** 브라우저에 맡길 내용입니다. 아직 아무것도 고르지 않았으면 비어 있습니다. */
    public List<DraftBackup.Item> getBackup() {
        return DraftBackup.write(this);
    }

    /** 사용자가 "맞는 내용"이라고 확인한 항목의 id입니다. */
    public Set<String> getConfirmed() {
        return confirmed;
    }
}
