package com.demo.demo.controllers;

import com.demo.demo.DTO.ChatbotRequest;
import com.demo.demo.DTO.ChatbotResponse;
import com.demo.demo.serviceimplement.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotController {
    
    @Autowired
    private ChatbotService chatbotService;
    
    @PostMapping("/advice")
    public ResponseEntity<ChatbotResponse> getAdvice(@RequestBody ChatbotRequest request) {
        try {
            ChatbotResponse response = chatbotService.getInvestmentAdvice(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Chatbot controller is working!");
    }
}

