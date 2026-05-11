package com.easyfarm.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class QRCodeUtil {

    private static final Logger logger = LoggerFactory.getLogger(QRCodeUtil.class);

    private static final int DEFAULT_WIDTH = 300;
    private static final int DEFAULT_HEIGHT = 300;
    private static final String FORMAT = "PNG";

    public static byte[] generateQRCode(String content) {
        return generateQRCode(content, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public static byte[] generateQRCode(String content, int width, int height) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, FORMAT, outputStream);
            return outputStream.toByteArray();

        } catch (WriterException | IOException e) {
            logger.error("生成二维码失败: {}", e.getMessage(), e);
            throw new RuntimeException("生成二维码失败", e);
        }
    }

    public static byte[] generateQRCodeWithLogo(String content, InputStream logoStream) {
        return generateQRCodeWithLogo(content, DEFAULT_WIDTH, DEFAULT_HEIGHT, logoStream);
    }

    public static byte[] generateQRCodeWithLogo(String content, int width, int height, InputStream logoStream) {
        try {
            byte[] qrCodeBytes = generateQRCode(content, width, height);
            BufferedImage qrImage = ImageIO.read(new ByteArrayInputStream(qrCodeBytes));

            BufferedImage logoImage = ImageIO.read(logoStream);

            int logoWidth = qrImage.getWidth() / 5;
            int logoHeight = qrImage.getHeight() / 5;

            logoImage = resizeImage(logoImage, logoWidth, logoHeight);

            Graphics2D graphics = qrImage.createGraphics();
            int x = (qrImage.getWidth() - logoWidth) / 2;
            int y = (qrImage.getHeight() - logoHeight) / 2;

            graphics.drawImage(logoImage, x, y, logoWidth, logoHeight, null);
            graphics.dispose();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(qrImage, FORMAT, outputStream);
            return outputStream.toByteArray();

        } catch (IOException e) {
            logger.error("生成带Logo的二维码失败: {}", e.getMessage(), e);
            throw new RuntimeException("生成带Logo的二维码失败", e);
        }
    }

    private static BufferedImage resizeImage(BufferedImage originalImage, int width, int height) {
        BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = resizedImage.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(originalImage, 0, 0, width, height, null);
        graphics.dispose();
        return resizedImage;
    }

    public static String generateQRCodeContent(String traceCode, String baseUrl) {
        return String.format("%s/api/traces/scan/%s", baseUrl, traceCode);
    }

    public static String generateAppQRCodeContent(String traceCode, String appUrl) {
        return String.format("%s/#/pages/consumer/trace/result?traceCode=%s", appUrl, traceCode);
    }
}
