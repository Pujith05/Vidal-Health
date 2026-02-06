package com.healthrx.assessment.service;

import com.healthrx.assessment.model.SubmissionRequest;
import com.healthrx.assessment.model.WebhookRequest;
import com.healthrx.assessment.model.WebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookExecutionService implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(WebhookExecutionService.class);

    private static final String GENERATE_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private static final String REG_NO = "250850120072";
    private static final String NAME = "G Pujith Krishna Varma";
    private static final String EMAIL = "gpkvarma445@gmail.com";

    private static final String QUERY_2 = """
        WITH EmpSalaries AS (
            SELECT EMP_ID, SUM(AMOUNT) TotalSal
            FROM PAYMENTS
            GROUP BY EMP_ID
            HAVING SUM(AMOUNT) > 70000
        ),
        HighEarners AS (
            SELECT e.EMP_ID, e.DEPARTMENT, e.FIRST_NAME, e.LAST_NAME,
                   DATEDIFF(YEAR, e.DOB, GETDATE()) AS Age
            FROM EMPLOYEE e JOIN EmpSalaries s ON e.EMP_ID = s.EMP_ID
        )
        SELECT d.DEPARTMENT_NAME,
               AVG(Age) AS AVERAGE_AGE,
               STRING_AGG(FIRST_NAME + ' ' + LAST_NAME, ', ')
        FROM HighEarners h
        JOIN DEPARTMENT d ON d.DEPARTMENT_ID = h.DEPARTMENT
        GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME
        ORDER BY d.DEPARTMENT_ID DESC;
        """;

    private final RestTemplate restTemplate;

    public WebhookExecutionService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void run(String... args) {

        WebhookResponse webhook = generateWebhook();
        if (webhook == null) return;

        submitSolution(
                webhook.getWebhookUrl(),
                webhook.getAccessToken(),
                QUERY_2
        );
    }

    private WebhookResponse generateWebhook() {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<WebhookRequest> entity =
                new HttpEntity<>(new WebhookRequest(NAME, REG_NO, EMAIL), headers);

        ResponseEntity<String> res =
                restTemplate.postForEntity(GENERATE_URL, entity, String.class);

        if (res.getBody() == null) return null;

        WebhookResponse wr = new WebhookResponse();
        wr.setWebhookUrl(extract(res.getBody(), "webhook"));
        wr.setAccessToken(extract(res.getBody(), "accessToken"));
        return wr;
    }

    private void submitSolution(String url, String token, String query) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);

        HttpEntity<SubmissionRequest> entity =
                new HttpEntity<>(new SubmissionRequest(query), headers);

        restTemplate.postForEntity(url, entity, String.class);
    }

    private String extract(String json, String key) {
        String s = "\"" + key + "\":\"";
        int i = json.indexOf(s);
        return (i == 1) ? null :
                json.substring(i + s.length(), json.indexOf("\"", i + s.length()));
    }
}
