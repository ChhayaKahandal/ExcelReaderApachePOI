package com.excelapachepoi.excel_data_processor.controller;

import com.excelapachepoi.excel_data_processor.entity.User;
import com.excelapachepoi.excel_data_processor.exception.FileProcessingException;
import com.excelapachepoi.excel_data_processor.service.ExcelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/excel")
@RequiredArgsConstructor
public class ExcelController
{

    private final ExcelService excelService;

    @PostMapping("/upload")
    public ResponseEntity<List<User>> uploadFile(
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty())
        {
            throw new FileProcessingException("File is empty");
        }

        List<User> users = excelService.processExcel(file);

        return ResponseEntity.ok(users);
    }
}