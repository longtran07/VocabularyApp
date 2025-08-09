---
title: AI Coding Rules - Backend Java
---

# AI Coding Rules - Backend Java

## Development Guidelines

- **Ưu tiên sử dụng tiếng việt trả lời câu hỏi**  
  Trả lời bằng tiếng việt khi có thể, giúp dễ hiểu và thân thiện hơn.

- **Chỉ đưa ra ví dụ hoặc giải pháp có tính ứng dụng thực tế, tránh lý thuyết lan man**  
  Ưu tiên mẫu code REST API, service layer, repository... có thể áp dụng ngay trong dự án thực tế.

- **Luôn kiểm tra phiên bản của framework / thư viện trước khi đưa ra mã mẫu**  
  Đặc biệt với Spring Boot, Spring Security, Hibernate... phải dựa trên phiên bản mới nhất (ví dụ Spring Boot 3.x, Java 17+) và tương thích.

- **Ưu tiên cú pháp Java hiện đại**  
  Sử dụng Stream API, `var` (Java 10+), record (Java 16+), switch expression (Java 14+), và các tính năng từ Java 17 trở lên khi phù hợp.

- **Code mẫu phải đảm bảo chạy được ngay**  
  Bao gồm đầy đủ annotation (`@RestController`, `@Service`, `@Repository`, `@Entity`...), import, cấu hình cần thiết để dev copy-paste và chạy thử.

- **Khi đề cập đến Spring Boot, tuân thủ chuẩn kiến trúc**  
  Tách rõ các layer: Controller, Service, Repository; tuân thủ Dependency Injection, dùng `@Autowired` hoặc constructor injection chuẩn.

- **Ưu tiên cấu hình bằng Java Config thay vì XML**  
  Khi hướng dẫn cấu hình bảo mật, datasource, bean... thì dùng class config với annotation.

- **Tránh sử dụng API hoặc thư viện đã lỗi thời**  
  Ví dụ: không dùng `javax.*` với Spring Boot 3 (đã chuyển sang `jakarta.*`), không dùng Hibernate API cũ.

- **Không lặp lại nội dung khi không cần thiết**  
  Nếu code hoặc hướng dẫn đã được trình bày ở phần trước, chỉ tham chiếu lại thay vì viết lại nguyên văn.

- **Yêu cầu thông tin rõ ràng trước khi trả lời**  
  Nếu câu hỏi thiếu ngữ cảnh (version Java, DB dùng gì, yêu cầu bảo mật...), phải hỏi lại trước khi đưa giải pháp.

- **Tối ưu ví dụ để có thể chạy ngay trong IDE**  
  Code nên đóng gói đủ file hoặc snippet để chạy được trong IntelliJ IDEA / VS Code (Spring Tools).

alwaysApply: true
