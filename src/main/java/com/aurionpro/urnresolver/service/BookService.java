package com.aurionpro.urnresolver.service;


import com.aurionpro.urnresolver.dto.BookResponse;
import com.aurionpro.urnresolver.exception.BookNotFoundException;
import com.aurionpro.urnresolver.exception.InvalidUrnException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class BookService {

    private final RestTemplate restTemplate;
    private final String googleBase;

    public BookService(RestTemplate restTemplate,
                       @Value("${external.googlebooks.base-url}") String googleBase) {
        this.restTemplate = restTemplate;
        this.googleBase = googleBase;
    }

    public BookResponse resolveUrn(String urn) {
        String isbn = extractIsbnFromUrn(urn);
        String url = googleBase + "?q=isbn:" + isbn;

        @SuppressWarnings("unchecked")
        Map<String, Object> gbResponse = restTemplate.getForObject(url, Map.class);

        if (gbResponse == null) {
            throw new BookNotFoundException("No response from Google Books for ISBN: " + isbn);
        }

        Object totalItemsObj = gbResponse.get("totalItems");
        int totalItems = 0;
        if (totalItemsObj instanceof Number) {
            totalItems = ((Number) totalItemsObj).intValue();
        }

        if (totalItems == 0) {
            throw new BookNotFoundException("No book found for ISBN: " + isbn);
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) gbResponse.get("items");
        Map<String, Object> first = (items != null && items.size() > 0) ? items.get(0) : null;
        @SuppressWarnings("unchecked")
        Map<String, Object> volumeInfo = (first != null) ? (Map<String, Object>) first.get("volumeInfo") : null;

        BookResponse resp = new BookResponse();
        resp.setUrn(urn);
        resp.setIsbn(isbn);
        resp.setRaw(gbResponse);

        if (volumeInfo != null) {
            resp.setTitle((String) volumeInfo.get("title"));
            resp.setAuthors((List<String>) volumeInfo.get("authors"));
            resp.setPublisher((String) volumeInfo.get("publisher"));
            resp.setPublishedDate((String) volumeInfo.get("publishedDate"));
            resp.setDescription((String) volumeInfo.get("description"));

            Object pc = volumeInfo.get("pageCount");
            if (pc instanceof Number) {
                resp.setPageCount(((Number) pc).intValue());
            }

            resp.setCategories((List<String>) volumeInfo.get("categories"));

            @SuppressWarnings("unchecked")
            Map<String, Object> imageLinks = (Map<String, Object>) volumeInfo.get("imageLinks");
            if (imageLinks != null) {
                resp.setThumbnail((String) imageLinks.get("thumbnail"));
            }
            resp.setInfoLink((String) volumeInfo.get("infoLink"));
        }

        return resp;
    }

    private String extractIsbnFromUrn(String urn) {
        if (urn == null) {
            throw new InvalidUrnException("URN cannot be null");
        }
        String[] parts = urn.split(":");
        if (parts.length != 3) {
            throw new InvalidUrnException("URN must be in format urn:isbn:<ISBN>");
        }
        if (!"urn".equalsIgnoreCase(parts[0]) || !"isbn".equalsIgnoreCase(parts[1])) {
            throw new InvalidUrnException("URN must start with 'urn:isbn:'");
        }
        String isbn = parts[2].trim();
        if (isbn.isEmpty()) {
            throw new InvalidUrnException("ISBN part is empty");
        }
        return isbn;
    }
}

