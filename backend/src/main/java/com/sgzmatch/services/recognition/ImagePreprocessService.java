package com.sgzmatch.services.recognition;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Service;

@Service
public class ImagePreprocessService {

    public Map<String, Object> preprocess(String fileName, String category) {
        if (!"HERO".equalsIgnoreCase(category)) {
            return Map.of("fileName", fileName, "status", "SUCCESS", "blocks", 1);
        }
        try {
            BufferedImage src = ImageIO.read(new File(fileName));
            if (src == null) {
                return Map.of("fileName", fileName, "status", "FAILED", "reason", "invalid image");
            }
            BufferedImage enhanced = enhance(src);
            List<HeroRegionCrop> crops = splitHeroRegions(fileName, src, enhanced);
            return Map.of("fileName", fileName, "status", "SUCCESS", "blocks", crops.size());
        } catch (Exception ex) {
            return Map.of("fileName", fileName, "status", "FAILED", "reason", ex.getMessage());
        }
    }

    public List<HeroRegionCrop> splitHeroRegions(String fileName) {
        try {
            BufferedImage src = ImageIO.read(new File(fileName));
            if (src == null) {
                return List.of();
            }
            BufferedImage enhanced = enhance(src);
            return splitHeroRegions(fileName, src, enhanced);
        } catch (Exception ex) {
            return List.of();
        }
    }

    private List<HeroRegionCrop> splitHeroRegions(String fileName, BufferedImage sourceImage, BufferedImage detectImage) throws Exception {
        Path sourcePath = Paths.get(fileName).toAbsolutePath();
        Path outDir = sourcePath.getParent().resolve("processed");
        Files.createDirectories(outDir);

        int width = detectImage.getWidth();
        int height = detectImage.getHeight();
        int[] rowInk = new int[height];
        for (int y = 0; y < height; y++) {
            int dark = 0;
            for (int x = 0; x < width; x++) {
                int gray = gray(detectImage.getRGB(x, y));
                if (gray < 160) {
                    dark++;
                }
            }
            rowInk[y] = dark;
        }

        int rowThreshold = Math.max(18, (int) (width * 0.04));
        List<int[]> ranges = new ArrayList<>();
        int start = -1;
        for (int y = 0; y < height; y++) {
            if (rowInk[y] > rowThreshold && start < 0) {
                start = y;
            }
            if ((rowInk[y] <= rowThreshold || y == height - 1) && start >= 0) {
                int end = (rowInk[y] <= rowThreshold) ? y - 1 : y;
                if (end - start >= 24) {
                    ranges.add(new int[] {start, end});
                }
                start = -1;
            }
        }

        if (ranges.isEmpty()) {
            ranges = estimateUniformRows(height);
        }

        ranges.sort(Comparator.comparingInt(a -> a[0]));
        List<HeroRegionCrop> crops = new ArrayList<>();
        int idx = 0;
        for (int[] range : ranges) {
            int y1 = Math.max(0, range[0]);
            int y2 = Math.min(height - 1, range[1]);
            int h = Math.max(1, y2 - y1 + 1);

            int nameX = (int) (width * 0.04);
            int nameW = (int) (width * 0.60);
            int starX = (int) (width * 0.66);
            int starW = (int) (width * 0.30);

            BufferedImage name = safeCrop(sourceImage, nameX, y1, nameW, h);
            BufferedImage star = safeCrop(sourceImage, starX, y1, starW, h);
            if (name == null || star == null) {
                continue;
            }

            Path namePath = outDir.resolve(sourcePath.getFileName().toString() + "_r" + idx + "_name.png");
            Path starPath = outDir.resolve(sourcePath.getFileName().toString() + "_r" + idx + "_star.png");
            ImageIO.write(name, "png", namePath.toFile());
            ImageIO.write(star, "png", starPath.toFile());
            crops.add(new HeroRegionCrop(namePath.toString(), starPath.toString(), idx));
            idx++;
        }
        return crops;
    }

    private BufferedImage enhance(BufferedImage src) {
        BufferedImage gray = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int g = gray(src.getRGB(x, y));
                int stretched = Math.max(0, Math.min(255, (int) ((g - 110) * 1.8 + 128)));
                int bw = stretched > 148 ? 255 : 0;
                gray.setRGB(x, y, new Color(bw, bw, bw).getRGB());
            }
        }
        float[] sharpenKernel = {
            0, -1, 0,
            -1, 5, -1,
            0, -1, 0
        };
        ConvolveOp op = new ConvolveOp(new Kernel(3, 3, sharpenKernel), ConvolveOp.EDGE_NO_OP, null);
        BufferedImage out = new BufferedImage(gray.getWidth(), gray.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        op.filter(gray, out);
        return out;
    }

    private BufferedImage safeCrop(BufferedImage src, int x, int y, int w, int h) {
        int sx = Math.max(0, x);
        int sy = Math.max(0, y);
        int sw = Math.min(src.getWidth() - sx, w);
        int sh = Math.min(src.getHeight() - sy, h);
        if (sw <= 0 || sh <= 0) {
            return null;
        }
        return src.getSubimage(sx, sy, sw, sh);
    }

    private List<int[]> estimateUniformRows(int height) {
        List<int[]> rows = new ArrayList<>();
        int rowH = Math.max(24, height / 16);
        int y = 0;
        while (y < height) {
            int end = Math.min(height - 1, y + rowH - 1);
            rows.add(new int[] {y, end});
            y += rowH;
        }
        return rows;
    }

    private int gray(int rgb) {
        int r = (rgb >> 16) & 0xff;
        int g = (rgb >> 8) & 0xff;
        int b = rgb & 0xff;
        return (r * 30 + g * 59 + b * 11) / 100;
    }

    public record HeroRegionCrop(String nameImagePath, String starImagePath, int index) {
    }

    public Map<String, Object> preprocess(String fileName) {
        return Map.of(
            "fileName", fileName,
            "crop", false,
            "enhance", false,
            "binarize", false,
            "status", "SUCCESS"
        );
    }
}
