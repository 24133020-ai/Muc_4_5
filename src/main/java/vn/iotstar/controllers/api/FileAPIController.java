package vn.iotstar.controllers.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.exception.BusinessException;
import vn.iotstar.model.Response;
import vn.iotstar.service.IStorageService;

/**
 * Upload ảnh riêng, trả về TÊN FILE.
 * Dùng cho chế độ GraphQL: GraphQL không nhận file, nên AJAX upload ảnh ở đây trước,
 * rồi gửi tên file trong mutation (giống "images": "trung.jpg" trong bài giảng).
 */
@RestController
@RequestMapping("/api/upload")
public class FileAPIController {

    private final IStorageService storageService;

    public FileAPIController(IStorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> upload(@RequestParam("file") MultipartFile file) {
        String name = storageService.storeImage(file);
        if (name == null) {
            throw new BusinessException("Chưa chọn file");
        }
        return ResponseEntity.ok(new Response(true, "Upload thành công", name));
    }
}
