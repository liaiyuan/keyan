package com.star.percalservice.controller;

import com.star.percalservice.model.dto.ResearchProjectDTO;
import com.star.percalservice.model.entity.ResearchProject;
import com.star.percalservice.service.ResearchProjectService;
import com.star.percalservice.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/project")
public class ResearchProjectController {

    @Autowired
    private ResearchProjectService researchProjectService;

    @PostMapping("/list")
    public R list(@RequestBody(required = false) ResearchProjectDTO dto) {
        if (dto == null) dto = new ResearchProjectDTO();
        return researchProjectService.list(dto);
    }

    @PostMapping("/add")
    public R add(@RequestPart("project") ResearchProject project,
                 @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            project.setAttachment(file.getBytes());           // 存储文件内容
            project.setOriginalFileName(file.getOriginalFilename()); // 存储原始文件名
        }
        return researchProjectService.add(project);
    }

    @PostMapping("/update")
    public R update(@RequestPart("project") ResearchProject project,
                    @RequestPart(value = "file", required = false) MultipartFile file,
                    @RequestParam(value = "deleteAttachment", required = false) String deleteAttachment) throws IOException {
        if (file != null && !file.isEmpty()) {
            project.setAttachment(file.getBytes());
            project.setOriginalFileName(file.getOriginalFilename());
        } else if ("1".equals(deleteAttachment)) {
            project.setAttachment(null);
            project.setOriginalFileName(null);   // 同时清除原文件名
        } else {
            // 未上传新文件也未删除 -> 保留原附件（从数据库取出）
            ResearchProject old = researchProjectService.getById(project.getId());
            if (old != null) {
                project.setAttachment(old.getAttachment());
                project.setOriginalFileName(old.getOriginalFileName());
            }
        }
        return researchProjectService.update(project);
    }

    @PostMapping("/delete")
    public R delete(@RequestParam("id") Integer id) {
        return researchProjectService.delete(id);
    }


    @GetMapping("/attachment/{projectId}")
    public ResponseEntity<byte[]> downloadAttachment(@PathVariable Integer projectId) {
        ResearchProject project = researchProjectService.getById(projectId);
        if (project == null || project.getAttachment() == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] data = project.getAttachment();

        // 获取原文件名，如果没有则生成默认名
        String fileName = project.getOriginalFileName();
        if (fileName == null || fileName.isEmpty()) {
            fileName = "proof_" + projectId + ".bin";
        }

        // 处理中文文件名乱码（使用 RFC 5987 编码）
        String encodedFileName = "";
        try {
            encodedFileName = java.net.URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            encodedFileName = fileName;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);

        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}