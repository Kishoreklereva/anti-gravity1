package com.complisutra.common.filestorage;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobClientBuilder;
import com.azure.storage.blob.models.BlobProperties;
import com.complisutra.common.util.ComplisutraUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageAdapter {
    @Autowired
    BlobClientBuilder client;

    public String upload(MultipartFile file, String prefixName) {
        if(file != null && file.getSize() > 0) {
            try {
                String fileName = ComplisutraUtil.currentLoginUser.get().getUsername()+"_"+ ComplisutraUtil.dateTimeSupplier.get()+"_"+prefixName;
                client.blobName(fileName).buildClient().upload(file.getInputStream(),file.getSize());
                return fileName;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public byte[] getFile(String name) {
        try {
            File temp = new File(name);
            BlobProperties properties = client.blobName(name).buildClient().downloadToFile(temp.getPath());
            BlobClient blobClient = client.blobName(name).buildClient();

            String fileUrl = blobClient.getBlobUrl();
            System.out.println("File URL: " + fileUrl);
            System.out.println("hhhhh:"+ properties);
            
            byte[] content = Files.readAllBytes(Paths.get(temp.getPath()));
            temp.delete();
            return content;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean deleteFile(String name) {
        try {
            client.blobName(name).buildClient().delete();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

    }
}

