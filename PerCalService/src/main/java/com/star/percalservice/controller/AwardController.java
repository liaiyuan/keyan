package com.star.percalservice.controller;

import com.star.percalservice.model.dto.AwardDTO;
import com.star.percalservice.model.entity.Award;
import com.star.percalservice.service.AwardService;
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
@RequestMapping("/api/award")
public class AwardController {

    @Autowired
    private AwardService awardService;

    @PostMapping("/list")
    public R list(@RequestBody(required = false) AwardDTO dto) {
        if (dto == null) dto = new AwardDTO();
        return awardService.list(dto);
    }

    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R add(@RequestPart("award") Award award,
                 @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            award.setAttachment(file.getBytes());
            award.setOriginalFileName(file.getOriginalFilename());
        }
        return awardService.add(award);
    }

    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R update(@RequestPart("award") Award award,
                    @RequestPart(value = "file", required = false) MultipartFile file,
                    @RequestParam(value = "deleteAttachment", required = false) String deleteAttachment) throws IOException {
        if (file != null && !file.isEmpty()) {
            award.setAttachment(file.getBytes());
            award.setOriginalFileName(file.getOriginalFilename());
        } else if ("1".equals(deleteAttachment)) {
            award.setAttachment(null);
            award.setOriginalFileName(null);
        } else {
            Award old = awardService.getById(award.getId());
            if (old != null) {
                award.setAttachment(old.getAttachment());
                award.setOriginalFileName(old.getOriginalFileName());
            }
        }
        return awardService.update(award);
    }

    @PostMapping("/delete")
    public R delete(@RequestParam("id") Integer id) {
        return awardService.delete(id);
    }

    @GetMapping("/attachment/{awardId}")
    public ResponseEntity<byte[]> downloadAttachment(@PathVariable Integer awardId) throws IOException {
        Award award = awardService.getById(awardId);
        if (award == null || award.getAttachment() == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] data = award.getAttachment();
        String fileName = award.getOriginalFileName();
        if (fileName == null || fileName.isEmpty()) {
            fileName = "award_" + awardId + ".bin";
        }
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded);
        return ResponseEntity.ok().headers(headers).body(data);
    }

    @PostMapping("/change-status")
    public R changeStatus(@RequestParam("id") Integer id, @RequestParam("status") String status) {
        return awardService.changeStatus(id, status);
    }
}