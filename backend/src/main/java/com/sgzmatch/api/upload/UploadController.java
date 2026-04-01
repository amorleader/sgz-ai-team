package com.sgzmatch.api.upload;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.config.CurrentUser;
import com.sgzmatch.models.entity.ScreenshotAsset;
import com.sgzmatch.models.repo.ScreenshotAssetRepository;
import com.sgzmatch.services.auth.UserAccountService;
import com.sgzmatch.services.audit.UserActionLogService;
import com.sgzmatch.services.recognition.ImagePreprocessService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping({"/api/v1/assets", "/api/v1/uploads"})
public class UploadController {

    private final ScreenshotAssetRepository screenshotAssetRepository;
    private final UserAccountService userAccountService;
    private final ImagePreprocessService imagePreprocessService;
    private final UserActionLogService userActionLogService;
    private final Path storageDir;

    public UploadController(ScreenshotAssetRepository screenshotAssetRepository,
                            UserAccountService userAccountService,
                            ImagePreprocessService imagePreprocessService,
                            UserActionLogService userActionLogService,
                            @Value("${app.upload.storage-dir:uploads}") String storageDir) {
        this.screenshotAssetRepository = screenshotAssetRepository;
        this.userAccountService = userAccountService;
        this.imagePreprocessService = imagePreprocessService;
        this.userActionLogService = userActionLogService;
        this.storageDir = Paths.get(storageDir).toAbsolutePath().normalize();
    }

    @PostMapping(path = {"/upload", "/images"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, Object>> upload(@RequestParam("category") String category,
                                                    @RequestPart(value = "files", required = false) List<MultipartFile> files,
                                                    @RequestPart(value = "file", required = false) MultipartFile file) throws Exception {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        Files.createDirectories(storageDir);
        List<MultipartFile> incoming = new ArrayList<>();
        if (files != null) {
            incoming.addAll(files);
        }
        if (file != null) {
            incoming.add(file);
        }
        if (incoming.isEmpty()) {
            throw new IllegalArgumentException("no upload file provided");
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (MultipartFile item : incoming) {
            Path savedFile = saveFile(item);
            ScreenshotAsset asset = new ScreenshotAsset();
            asset.setUserId(userId);
            asset.setCategory(category);
            asset.setStorageUrl(savedFile.toString());
            asset.setChecksumSha256(sha256(item.getBytes()));
            asset.setPreprocessStatus("SUCCESS");
            screenshotAssetRepository.save(asset);
            imagePreprocessService.preprocess(savedFile.toString(), category);
            items.add(Map.of("screenshotId", asset.getId(), "category", category, "url", asset.getStorageUrl()));
        }
        userActionLogService.log(userId, "UPLOAD", "SCREENSHOT", null, "count=" + incoming.size());
        return ApiResponse.ok(Map.of("uploadBatchId", "BATCH-" + System.currentTimeMillis(), "items", items));
    }

    private Path saveFile(MultipartFile file) throws Exception {
        String original = file.getOriginalFilename() == null ? "upload.png" : file.getOriginalFilename();
        String ext = ".png";
        int idx = original.lastIndexOf('.');
        if (idx >= 0 && idx < original.length() - 1) {
            ext = original.substring(idx);
        }
        Path target = storageDir.resolve(UUID.randomUUID() + ext).normalize();
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return target;
    }

    private String sha256(byte[] data) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
    }
}
