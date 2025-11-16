package tn.esprit.SmartMeet.DAO.Entities;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class FileModel {
    private String name;
    private MultipartFile file; // Can be image, video, PDF, etc.



}
