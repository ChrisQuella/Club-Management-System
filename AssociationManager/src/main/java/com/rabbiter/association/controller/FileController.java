package com.rabbiter.association.controller;

import com.rabbiter.association.msg.R;
import com.rabbiter.association.utils.IDUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件上传下载控制器
 */
@Controller
@RequestMapping("/file")
public class FileController extends BaseController {

    private static final Logger Log = LoggerFactory.getLogger(FileController.class);

    // 文件存储路径
    @Value("${file.upload.path:uploads}")
    private String uploadPath;

    // 允许的图片类型
    private static final List<String> IMAGE_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp");
    
    // 允许的文档类型
    private static final List<String> DOC_TYPES = Arrays.asList("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt");

    // 最大文件大小 10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @PostConstruct
    public void init() {
        // 创建上传目录
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 创建子目录
        new File(uploadPath + "/avatar").mkdirs();
        new File(uploadPath + "/logo").mkdirs();
        new File(uploadPath + "/activity").mkdirs();
        new File(uploadPath + "/attachment").mkdirs();
    }

    /**
     * 上传头像
     */
    @PostMapping("/upload/avatar")
    @ResponseBody
    public R uploadAvatar(@RequestParam("file") MultipartFile file) {
        return uploadFile(file, "avatar", IMAGE_TYPES);
    }

    /**
     * 上传社团Logo
     */
    @PostMapping("/upload/logo")
    @ResponseBody
    public R uploadLogo(@RequestParam("file") MultipartFile file) {
        return uploadFile(file, "logo", IMAGE_TYPES);
    }

    /**
     * 上传活动图片
     */
    @PostMapping("/upload/activity")
    @ResponseBody
    public R uploadActivityImage(@RequestParam("file") MultipartFile file) {
        return uploadFile(file, "activity", IMAGE_TYPES);
    }

    /**
     * 上传附件
     */
    @PostMapping("/upload/attachment")
    @ResponseBody
    public R uploadAttachment(@RequestParam("file") MultipartFile file) {
        List<String> allowedTypes = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "zip", "rar"
        );
        return uploadFile(file, "attachment", allowedTypes);
    }

    /**
     * 通用文件上传
     */
    private R uploadFile(MultipartFile file, String subDir, List<String> allowedTypes) {
        if (file == null || file.isEmpty()) {
            return R.error("请选择要上传的文件");
        }

        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            return R.error("文件大小不能超过10MB");
        }

        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        }

        // 检查文件类型
        if (!allowedTypes.contains(ext)) {
            return R.error("不支持的文件类型：" + ext);
        }

        try {
            // 生成新文件名
            String newFileName = IDUtils.makeIDByCurrent() + "." + ext;
            String relativePath = subDir + "/" + newFileName;
            String fullPath = uploadPath + "/" + relativePath;

            // 保存文件
            File destFile = new File(fullPath);
            file.transferTo(destFile);

            Log.info("文件上传成功：{}", fullPath);

            // 返回文件信息
            Map<String, Object> data = new HashMap<>();
            data.put("fileName", newFileName);
            data.put("originalName", originalFilename);
            data.put("path", relativePath);
            data.put("url", "/association/file/view/" + relativePath);
            data.put("size", file.getSize());

            return R.successData(data);
        } catch (IOException e) {
            Log.error("文件上传失败", e);
            return R.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 查看/下载文件
     */
    @GetMapping("/view/{subDir}/{fileName}")
    public void viewFile(@PathVariable String subDir, @PathVariable String fileName, 
                         HttpServletResponse response) {
        String filePath = uploadPath + "/" + subDir + "/" + fileName;
        File file = new File(filePath);

        if (!file.exists()) {
            try {
                response.sendError(404, "文件不存在");
            } catch (IOException e) {
                Log.error("发送错误响应失败", e);
            }
            return;
        }

        try {
            // 设置响应头
            String ext = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
            String contentType = getContentType(ext);
            response.setContentType(contentType);
            response.setContentLength((int) file.length());

            // 如果是图片，直接显示；否则下载
            if (!IMAGE_TYPES.contains(ext)) {
                response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            }

            // 输出文件
            try (InputStream is = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                os.flush();
            }
        } catch (IOException e) {
            Log.error("文件读取失败", e);
        }
    }

    /**
     * 删除文件
     */
    @PostMapping("/delete")
    @ResponseBody
    public R deleteFile(String path) {
        if (path == null || path.isEmpty()) {
            return R.error("文件路径不能为空");
        }

        // 安全检查，防止路径遍历攻击
        if (path.contains("..")) {
            return R.error("非法的文件路径");
        }

        String fullPath = uploadPath + "/" + path;
        File file = new File(fullPath);

        if (file.exists() && file.isFile()) {
            if (file.delete()) {
                Log.info("文件删除成功：{}", fullPath);
                return R.success();
            } else {
                return R.error("文件删除失败");
            }
        } else {
            return R.error("文件不存在");
        }
    }

    /**
     * 获取文件MIME类型
     */
    private String getContentType(String ext) {
        switch (ext) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            case "pdf":
                return "application/pdf";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls":
                return "application/vnd.ms-excel";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "ppt":
                return "application/vnd.ms-powerpoint";
            case "pptx":
                return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "txt":
                return "text/plain";
            case "zip":
                return "application/zip";
            case "rar":
                return "application/x-rar-compressed";
            default:
                return "application/octet-stream";
        }
    }
}
