package com.example.exam_support_dtu.utils;

public class SearchUtils {

    /**
     * Chuẩn hóa chuỗi phục vụ việc so sánh tìm kiếm:
     * - Đưa về chữ thường (lowercase)
     * - Thay thế mọi khoảng trắng/ký tự đặc biệt thành định dạng chung "_"
     * - Cắt bỏ dấu "_" ở đầu và cuối chuỗi
     */
    public static String normalizeForSearch(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }

        // Đưa về chữ thường
        String normalized = input.trim().toLowerCase();

        // Loại bỏ hoàn toàn khoảng trắng và mọi ký tự đặc biệt dùng làm ký tự phân tách
        normalized = normalized.replaceAll("[\\\\/:*?\"<>|\\s,\\-_\\.\\(\\)\\[\\]\\{\\}]+", "");

        return normalized;
    }
}
