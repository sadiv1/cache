package com.httpcache.cache;

import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

public class ApiHttpCaller {

    public static void main(String[] args) {
        RestTemplate restTemplate = new RestTemplate();

        String baseUrl = "http://localhost:8080/cache";

        String print = restTemplate.getForObject(baseUrl + "/print", String.class);
        System.out.println("📦 " + print);

        // PUT a=1
        String putUrl1 = baseUrl + "/put?key=a&value=1";
        ResponseEntity<String> response1 = restTemplate.postForEntity(putUrl1, null, String.class);
        System.out.println("✅ " + response1.getBody());

        // PUT b=2
        String putUrl2 = baseUrl + "/put?key=b&value=2";
        ResponseEntity<String> response2 = restTemplate.postForEntity(putUrl2, null, String.class);
        System.out.println("✅ " + response2.getBody());

        // GET a
        String getUrl = baseUrl + "/get?key=a";
        String getResult = restTemplate.getForObject(getUrl, String.class);
        System.out.println("🔍 a = " + getResult);

        // PUT d=4
        String putUrl3 = baseUrl + "/put?key=d&value=4";
        restTemplate.postForEntity(putUrl3, null, String.class);

        // GET b (אמור להימחק מהקאש)
        String getB = restTemplate.getForObject(baseUrl + "/get?key=b", String.class);
        System.out.println("🔍 b = " + getB);

        // הדפס מצב הקאש
        print = restTemplate.getForObject(baseUrl + "/print", String.class);
        System.out.println("📦 " + print);
    }
}