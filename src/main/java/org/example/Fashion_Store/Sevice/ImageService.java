package org.example.Fashion_Store.Sevice;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.cloudinary.utils.ObjectUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class  ImageService {

    @Autowired
    private Cloudinary cloudinary;

    public String saveImage(MultipartFile file) {

        try {
            Path filePath = Paths.get("image");
            Files.createDirectories(filePath);

            String fileName = String.format("%s.%s", (new Date()).getTime(), file.getContentType().split("/")[1]);

            // Lưu file có tên gốc vào thư mục image
            Files.copy(file.getInputStream(), filePath.resolve(fileName));

            return fileName;

        } catch (Exception e) {
            e.printStackTrace();

        }

        return null;
    }




    public List<String> saveImages(List<MultipartFile> files) {
        List<String> imageUrls = new ArrayList<>();

        try {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    Map uploadResult = cloudinary.uploader().upload(
                            file.getBytes(),
                            ObjectUtils.asMap("folder", "products") // lưu ảnh vào folder "products"
                    );
                    String imageUrl = uploadResult.get("secure_url").toString(); // lấy link ảnh
                    imageUrls.add(imageUrl);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Lưu thất bại
        }

        return imageUrls; // Trả về danh sách link ảnh
    }

}
