package tn.esprit.SmartMeet.Services;

import org.springframework.http.ResponseEntity;
import tn.esprit.SmartMeet.DAO.Entities.File;
import tn.esprit.SmartMeet.DAO.Entities.FileModel;

import java.util.List;
import java.util.Map;

public interface FileService {
    File saveFile(File file); // Save a file
    void removeFile(String id); // Delete a file by ID
    File getFileById(String id); // Get a file by ID
    List<File> listFiles(); // List all files
    ResponseEntity<String> uploadFile(org.springframework.web.multipart.MultipartFile multipartFile, String folderName); // Upload file to Cloudinary and save metadata


    ResponseEntity<Map> uploadFile(FileModel fileModel, String folderName);
}

