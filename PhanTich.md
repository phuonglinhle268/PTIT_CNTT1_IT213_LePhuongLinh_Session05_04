PHẦN 1: GIẢI PHÁP THIẾT KẾ VÀ PHÂN TÁCH PHIÊN CHAT

Hệ thống chuyển đổi từ lưu trữ cục bộ (In-Memory) sang mô hình 
Bộ nhớ hội thoại bền vững tập trung (External Persistent Memory) với MySQL:

Tách rời trạng thái (Stateless Services): Toàn bộ các Pods của Spring Boot hoạt động ở chế độ Stateless. 
Không có dữ liệu ngữ cảnh nào được giữ cố định trong RAM của JVM. 
Mọi trạng thái hội thoại được quản lý độc lập tại tầng Database thông qua JdbcChatMemory và JdbcTemplate.

Phân tách phiên độc lập dựa trên conversationId:

Mỗi khách hàng/phiên làm việc được định danh bằng một chuỗi định danh duy nhất (conversationId).

conversationId đóng vai trò là khóa phân vùng ngữ cảnh trong bảng lưu trữ của MySQL. 
Khi truy vấn, hệ thống chỉ trích xuất đúng các bản ghi lịch sử thuộc về ID này.

Cơ chế xử lý Session ID động & Phòng thủ:

Nếu Client gửi lên conversationId (các lượt chat tiếp theo): Hệ thống sử dụng trực tiếp để nạp lại ngữ cảnh cũ.

Nếu Client không truyền hoặc gửi chuỗi rỗng (lượt chat đầu tiên): 
Controller tự động sinh một mã UUID.randomUUID().toString() mới, gán vào ngữ cảnh của MessageChatMemoryAdvisor, 
đồng thời phản hồi lại conversationId này về phía Client để duy trì cho các request tiếp theo.


PHẦN 3: THUYẾT MINH KIẾN TRÚC ĐỒNG BỘ DỮ LIỆU

Giải pháp này giải quyết triệt để các bài toán phân tán và mở rộng hệ thống (Scale-out):

Chu trình đồng bộ dữ liệu qua Interceptor/Advisor:

Trước khi gọi LLM (Pre-Call): Khi request đến bất kỳ Pod nào, 
MessageChatMemoryAdvisor trích xuất activeConversationId từ ngữ cảnh 
và thực hiện truy vấn SQL (SELECT ... WHERE conversation_id = ?) thông qua MySQL 
để lấy danh sách tin nhắn cũ gần nhất gộp vào Prompt gửi tới LLM.

Sau khi LLM phản hồi (Post-Call): Tin nhắn mới của người dùng và câu trả lời của AI 
tự động được JdbcChatMemory lưu lại vào cơ sở dữ liệu (INSERT INTO ...).

Hoạt động nhất quán sau Load Balancer:

Do MySQL đóng vai trò là "Single Source of Truth", 
không phụ thuộc vào việc Load Balancer định tuyến Round-Robin hay Least Connection tới Pod A, Pod B hay Pod C.

Bất kỳ Pod nào nhận được request chỉ cần dựa vào conversationId là có thể tải đầy đủ lịch sử hội thoại trước đó.

Khả năng chịu lỗi và phục hồi (Resilience):

Khi các Pod bị tắt, khởi động lại, cập nhật rolling-update hoặc xảy ra sự cố sập container, 
dữ liệu hội thoại vẫn được bảo toàn nguyên vẹn trong MySQL Database. 
Khách hàng có thể tiếp tục hội thoại mà không bị ngắt quãng trải nghiệm.