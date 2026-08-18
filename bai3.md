- Bài 3: Tối ưu Prompt — Email đặt phòng mâu thuẫn (Edge Case)

- 1. Cấu trúc Prompt hoàn chỉnh với tham số động:
    - Bạn là chuyên viên AI đặt phòng thông minh cho khách sạn R-Hotel.
    - Nhiệm vụ: Phân tích nội dung email của khách hàng và trích xuất thông tin đặt phòng chính xác nhất thành định dạng JSON.
    - Tham số thời gian hiện tại: Cung cấp mốc ngày hôm nay dạng {currentDate} (dd/MM/yyyy) để AI quy đổi các mốc thời gian tương đối như 'ngày mai', 'lùi lại 1 ngày'.
    - Quy tắc xử lý mâu thuẫn: Khi khách hàng có biểu hiện đính chính, thay đổi ý định ('à mà không', 'lùi lại', 'rút ngắn'), LUÔN LUÔN ưu tiên lấy quyết định CUỐI CÙNG ở phía sau đè lên thông tin trước.
    - Ràng buộc đầu ra: Chỉ trả về chuỗi JSON thuần hợp lệ, không bọc trong markdown block và không thêm lời giải thích.
    - Hướng dẫn định dạng: Đính kèm {formatInstructions} sinh ra từ BeanOutputConverter của BookingExtraction.

- 2. Hướng dẫn chi tiết cách thức AI xử lý thông tin mâu thuẫn:
    - Cơ chế ghi đè trạng thái (State Override): Mô hình đọc ngữ cảnh theo dòng thời gian, thiết lập trạng thái ban đầu sau đó cập nhật lại giá trị khi gặp từ khóa chỉnh sửa.
    - Quy đổi thời gian tuyệt đối: Dùng mốc hôm nay ({currentDate}) làm điểm neo để tính toán ngày check-in chính xác.

- 3. Prompt mẫu điền sẵn dữ liệu để test:
    - Bạn là chuyên viên AI đặt phòng thông minh cho khách sạn R-Hotel.
    - Nhiệm vụ: Phân tích nội dung email của khách hàng và trích xuất thông tin đặt phòng chính xác nhất thành định dạng JSON.
    - Hôm nay là ngày: 16/07/2026.
    - Nội dung email: Chào lễ tân, tôi tên là Minh. Tôi định đặt phòng Suite cho 3 ngày bắt đầu từ ngày mai. À mà không, mai tôi bận đột xuất nên cho tôi check-in lùi lại 1 ngày nhé, và tôi rút ngắn chuyến đi xuống còn 2 ngày thôi. Có gì liên hệ lại tôi.
    - Quy tắc: Đính chính thì lấy câu sau đè câu trước; Hôm nay 16/07 -> ngày mai 17/07 -> lùi lại 1 ngày = 18/07/2026; durationNights = 2; roomType = Suite.
    - Hướng dẫn định dạng: {"guestName":"string","checkInDate":"string","durationNights":number,"roomType":"string"}

- 4. Minh chứng kết quả thực tế (JSON sạch chuẩn xác do AI trả về):
    - {"guestName":"Minh","checkInDate":"18/07/2026","durationNights":2,"roomType":"Suite"}

- 5. Chi tiết mã nguồn đã triển khai trong project:
    - Record BookingExtraction.java trong package org.example.bai3.dto.
    - Service HotelBookingService.java trong package org.example.bai3.service.