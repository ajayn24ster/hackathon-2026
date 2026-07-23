package com.ai.document_summary_generator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;


@Service
public class ResumeSummaryService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Autowired
    private RestTemplate restTemplate;

    public String summarize(MultipartFile file) throws Exception {
        String resume=SensitiveDataMasker.mask(extractText(file));

        String prompt = """
                Summarize the following resume.

                Give output in sections:

                Candidate Summary
                Experience
                Skills
                Projects
                Strengths

                Resume:

                """ + resume;

        String body = """
        {
          "contents": [
            {
              "parts": [
                {
                  "text": "%s"
                }
              ]
            }
          ]
        }
        """.formatted(prompt.replace("\"", "\\\""));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        String url =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.6-flash:generateContent?key="
                        + apiKey;

        ResponseEntity<String> response =
                restTemplate.postForEntity(url, entity, String.class);

        return response.getBody();
    }
    private String extractText(MultipartFile file) throws Exception {

        String name = file.getOriginalFilename().toLowerCase();

        if (name.endsWith(".pdf")) {
            return PdfUtil.extract(file);
        }

        if (name.endsWith(".docx")) {
            return WordUtil.extract(file);
        }

        if (name.endsWith(".txt")) {
            return new String(file.getBytes());
        }

        throw new RuntimeException("Unsupported file type");
    }
}