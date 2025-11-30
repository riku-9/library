package com.example.demo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LibraryService {

    @Autowired
    private LibraryRepository repository;

    public List<Library> search(Library condition) {

        List<Library> all = repository.findAll();
        List<Library> results = new ArrayList<>();

        // 入力値を単語ごとに分割
        String[] titleWords = splitWords(condition.getTitle());
        String[] authorWords = splitWords(condition.getAuthor());
        String[] publisherWords = splitWords(condition.getPublisher());

        for (Library lib : all) {
            if (matchWords(lib.getTitle(), titleWords)
                && matchWords(lib.getAuthor(), authorWords)
                && matchWords(lib.getPublisher(), publisherWords)) {

                results.add(lib);
            }
        }

        return results;
    }

    // 空/nullなら空配列を返す
    private String[] splitWords(String str) {
        if (str == null || str.isBlank()) return new String[0];
        return str.trim().split("\\s+");
    }

    // 単語すべてが含まれているか判定
    private boolean matchWords(String text, String[] words) {
        if (words.length == 0) return true;
        if (text == null) return false;

        for (String w : words) {
            if (!text.contains(w)) return false;
        }
        return true;
    }
}


