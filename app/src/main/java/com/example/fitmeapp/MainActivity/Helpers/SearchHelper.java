package com.example.fitmeapp.MainActivity.Helpers;

import java.util.ArrayList;
import java.util.List;

public class SearchHelper {

    public interface Searchable<T> {
        String getSearchText(T item);
    }

    public static <T> List<T> search(List<T> originalList, String query, Searchable<T> extractor) {
        List<T> filteredList = new ArrayList<>();

        if (query == null || query.trim().isEmpty()) {
            return originalList;
        }

        String lowerQuery = query.toLowerCase().trim();

        for (T item : originalList) {
            if (extractor.getSearchText(item).toLowerCase().contains(lowerQuery)) {
                filteredList.add(item);
            }
        }

        return filteredList;
    }
}
