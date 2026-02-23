package com.mycompany.smarttodolist.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mycompany.smarttodolist.dto.SubTask;
import okhttp3.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * GeminiService - Service để gọi Google Gemini AI API
 * Chức năng: Chia nhỏ task phức tạp thành các subtask cụ thể
 * 
 * @author SmartToDoList Team
 */
public class GeminiService {
    
    private static final String API_KEY;
    private static final String API_URL;
    private static final int TIMEOUT_SECONDS;
    
    private final OkHttpClient httpClient;
    private final Gson gson;
    
    // Static initializer - Load config
    static {
        Properties props = new Properties();
        try (InputStream input = GeminiService.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            
            if (input == null) {
                throw new RuntimeException("Không tìm thấy file config.properties");
            }
            
            props.load(input);
            API_KEY = props.getProperty("gemini.api.key");
            API_URL = props.getProperty("gemini.api.url");
            TIMEOUT_SECONDS = Integer.parseInt(props.getProperty("gemini.timeout.seconds", "30"));
            
            if (API_KEY == null || API_KEY.isEmpty()) {
                throw new RuntimeException("Gemini API key chưa được cấu hình trong config.properties");
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Không thể load cấu hình Gemini API", e);
        }
    }
    
    /**
     * Constructor
     */
    public GeminiService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }
    
    /**
     * Tạo subtasks từ task title bằng AI
     * 
     * @param taskTitle Tiêu đề công việc cần chia nhỏ
     * @return List các subtask được AI tạo ra
     * @throws IOException nếu có lỗi kết nối
     * @throws GeminiException nếu AI trả về lỗi hoặc format không đúng
     */
    public List<SubTask> generateSubTasks(String taskTitle) throws IOException, GeminiException {
        return generateSubTasks(taskTitle, null);
    }
    
    /**
     * Tạo subtasks từ task title và description bằng AI
     * 
     * @param taskTitle Tiêu đề công việc
     * @param taskDescription Mô tả chi tiết (có thể null)
     * @return List các subtask được AI tạo ra
     * @throws IOException nếu có lỗi kết nối
     * @throws GeminiException nếu AI trả về lỗi hoặc format không đúng
     */
    public List<SubTask> generateSubTasks(String taskTitle, String taskDescription) 
            throws IOException, GeminiException {
        
        // Validate input
        if (taskTitle == null || taskTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title không được rỗng");
        }
        
        // Tạo prompt
        String prompt = buildPrompt(taskTitle, taskDescription);
        
        // Gọi API
        String responseText = callGeminiAPI(prompt);
        
        // Parse response
        return parseSubTasksFromResponse(responseText);
    }
    
    /**
     * Xây dựng prompt template cho Gemini
     */
    private String buildPrompt(String taskTitle, String taskDescription) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("Bạn là trợ lý quản lý công việc thông minh. ");
        prompt.append("Hãy chia nhỏ công việc sau thành các bước cụ thể, chi tiết và dễ thực hiện.\n\n");
        
        prompt.append("Công việc: ").append(taskTitle).append("\n");
        
        if (taskDescription != null && !taskDescription.trim().isEmpty()) {
            prompt.append("Mô tả: ").append(taskDescription).append("\n");
        }
        
        prompt.append("\nYêu cầu:\n");
        prompt.append("1. Chia thành 5-10 bước cụ thể\n");
        prompt.append("2. Mỗi bước phải ngắn gọn, dễ hiểu (tối đa 100 ký tự)\n");
        prompt.append("3. Các bước phải theo thứ tự logic\n");
        prompt.append("4. Phản hồi CHÍNH XÁC theo định dạng JSON:\n\n");
        
        prompt.append("{\n");
        prompt.append("  \"subtasks\": [\n");
        prompt.append("    \"Bước 1: ...\",\n");
        prompt.append("    \"Bước 2: ...\",\n");
        prompt.append("    \"Bước 3: ...\"\n");
        prompt.append("  ]\n");
        prompt.append("}\n\n");
        
        prompt.append("QUAN TRỌNG: Chỉ trả về JSON, không có văn bản giải thích thêm.");
        
        return prompt.toString();
    }
    
    /**
     * Gọi Gemini API và trả về response text
     */
    private String callGeminiAPI(String prompt) throws IOException, GeminiException {
        // Tạo request body theo format của Gemini API
        JsonObject requestBody = new JsonObject();
        
        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        parts.add(part);
        content.add("parts", parts);
        contents.add(content);
        requestBody.add("contents", contents);
        
        // Cấu hình generation
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("temperature", 0.7);
        generationConfig.addProperty("maxOutputTokens", 1024);
        requestBody.add("generationConfig", generationConfig);
        
        String jsonBody = gson.toJson(requestBody);
        
        // Tạo HTTP request
        RequestBody body = RequestBody.create(
            jsonBody, 
            MediaType.parse("application/json; charset=utf-8")
        );
        
        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .addHeader("X-goog-api-key", API_KEY)
                .build();
        
        // Thực thi request
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error details";
                String friendlyMessage = parseFriendlyError(response.code(), errorBody);
                throw new GeminiException(friendlyMessage);
            }
            
            String responseBody = response.body().string();
            
            // Parse response để lấy text
            JsonObject responseJson = gson.fromJson(responseBody, JsonObject.class);
            
            if (!responseJson.has("candidates")) {
                throw new GeminiException("Response không chứa candidates: " + responseBody);
            }
            
            JsonArray candidates = responseJson.getAsJsonArray("candidates");
            if (candidates.size() == 0) {
                throw new GeminiException("Không có candidates trong response");
            }
            
            JsonObject candidate = candidates.get(0).getAsJsonObject();
            JsonObject contentObj = candidate.getAsJsonObject("content");
            JsonArray partsArray = contentObj.getAsJsonArray("parts");
            
            if (partsArray.size() == 0) {
                throw new GeminiException("Không có text trong response");
            }
            
            String text = partsArray.get(0).getAsJsonObject().get("text").getAsString();
            return text;
        }
    }
    
    /**
     * Parse response text từ AI thành List<SubTask>
     */
    private List<SubTask> parseSubTasksFromResponse(String responseText) throws GeminiException {
        try {
            // Loại bỏ markdown code block nếu có
            String cleanedText = responseText.trim();
            if (cleanedText.startsWith("```json")) {
                cleanedText = cleanedText.substring(7);
            }
            if (cleanedText.startsWith("```")) {
                cleanedText = cleanedText.substring(3);
            }
            if (cleanedText.endsWith("```")) {
                cleanedText = cleanedText.substring(0, cleanedText.length() - 3);
            }
            cleanedText = cleanedText.trim();
            
            // Parse JSON
            JsonObject jsonResponse = gson.fromJson(cleanedText, JsonObject.class);
            
            if (!jsonResponse.has("subtasks")) {
                throw new GeminiException("Response không có field 'subtasks'");
            }
            
            JsonArray subtasksArray = jsonResponse.getAsJsonArray("subtasks");
            List<SubTask> subTasks = new ArrayList<>();
            
            for (int i = 0; i < subtasksArray.size(); i++) {
                String content = subtasksArray.get(i).getAsString().trim();
                
                // Validate content
                if (!content.isEmpty() && content.length() <= 500) {
                    SubTask subTask = new SubTask(content);
                    subTasks.add(subTask);
                }
            }
            
            if (subTasks.isEmpty()) {
                throw new GeminiException("Không parse được subtask nào từ response");
            }
            
            return subTasks;
            
        } catch (Exception e) {
            throw new GeminiException("Lỗi khi parse response: " + e.getMessage() + 
                                     "\nResponse text: " + responseText, e);
        }
    }
    
    /**
     * Parse lỗi API thành thông báo thân thiện
     */
    private String parseFriendlyError(int code, String errorBody) {
        switch (code) {
            case 429:
                if (errorBody.contains("limit: 0")) {
                    return "API key không có quota.\n\n" +
                           "Hãy lấy API key miễn phí tại:\n" +
                           "https://aistudio.google.com/app/apikey\n\n" +
                           "Sau đó cập nhật vào file config.properties";
                }
                return "Gọi API quá nhiều lần. Vui lòng chờ vài phút rồi thử lại.";
            case 400:
                return "API key không hợp lệ hoặc request sai định dạng.";
            case 403:
                return "API key bị từ chối. Kiểm tra lại API key trong config.properties.";
            case 404:
                return "Model AI không tồn tại. Kiểm tra lại gemini.api.url trong config.properties.";
            case 500:
            case 503:
                return "Server Gemini đang gặp sự cố. Vui lòng thử lại sau.";
            default:
                return "Lỗi kết nối AI (HTTP " + code + "). Kiểm tra internet và API key.";
        }
    }
    
    /**
     * Custom exception cho Gemini service
     */
    public static class GeminiException extends Exception {
        public GeminiException(String message) {
            super(message);
        }
        
        public GeminiException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
