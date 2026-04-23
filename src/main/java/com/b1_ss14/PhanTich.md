Phần 1: Phân tích Logic
Tại sao đơn hàng bị cập nhật sai?
Dựa vào đoạn code "hiện trường", lỗi nằm ở việc thiếu cơ chế kiểm soát Transaction.

Chế độ Auto-commit ngầm định: Trong nhiều cấu hình Hibernate/JDBC, nếu bạn không mở một Transaction cụ thể, mỗi lệnh session.update() có thể được thực thi như một giao dịch riêng lẻ (Auto-commit).

Lệnh thực thi ngay lập tức: Khi dòng order.setStatus("PAID") và session.update(order) chạy, Hibernate có thể đã đẩy thay đổi này xuống database ngay lập tức.

Lỗi xảy ra giữa chừng: Khi RuntimeException bị ném ra, chương trình nhảy thẳng vào khối catch. Tuy nhiên, vì không có lệnh Rollback, thay đổi ở bước 1 đã "trôi" vào database và được lưu lại.

Hành động thiếu: Vòng đời của Transaction trong đoạn code trên đang thiếu 3 lệnh then chốt:

session.beginTransaction(): Để gom các thao tác vào một đơn vị công việc duy nhất.

transaction.commit(): Để xác nhận lưu tất cả thay đổi nếu mọi thứ suôn sẻ.