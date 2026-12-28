
package com.codepulse.controller;

import com.codepulse.model.AnalysisReport;
import com.codepulse.service.CodeAnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final CodeAnalysisService analysisService;

    public AnalysisController(CodeAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping(
            value = "/analyze",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public AnalysisReport analyze(
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please upload a Java file."
            );
        }

        if (file.getOriginalFilename() == null
                || !file.getOriginalFilename().toLowerCase().endsWith(".java")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only .java files are allowed."
            );
        }

        if (file.getSize() > 1_000_000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "File size must be under 1 MB."
            );
        }

        try {
            String source = new String(
                    file.getBytes(), StandardCharsets.UTF_8
            );

            return analysisService.analyze(
                    file.getOriginalFilename(), source
            );

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read the uploaded file."
            );
        }
    }
}
