package com.framaFriend.backend.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.framaFriend.backend.dto.ProductResponse;
import com.framaFriend.backend.entity.Product;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.storage.ImageStorage;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductImageService {

    private final ProductService productService;
    private final ImageProcessor imageProcessor;
    private final ImageStorage imageStorage;

    @Transactional
    public ProductResponse upload(Long productId, MultipartFile file, AuthenticatedUser user) {
        // Ownership first, so a stranger cannot even test uploads on someone else's product
        Product product = productService.findOwned(productId, user);

        ImageProcessor.ProcessedImage image = imageProcessor.process(file);
        String newFile = UUID.randomUUID() + image.extension();
        imageStorage.save(newFile, image.data());

        String oldFile = product.getImageFile();
        product.setImageFile(newFile);

        // Commit: the old file is unused now. Rollback: the new file is unused.
        cleanUpAfterTransaction(oldFile, newFile);
        return productService.toResponse(product);
    }

    @Transactional
    public ProductResponse remove(Long productId, AuthenticatedUser user) {
        Product product = productService.findOwned(productId, user);

        String oldFile = product.getImageFile();
        product.setImageFile(null);

        cleanUpAfterTransaction(oldFile, null);
        return productService.toResponse(product);
    }

    @Transactional(readOnly = true)
    public Optional<byte[]> load(String filename) {
        return imageStorage.load(filename);
    }

    // Files are deleted only after we know whether the database change really happened
    private void cleanUpAfterTransaction(String fileToDeleteOnCommit, String fileToDeleteOnRollback) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                String unused = status == STATUS_COMMITTED ? fileToDeleteOnCommit : fileToDeleteOnRollback;
                if (unused != null) {
                    imageStorage.delete(unused);
                }
            }
        });
    }
}
