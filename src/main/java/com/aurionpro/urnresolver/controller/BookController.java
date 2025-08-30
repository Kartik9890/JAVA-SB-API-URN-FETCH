package com.aurionpro.urnresolver.controller;

import com.aurionpro.urnresolver.dto.BookResponse;
import com.aurionpro.urnresolver.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/book")
public class BookController {

    private final BookService svc;

    public BookController(BookService svc) {
        this.svc = svc;
    }

    @GetMapping("/resolve")
    public ResponseEntity<BookResponse> resolve(@RequestParam("urn") String urn) {
        BookResponse book = svc.resolveUrn(urn);
        return ResponseEntity.ok(book);
    }

    @PostMapping("/resolve")
    public ResponseEntity<BookResponse> resolvePost(@RequestBody Map<String, String> body) {
        String urn = body.get("urn");
        BookResponse book = svc.resolveUrn(urn);
        return ResponseEntity.ok(book);
    }
}
