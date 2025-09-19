package com.httpcache.cache;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cache")
public class CacheController {

    private final CacheService service;

    public CacheController(CacheService service) {
        this.service = service;
    }

    @PostMapping("/put")
    public String put(@RequestParam String key, @RequestParam String value) {
        service.put(key, value);
        return "✅ Stored: " + key + " = " + value;
    }

    @GetMapping("/get")
    public String get(@RequestParam String key) {
        return service.get(key);
    }

    @GetMapping("/print")
    public String print() {
        return service.print();
    }
}
