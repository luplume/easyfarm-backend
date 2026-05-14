package com.easyfarm.service;

public interface IAiService {

    String generateFarmerAutoReply(Long sessionId, Integer farmerId);

    String generatePlatformServiceReply(Long sessionId, String userMessage, Integer userId);

    String chatWithPlatformService(String userMessage, Long sessionId, String currentIdentityType);

    void asyncGenerateAndPushFarmerReply(Long sessionId, Integer farmerId, Integer consumerUserId);

    void asyncGenerateAndPushPlatformReply(Long sessionId, String userMessage, Integer senderUserId);
}
