package com.framaFriend.backend.storage;

import java.util.Optional;

// The rest of the app only knows this interface, so S3 can replace the disk later
public interface ImageStorage {

    void save(String filename, byte[] data);

    Optional<byte[]> load(String filename);

    void delete(String filename);
}
