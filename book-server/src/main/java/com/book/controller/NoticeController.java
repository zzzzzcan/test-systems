package com.book.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.bean.Notice;
import com.book.common.Result;
import com.book.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @Value("${file.upload-dir:./uploads/}")
    private String uploadDir;

    @GetMapping("/page")
    public Result getPage(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String keyword) {
        Page<Notice> page = new Page<>(pageNum, pageSize);
        return Result.success(noticeService.search(page, keyword));
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(noticeService.getById(id));
    }

    @GetMapping("/recent")
    public Result listRecent() {
        return Result.success(noticeService.listRecent());
    }

    @PostMapping
    public Result add(@RequestParam("title") String title,
                     @RequestParam("content") String content,
                     @RequestParam(value = "file", required = false) MultipartFile file) {
        Notice notice = new Notice();
        notice.setTitle(title);
        notice.setContent(content);
        
        // 处理文件上传
        if (file != null && !file.isEmpty()) {
            try {
                // 确保上传目录存在
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                
                // 生成唯一文件名
                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String newFilename = System.currentTimeMillis() + extension;
                String filePath = uploadDir + newFilename;
                
                // 保存文件
                file.transferTo(new File(filePath));
                
                // 设置文件信息
                notice.setFileName(originalFilename);
                notice.setFilePath(newFilename);
                notice.setFileSize(file.getSize());
            } catch (Exception e) {
                e.printStackTrace();
                return Result.error("文件上传失败");
            }
        }
        
        if (noticeService.save(notice)) {
            return Result.success();
        }
        return Result.error("添加失败");
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Integer id,
                        @RequestParam("title") String title,
                        @RequestParam("content") String content,
                        @RequestParam(value = "file", required = false) MultipartFile file,
                        @RequestParam(value = "deleteFile", required = false) Boolean deleteFile) {
        
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        
        notice.setTitle(title);
        notice.setContent(content);
        
        // 删除旧文件
        if (deleteFile != null && deleteFile && notice.getFilePath() != null) {
            File oldFile = new File(uploadDir + notice.getFilePath());
            if (oldFile.exists()) {
                oldFile.delete();
            }
            notice.setFileName(null);
            notice.setFilePath(null);
            notice.setFileSize(null);
        }
        
        // 处理新文件上传
        if (file != null && !file.isEmpty()) {
            // 先删除旧文件
            if (notice.getFilePath() != null) {
                File oldFile = new File(uploadDir + notice.getFilePath());
                if (oldFile.exists()) {
                    oldFile.delete();
                }
            }
            
            try {
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                
                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String newFilename = System.currentTimeMillis() + extension;
                String filePath = uploadDir + newFilename;
                
                file.transferTo(new File(filePath));
                
                notice.setFileName(originalFilename);
                notice.setFilePath(newFilename);
                notice.setFileSize(file.getSize());
            } catch (Exception e) {
                e.printStackTrace();
                return Result.error("文件上传失败");
            }
        }
        
        if (noticeService.updateById(notice)) {
            return Result.success();
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        Notice notice = noticeService.getById(id);
        if (notice != null && notice.getFilePath() != null) {
            // 删除关联文件
            File file = new File(uploadDir + notice.getFilePath());
            if (file.exists()) {
                file.delete();
            }
        }
        
        if (noticeService.removeById(id)) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    public Result batchDelete(@RequestBody List<Integer> ids) {
        for (Integer id : ids) {
            Notice notice = noticeService.getById(id);
            if (notice != null && notice.getFilePath() != null) {
                File file = new File(uploadDir + notice.getFilePath());
                if (file.exists()) {
                    file.delete();
                }
            }
        }
        
        if (noticeService.removeByIds(ids)) {
            return Result.success();
        }
        return Result.error("批量删除失败");
    }

    // 文件下载接口
    @GetMapping("/download/{id}")
    public void download(@PathVariable Integer id, HttpServletResponse response) {
        Notice notice = noticeService.getById(id);
        if (notice == null || notice.getFilePath() == null) {
            return;
        }
        
        try {
            File file = new File(uploadDir + notice.getFilePath());
            if (!file.exists()) {
                return;
            }
            
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + 
                URLEncoder.encode(notice.getFileName(), "UTF-8") + "\"");
            
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = fis.read(buffer)) > 0) {
                    os.write(buffer, 0, len);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
