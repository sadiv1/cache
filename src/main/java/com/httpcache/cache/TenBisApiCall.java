package com.httpcache.cache;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.net.ssl.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;

public class TenBisApiCall {
    public static void main(String[] args) throws Exception {
        // Disable SSL cert checks
        TrustManager[] trustAll = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }
        };

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustAll, new SecureRandom());

        HttpClient client = HttpClient.newBuilder()
                .sslContext(sslContext)
                .build();

        String url = "https://api.10bis.co.il/api/v1/Restaurants/30308";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)")
                .header("Accept", "application/json")
                .header("x-app-type", "web")
                .header("Origin", "https://www.10bis.co.il")
                .header("Referer", "https://www.10bis.co.il/")
                .header("Accept-Language", "en-US")
                .header("Cookie", getCookie())  // paste your real cookie string here
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + response.statusCode());
        System.out.println("Response:\n" + response.body());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        String name = root.path("nameEN").asText();
        double lat = root.path("addressLat").asDouble();
        double lon = root.path("addressLong").asDouble();
        double rating = root.path("rank").path("totalRank").asDouble();
        int numReviews = root.path("rank").path("numOfReviews").asInt();

        System.out.println("Name: " + name);
        System.out.println("Latitude: " + lat);
        System.out.println("Longitude: " + lon);
        System.out.println("Rating: " + rating);
        System.out.println("Number of Reviews: " + numReviews);
    }

    private static String getCookie() {
        return  "__cf_bm=xVCe6l4Zf3admypq7b3IEUyi03gWDxo6LiXO3unQU8o-1752519587-1.0.1.1-dumrjlmkWKQ9g9v9no3KoXsqGwwetKVMQJf3k3K5ktKnDwtWDJiRCQeBciT1pbXTjgjiZM9IVUuYJxlxsoS4b.jwUbgNb06iogKKg_3hcCk; _gcl_au=1.1.1626285633.1752519588; _ga=GA1.1.1353185774.1752519588; _clck=rzhad4%7C2%7Cfxl%7C0%7C2021; _hjSession_3646151=eyJpZCI6ImM2ODcyZGMyLWVjMWItNGQ2MS05NmM4LThjYTM5MzEwMDc3MCIsImMiOjE3NTI1MTk1ODg0ODIsInMiOjAsInIiOjAsInNiIjowLCJzciI6MCwic2UiOjAsImZzIjoxLCJzcCI6MH0=; _tt_enable_cookie=1; _ttp=01K054XH2P3YA569FNMDTP8RDW_.tt.2; intercom-id-nzqx6uu6=13115857-de55-45a4-b0f6-f722d7b5f2e8; intercom-session-nzqx6uu6=; intercom-device-id-nzqx6uu6=2d527f7b-963e-4638-8ebb-5b81e46ca8cf; _scid=RTCxY4b4Nl5ZVt2RytYzRm1FfeOddEKs; _ScCbts=%5B%5D; _fbp=fb.2.1752519592897.303982188250782782; _hjSessionUser_3646151=eyJpZCI6IjRkNDZmYmJkLWUxNTktNTc3Mi04YWZhLTQ0ZTI1ODgyMmI2MCIsImNyZWF0ZWQiOjE3NTI1MTk1ODg0ODIsImV4aXN0aW5nIjp0cnVlfQ==; __pxvid=c1b52fa4-60e4-11f0-ab5d-aee9bb66fe38; _scid_r=X7CxY4b4Nl5ZVt2RytYzRm1FfeOddEKshc5Ahg; _ga_LVQ58J7KHM=GS2.1.s1752519588$o1$g1$t1752520195$j60$l0$h1837593732; ttcsid_C8OBIHL9481U83L7HBGG=1752519590999::7i6O_bqr6DXsJf_thSSw.1.1752520195865; ttcsid=1752519590999::rWcq9it13-hIxgsTafMf.1.1752520195865; _clsk=9505jg%7C1752520195988%7C7%7C1%7Cz.clarity.ms%2Fcollect";
    }
}
