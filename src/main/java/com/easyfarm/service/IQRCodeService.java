package com.easyfarm.service;

import java.util.List;

public interface IQRCodeService {

    String generateTraceQRCode(Integer traceabilityId);

    List<String> batchGenerateQRCode(List<Integer> traceabilityIds);

    byte[] getQRCodeImage(String traceCode);

    void deleteQRCode(String qrCodeUrl);
}
