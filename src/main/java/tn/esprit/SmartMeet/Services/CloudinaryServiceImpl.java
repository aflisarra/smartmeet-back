package tn.esprit.SmartMeet.Services;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.SmartMeet.DAO.Entities.File;
import tn.esprit.SmartMeet.DAO.Repositories.FileRepository;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class CloudinaryServiceImpl implements CloudinaryService {

    @Resource
    private Cloudinary cloudinary;

    @Autowired
    private FileRepository fileRepository;

    @Override
   /* public String uploadFile(MultipartFile file, String folderName) {
        try {
            HashMap<Object, Object> options = new HashMap<>();
            options.put("folder", folderName);

            // 1. Upload vers Cloudinary
            Map uploadedFile = cloudinary.uploader().upload(file.getBytes(), options);

            // 2. Récupérer l'URL sécurisée
            String publicId = (String) uploadedFile.get("public_id");
            String url = cloudinary.url().secure(true).generate(publicId);

            // 3. Créer et sauvegarder un objet File (MongoDB)
            File fileEntity = new File();
            fileEntity.setName(file.getOriginalFilename());
            fileEntity.setUrl(url);

            fileRepository.save(fileEntity);

            // 4. Retourner l’URL
            return url;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }*/

    public String uploadFile(MultipartFile file, String folderName) {
        try {
            // ✅ Supprimer les espaces inutiles
            String cleanedFolder = folderName.trim();

            HashMap<Object, Object> options = new HashMap<>();
            options.put("folder", cleanedFolder); // ← dossier sans espace
            options.put("type", "upload");
            options.put("resource_type", "auto");

            // 1. Upload vers Cloudinary
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), options);


            // 🔥 2. Récupérer directement l'URL publique HTTPS
            String secureUrl = (String) uploadResult.get("secure_url");

            // 3. Créer et sauvegarder un objet File (MongoDB)
            File fileEntity = new File();
            fileEntity.setName(file.getOriginalFilename());
            fileEntity.setUrl(secureUrl); // ✅ on stocke bien l'URL publique

            fileRepository.save(fileEntity);

            // 4. Retourner l’URL
            return secureUrl;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String grayscaleImage(String originalUrl) {
        String publicId = extractPublicId(originalUrl);
        return cloudinary.url()
                .transformation(new Transformation().effect("grayscale"))
                .generate(publicId);
    }

    public String extractPublicId(String url) {
        // Exemple d'URL :
        // https://res.cloudinary.com/mon_compte/image/upload/v1234567890/dossier1/mon_image.jpg

        int index = url.indexOf("/upload/");
        if (index == -1) {
            throw new IllegalArgumentException("URL Cloudinary invalide : " + url);
        }
        String afterUpload = url.substring(index + "/upload/".length());

        // Supprimer la version (ex: v1234567890/)
        if (afterUpload.startsWith("v")) {
            int slashIndex = afterUpload.indexOf('/');
            if (slashIndex != -1) {
                afterUpload = afterUpload.substring(slashIndex + 1);
            }
        }

        // Supprimer l'extension (.jpg, .png, ...)
        int dotIndex = afterUpload.lastIndexOf('.');
        if (dotIndex != -1) {
            afterUpload = afterUpload.substring(0, dotIndex);
        }

        return afterUpload;
    }



}
