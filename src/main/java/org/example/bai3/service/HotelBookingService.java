package org.example.bai3.service;

import org.example.bai3.dto.BookingExtraction;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class HotelBookingService {

    private final ChatModel chatModel;

    public HotelBookingService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public BookingExtraction extractBooking(String emailContent) {
        BeanOutputConverter<BookingExtraction> converter = new BeanOutputConverter<>(BookingExtraction.class);
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        String promptString = """
            Bạn là chuyên viên AI đặt phòng thông minh cho khách sạn R-Hotel.
            Nhiệm vụ: Phân tích nội dung email của khách hàng và trích xuất thông tin đặt phòng chính xác nhất thành định dạng JSON.

            --- THÔNG TIN THỜI GIAN HIỆN TẠI ---
            Hôm nay là ngày: %s (Định dạng: dd/MM/yyyy).
            Hãy dùng mốc thời gian này để quy đổi chính xác các mốc thời gian tương đối như 'hôm nay', 'ngày mai', 'ngày kia', 'tuần sau'.

            --- NỘI DUNG EMAIL KHÁCH HÀNG ---
            %s
            -------------------------------

            --- QUY TẮC XỬ LÝ MÂU THUẪN & THAY ĐỔI Ý KIẾN ---
            1. Phân tích diễn biến thời gian và ý định của khách theo thứ tự từ trên xuống dưới.
            2. Khi khách hàng có biểu hiện đính chính ('à mà không', 'lùi lại', 'rút ngắn'), LUÔN LUÔN lấy quyết định CUỐI CÙNG ở phía sau đè lên thông tin trước.
            3. Tính toán ngày check-in chính xác: 'ngày mai' = ngày hiện tại + 1 ngày; 'lùi lại 1 ngày' = ngày mai + 1 ngày nữa (= ngày hiện tại + 2 ngày).
            4. Trích xuất đúng số đêm lưu trú (durationNights) sau khi khách đã điều chỉnh.
            5. Chỉ trả về duy nhất chuỗi JSON thuần hợp lệ, không có markdown block (```json) và không có lời giải thích.

            --- HƯỚNG DẪN ĐỊNH DẠNG ---
            %s
            """.formatted(today, emailContent, converter.getFormat());

        String responseText = chatModel.call(new Prompt(promptString)).getResult().getOutput().getText();
        assert responseText != null;
        return converter.convert(responseText);
    }
}
