package tn.esprit.SmartMeet.Services;

import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryService {




    String uploadFile(MultipartFile file, String folderName);

    String grayscaleImage(String uploadedUrl);
}
