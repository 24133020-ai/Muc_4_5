package vn.iotstar.service;

import java.nio.file.Path;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface IStorageService {

    void init();

    void delete(String storeFilename) throws Exception;

    Path load(String filename);

    Resource loadAsResource(String filename);

    void store(MultipartFile file, String storeFilename);

    String getSorageFilename(MultipartFile file, String id);

    /** Kiểm tra là file ảnh, đặt tên UUID, lưu vào uploads/ rồi trả về tên file. File rỗng/null -> trả null. */
    String storeImage(MultipartFile file);

    /** Xóa file, bỏ qua mọi lỗi (file không tồn tại, tên rỗng...). */
    void deleteQuietly(String storeFilename);
}
