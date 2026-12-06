package com.example;

import jakarta.ejb.Stateful;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** 9.2.2 の動作確認用。クライアント（HTTP セッション）ごとに状態を保持する。 */
@Stateful
public class CartBean implements Serializable {
    private final List<String> items = new ArrayList<>();

    public void add(String item) {
        if (item == null || item.isBlank()) {
            throw new InvalidItemException("invalid item");
        }
        items.add(item);
    }

    public List<String> getItems() {
        return new ArrayList<>(items);
    }
}
