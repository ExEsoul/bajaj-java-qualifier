package com.bajaj.qualifier;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class StartupRunner implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {

        String name = "Manish Shinde";
        String regNo = "ADT24SOCBD108";
        String email = "shindemanish7788@gmail.com";

        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> reqBody = new HashMap<>();
        reqBody.put("name", name);
        reqBody.put("regNo", regNo);
        reqBody.put("email", email);

        HttpEntity<Map<String, String>> req = new HttpEntity<>(reqBody, headers);

        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        ResponseEntity<String> res = rt.postForEntity(url, req, String.class);

        System.out.println("response: " + res.getBody());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode json = mapper.readTree(res.getBody());

        String webhookUrl = json.get("webhook").asText();
        String token = json.get("accessToken").asText();

        System.out.println("webhook: " + webhookUrl);
        System.out.println("token: " + token);

        // last 2 digits of regNo = 08, even so question 2
        String query = "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, " +
                "COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
                "FROM EMPLOYEE e1 " +
                "JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
                "LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT " +
                "AND e2.DOB > e1.DOB " +
                "GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME " +
                "ORDER BY e1.EMP_ID DESC";

        HttpHeaders headers2 = new HttpHeaders();
        headers2.setContentType(MediaType.APPLICATION_JSON);
        headers2.set("Authorization", token);

        Map<String, String> answerBody = new HashMap<>();
        answerBody.put("finalQuery", query);

        HttpEntity<Map<String, String>> answerReq = new HttpEntity<>(answerBody, headers2);

        ResponseEntity<String> answerRes = rt.postForEntity(webhookUrl, answerReq, String.class);

        System.out.println("final response: " + answerRes.getBody());
    }
}
