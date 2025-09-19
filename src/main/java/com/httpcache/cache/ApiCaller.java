package com.httpcache.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ApiCaller {

    public static void main(String[] args) throws FileNotFoundException {

//        ObjectMapper objectMapper = new ObjectMapper();
//        File file = new File("/Users/sadiv/IdeaProjects/Fun/src/url.txt");
////        Scanner myReader = new Scanner(file);
////        List<String> list = new ArrayList<>()
////        while (myReader.hasNextLine()) {
////            String data = myReader.nextLine();
////            System.out.println(data);
////        }

//        if (file.exists()) {
//            try (FileReader reader = new FileReader(file)) {
//
//                List<String> list = objectMapper.readValue(reader, List.class);
//                System.out.println(list);
//            } catch (IOException e) {
//                System.err.println("❌ Failed to restore snapshot: " + e.getMessage());
//            }
//        }



        RestTemplate restTemplate = new RestTemplate();
        String response = restTemplate.getForObject("https://medium.com/containermind/how-to-create-a-kubernetes-cluster-on-aws-in-few-minutes-89dda10354f4", String.class);
        System.out.println("📡 Response: " + response);
    }


}

