package com.example;

import jakarta.enterprise.context.Conversation;
import jakarta.enterprise.context.ConversationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@ConversationScoped
public class UserRegConv implements Serializable {
    @Inject
    private Conversation conversation;
    private String name;
    private String email;

    // 会話開始
    public void begin() {
        // 既に会話スコープが開始されていないかチェック
        if (conversation.isTransient()) {
            // 開始されていなければ開始
            conversation.begin();
        }
    }

    // 会話終了
    public String complete() {
        // 登録処理（省略）
        // 会話スコープを終了し、完了画面に遷移させる
        conversation.end();
        return "complete.xhtml?faces-redirect=true";
    }

    // 会話を開始していない状態で end() を呼ぶと IllegalStateException になることの確認用
    public void endWithoutCheck() {
        conversation.end();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
