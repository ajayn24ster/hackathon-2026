package com.ai.document_summary_generator;

import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.web.multipart.MultipartFile;

public class WordUtil {

    public static String extract(MultipartFile file) throws Exception {

        try (XWPFDocument doc =
                     new XWPFDocument(file.getInputStream())) {

            XWPFWordExtractor extractor =
                    new XWPFWordExtractor(doc);

            return extractor.getText();
        }
    }
}