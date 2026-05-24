package com.star.percalservice.controller;

import com.star.percalservice.model.dto.PaperDTO;
import com.star.percalservice.model.entity.Paper;
import com.star.percalservice.service.PaperService;
import com.star.percalservice.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;

@RestController
@RequestMapping("/api/paper")
public class PaperController {

    @Autowired
    private PaperService paperService;

    @PostMapping("/list")
    public R list(@RequestBody(required = false) PaperDTO paperDTO) {
        if (paperDTO == null) paperDTO = new PaperDTO();
        return paperService.list(paperDTO);
    }

    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R add(@RequestPart("paper") Paper paper,
                 @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            paper.setAttachment(file.getBytes());
            paper.setOriginalFileName(file.getOriginalFilename());
        }
        return paperService.add(paper);
    }

    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R update(@RequestPart("paper") Paper paper,
                    @RequestPart(value = "file", required = false) MultipartFile file,
                    @RequestParam(value = "deleteAttachment", required = false) String deleteAttachment) throws IOException {
        if (file != null && !file.isEmpty()) {
            paper.setAttachment(file.getBytes());
            paper.setOriginalFileName(file.getOriginalFilename());
        } else if ("1".equals(deleteAttachment)) {
            paper.setAttachment(null);
            paper.setOriginalFileName(null);
        } else {
            Paper old = paperService.getById(paper.getId());
            if (old != null) {
                paper.setAttachment(old.getAttachment());
                paper.setOriginalFileName(old.getOriginalFileName());
            }
        }
        return paperService.update(paper);
    }

    @PostMapping("/delete")
    public R delete(@RequestParam("id") Integer id) {
        return paperService.delete(id);
    }

    @GetMapping("/attachment/{paperId}")
    public ResponseEntity<byte[]> downloadAttachment(@PathVariable Integer paperId) throws IOException {
        Paper paper = paperService.getById(paperId);
        if (paper == null || paper.getAttachment() == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] data = paper.getAttachment();
        String fileName = paper.getOriginalFileName();
        if (fileName == null || fileName.isEmpty()) {
            fileName = "paper_" + paperId + ".bin";
        }
        String encoded = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded);
        return ResponseEntity.ok().headers(headers).body(data);
    }
}