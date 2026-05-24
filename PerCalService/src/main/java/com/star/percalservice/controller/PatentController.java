package com.star.percalservice.controller;

import com.star.percalservice.model.dto.PatentDTO;
import com.star.percalservice.model.entity.Patent;
import com.star.percalservice.service.PatentService;
import com.star.percalservice.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/patent")
public class PatentController {

    @Autowired
    private PatentService patentService;

    @PostMapping("/list")
    public R list(@RequestBody(required = false) PatentDTO dto) {
        if (dto == null) dto = new PatentDTO();
        return patentService.list(dto);
    }

    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R add(@RequestPart("patent") Patent patent,
                 @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            patent.setAttachment(file.getBytes());
            patent.setOriginalFileName(file.getOriginalFilename());
        }
        return patentService.add(patent);
    }

    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R update(@RequestPart("patent") Patent patent,
                    @RequestPart(value = "file", required = false) MultipartFile file,
                    @RequestParam(value = "deleteAttachment", required = false) String deleteAttachment) throws IOException {
        if (file != null && !file.isEmpty()) {
            patent.setAttachment(file.getBytes());
            patent.setOriginalFileName(file.getOriginalFilename());
        } else if ("1".equals(deleteAttachment)) {
            patent.setAttachment(null);
            patent.setOriginalFileName(null);
        } else {
            Patent old = patentService.getById(patent.getId());
            if (old != null) {
                patent.setAttachment(old.getAttachment());
                patent.setOriginalFileName(old.getOriginalFileName());
            }
        }
        return patentService.update(patent);
    }

    @PostMapping("/delete")
    public R delete(@RequestParam("id") Integer id) {
        return patentService.delete(id);
    }

    @GetMapping("/attachment/{patentId}")
    public ResponseEntity<byte[]> downloadAttachment(@PathVariable Integer patentId) throws IOException {
        Patent patent = patentService.getById(patentId);
        if (patent == null || patent.getAttachment() == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] data = patent.getAttachment();
        String fileName = patent.getOriginalFileName();
        if (fileName == null || fileName.isEmpty()) {
            fileName = "patent_" + patentId + ".bin";
        }
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded);
        return ResponseEntity.ok().headers(headers).body(data);
    }

    @PostMapping("/changeStatus")
    public R changeStatus(@RequestParam("id") Integer id, @RequestParam("status") String status) {
        return patentService.changeStatus(id, status);
    }
}