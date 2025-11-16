package tn.esprit.SmartMeet.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.SmartMeet.DAO.Entities.File;
import tn.esprit.SmartMeet.DAO.Entities.FileModel;
import tn.esprit.SmartMeet.DAO.Repositories.FileRepository;

import java.util.List;
import java.util.Map;

@Service
public class FileServiceImpl implements FileService {

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private FileRepository fileRepository;

    @Override
    public File saveFile(File file) {
        return fileRepository.save(file);
    }

    @Override
    public void removeFile(String id) {
        fileRepository.deleteById(id);

    }


    @Override
    public File getFileById(String id) {
        return fileRepository.findById(id).orElse(null);
    }

    @Override
    public List<File> listFiles() {
        return fileRepository.findAll();
    }

    @Override
    public ResponseEntity<String> uploadFile(MultipartFile multipartFile, String folderName) {
        return null;
    }

    @Override
    public ResponseEntity<Map> uploadFile(FileModel fileModel, String folderName) {
        try {
            // Vérification des entrées
            if (fileModel.getName().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File name is required"));
            }
            if (fileModel.getFile().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File is required"));
            }

            // Sauvegarder les informations dans l'entité File
            File file = new File();
            file.setName(fileModel.getName());

            // Télécharger le fichier sur Cloudinary
            String fileUrl = cloudinaryService.uploadFile(fileModel.getFile(), folderName);
            if (fileUrl == null) {
                return ResponseEntity.status(500).body(Map.of("error", "File upload failed"));
            }

            file.setUrl(fileUrl);

            // Sauvegarder les métadonnées dans MongoDB
            fileRepository.save(file);

            // Retourner l'URL du fichier uploadé
            return ResponseEntity.ok().body(Map.of("url", file.getUrl()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "An error occurred while uploading the file"));
        }
    }
}
