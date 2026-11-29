package com.framaFriend.backend.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

// Validates an uploaded image by its real content and re-encodes it
@Component
public class ImageProcessor {

    // Checked from the file header, before the image is decoded into memory
    private static final long MAX_SOURCE_PIXELS = 25_000_000L;
    private static final int MAX_OUTPUT_SIDE = 1200;

    public record ProcessedImage(byte[] data, String extension) {
    }

    public ProcessedImage process(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("No file was uploaded");
        }

        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(file.getBytes()))) {
            // The format is detected from the bytes, never from the file name or Content-Type
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("The file is not a valid JPEG or PNG image");
            }

            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName().toLowerCase();
                boolean png = format.equals("png");
                if (!png && !format.equals("jpeg")) {
                    throw new IllegalArgumentException("Only JPEG and PNG images are allowed");
                }

                reader.setInput(input);
                long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                if (pixels > MAX_SOURCE_PIXELS) {
                    throw new IllegalArgumentException("The image is too large (max 25 megapixels)");
                }

                BufferedImage source = reader.read(0);
                BufferedImage result = redraw(source, png);

                // Writing a fresh image drops all metadata, including GPS location
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                if (!ImageIO.write(result, png ? "png" : "jpg", out)) {
                    throw new IllegalArgumentException("The image could not be processed");
                }
                return new ProcessedImage(out.toByteArray(), png ? ".png" : ".jpg");
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("The image could not be read");
        }
    }

    // Shrinks big images and normalises the colour type (JPEG cannot store transparency)
    private BufferedImage redraw(BufferedImage source, boolean png) {
        int width = source.getWidth();
        int height = source.getHeight();
        double scale = Math.min(1.0, (double) MAX_OUTPUT_SIDE / Math.max(width, height));
        int newWidth = Math.max(1, (int) Math.round(width * scale));
        int newHeight = Math.max(1, (int) Math.round(height * scale));

        boolean keepAlpha = png && source.getColorModel().hasAlpha();
        BufferedImage output = new BufferedImage(newWidth, newHeight,
                keepAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);

        Graphics2D graphics = output.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(source, 0, 0, newWidth, newHeight, null);
        } finally {
            graphics.dispose();
        }
        return output;
    }
}
