# Phần 1: Thiết kế kiến trúc (Architecture Design)

## 1. Các Module & mối quan hệ

Hệ thống gồm các Entity chính:

- **Order**
    - Lưu thông tin đơn hàng tổng
    - Quan hệ: 1 - N với OrderDetail

- **OrderDetail**
    - Lưu từng sản phẩm trong đơn
    - Quan hệ:
        - N - 1 với Order
        - N - 1 với Product

- **Product**
    - Thông tin sản phẩm (tên, giá, tồn kho)
    - Quan hệ: N - 1 với Vendor

- **Vendor**
    - Nhà cung cấp sản phẩm
    - Quan hệ: 1 - N với Product

- **Wallet**
    - Ví tiền của khách hàng
    - Dùng để thanh toán đơn hàng

### Quan hệ tổng quát

Vendor → Product → OrderDetail → Order  
                ↑  
               Wallet (thanh toán)

---

## 2. Luồng dữ liệu (Data Flow)

### Luồng tổng thể

Menu (Console)  
↓  
PaymentService (Business logic + Transaction)  
↓  
DAO (ProductDAO, OrderDAO, WalletDAO)  
↓  
Hibernate Session (SessionFactory)  
↓  
Database

---

### Chi tiết xử lý

1. Người dùng chọn chức năng thanh toán từ Menu
2. Gọi `PaymentService.processPayment()`
3. Service mở Session và bắt đầu Transaction
4. Gọi DAO để:
    - Lấy Product → kiểm tra tồn kho
    - Lấy Wallet → kiểm tra số dư
5. Nếu hợp lệ:
    - Tạo Order + OrderDetail
    - Trừ tồn kho
    - Trừ tiền ví
6. Nếu tất cả thành công → `commit()`
7. Nếu có lỗi → `rollback()`
8. Đóng Session

Transaction được quản lý tại Service để đảm bảo tính toàn vẹn dữ liệu

---

# Phần 2: Phân tích rủi ro (Edge Cases)

## 1. Mất kết nối Database giữa chừng

- Tình huống:
    - Đã trừ tiền ví nhưng chưa tạo Order

- Hậu quả:
    - Người dùng bị trừ tiền nhưng không có đơn hàng

- Cách xử lý:
    - Sử dụng Transaction → rollback toàn bộ khi lỗi

---

## 2. Tranh chấp tồn kho 

- Tình huống:
    - 2 người cùng mua khi stock = 1
    - Cả 2 đều trừ kho

- Hậu quả:
    - Bán lố hàng 

- Cách xử lý:
    - Sử dụng Lock 
    - Kiểm tra lại stock trước khi commit

---

## 3. Sản phẩm bị xóa trong lúc thanh toán

- Tình huống:
    - Product bị xóa khi user đang checkout

- Hậu quả:
    - Lỗi null → crash hệ thống

- Cách xử lý:
    - Kiểm tra null trước khi xử lý
    - Nếu null → throw Exception → rollback


---

# Kết luận

- Kiến trúc DAO → Service → Transaction giúp:
    - Tách logic rõ ràng
    - Dễ bảo trì
    - Hạn chế lỗi

- Transaction đảm bảo:
    - Tính nguyên tử (Atomicity)
    - Không mất dữ liệu khi có lỗi  