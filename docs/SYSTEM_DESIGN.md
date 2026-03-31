# Cyber Center Management System Design

## 1. Kien truc tong quan

He thong duoc to chuc theo 4 tang:

- `model`: chua cac thuc the nghiep vu nhu `User`, `PcStation`, `Booking`, `FoodOrder`
- `dao`: dinh nghia va truy cap du lieu bang JDBC
- `service`: xu ly validation, booking, goi mon, thanh toan
- `ui`: giao dien console va dieu huong menu

## 2. Thiet ke CSDL

### 2.1 Bang du lieu

- `users`: tai khoan dang nhap, vai tro, so du
- `pc_stations`: danh sach may, khu vuc, gia theo gio, trang thai
- `menu_items`: mon an, do uong, gia, ton kho
- `bookings`: yeu cau dat may, thoi gian, tam tinh, trang thai
- `food_orders`: don F&B theo booking
- `order_items`: chi tiet tung mon trong don
- `transactions`: lich su nap tien va thanh toan

### 2.2 ERD

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : creates
    USERS ||--o{ FOOD_ORDERS : places
    USERS ||--o{ TRANSACTIONS : owns
    PC_STATIONS ||--o{ BOOKINGS : assigned_to
    BOOKINGS ||--o{ FOOD_ORDERS : contains
    FOOD_ORDERS ||--o{ ORDER_ITEMS : has
    MENU_ITEMS ||--o{ ORDER_ITEMS : references

    USERS {
        bigint id PK
        varchar full_name
        varchar phone
        varchar username UK
        varchar password_hash
        decimal balance
        varchar role
    }

    PC_STATIONS {
        bigint id PK
        varchar station_code UK
        varchar area_type
        varchar configuration
        decimal hourly_rate
        varchar status
    }

    MENU_ITEMS {
        bigint id PK
        varchar item_name
        varchar description
        decimal price
        int stock_quantity
    }

    BOOKINGS {
        bigint id PK
        bigint customer_id FK
        bigint pc_station_id FK
        datetime start_time
        datetime end_time
        varchar status
        decimal estimated_amount
    }

    FOOD_ORDERS {
        bigint id PK
        bigint booking_id FK
        bigint customer_id FK
        varchar status
        decimal total_amount
        datetime created_at
    }

    ORDER_ITEMS {
        bigint id PK
        bigint order_id FK
        bigint menu_item_id FK
        int quantity
        decimal unit_price
    }

    TRANSACTIONS {
        bigint id PK
        bigint user_id FK
        varchar transaction_type
        decimal amount
        decimal balance_before
        decimal balance_after
        varchar description
        datetime created_at
    }
```

## 3. So do lop

```mermaid
classDiagram
    class User {
        +long id
        +String fullName
        +String phone
        +String username
        +String passwordHash
        +BigDecimal balance
        +Role role
    }

    class PcStation {
        +long id
        +String stationCode
        +AreaType areaType
        +String configuration
        +BigDecimal hourlyRate
        +PcStatus status
    }

    class MenuItem {
        +long id
        +String itemName
        +String description
        +BigDecimal price
        +int stockQuantity
    }

    class Booking {
        +long id
        +long customerId
        +long pcStationId
        +LocalDateTime startTime
        +LocalDateTime endTime
        +BookingStatus status
        +BigDecimal estimatedAmount
    }

    class FoodOrder {
        +long id
        +long bookingId
        +long customerId
        +OrderStatus status
        +BigDecimal totalAmount
        +LocalDateTime createdAt
    }

    class OrderItem {
        +long id
        +long orderId
        +long menuItemId
        +int quantity
        +BigDecimal unitPrice
    }

    class TransactionHistory {
        +long id
        +long userId
        +TransactionType transactionType
        +BigDecimal amount
        +BigDecimal balanceBefore
        +BigDecimal balanceAfter
        +String description
        +LocalDateTime createdAt
    }

    class AuthService
    class AdminService
    class CustomerService
    class StaffService

    AuthService --> User
    AdminService --> User
    AdminService --> PcStation
    AdminService --> MenuItem
    CustomerService --> Booking
    CustomerService --> FoodOrder
    CustomerService --> OrderItem
    CustomerService --> MenuItem
    CustomerService --> PcStation
    CustomerService --> TransactionHistory
    StaffService --> Booking
    StaffService --> FoodOrder
    StaffService --> PcStation
```

## 4. So do Use Case

```mermaid
flowchart LR
    Customer[Customer]
    Staff[Staff]
    Admin[Admin]

    UC1((Dang ky / Dang nhap))
    UC2((Nap tien))
    UC3((Xem may trong))
    UC4((Dat may))
    UC5((Goi mon F&B))
    UC6((Thanh toan booking))
    UC7((Thanh toan don F&B))
    UC8((Theo doi lich su va trang thai))
    UC16((Xem lich su giao dich))

    UC9((Xem booking va don hang))
    UC10((Cap nhat trang thai booking))
    UC11((Cap nhat trang thai don))
    UC12((Cap nhat trang thai may))

    UC13((CRUD may tram))
    UC14((CRUD menu F&B))
    UC15((Xem danh sach nguoi dung))

    Customer --> UC1
    Customer --> UC2
    Customer --> UC3
    Customer --> UC4
    Customer --> UC5
    Customer --> UC6
    Customer --> UC7
    Customer --> UC8
    Customer --> UC16

    Staff --> UC9
    Staff --> UC10
    Staff --> UC11
    Staff --> UC12

    Admin --> UC13
    Admin --> UC14
    Admin --> UC15
```

## 5. Luong nghiep vu chinh

### 5.1 Dat may

1. Customer dang nhap va xem may trong theo khu vuc.
2. Customer chon may, thoi gian bat dau va ket thuc.
3. Service kiem tra thoi gian hop le va khong bi trung lich.
4. He thong tao `booking` voi trang thai `PENDING`.

### 5.2 Goi mon

1. Customer chon booking da tao.
2. Customer nhap danh sach mon va so luong.
3. Service kiem tra ton kho, gan gia tai thoi diem dat.
4. He thong tru ton kho, tao `food_order` va `order_items`.

### 5.3 Thanh toan tu dong tru so du

1. Customer nap tien vao tai khoan.
2. Khi thanh toan booking hoac don F&B, service doc so du hien tai.
3. Neu so du du, he thong tru tien trong `users.balance`.
4. He thong ghi log vao bang `transactions` gom loai giao dich, so du truoc/sau, mo ta.
5. Trang thai booking chuyen thanh `COMPLETED`, don F&B chuyen thanh `PAID`.
6. Neu so du khong du, he thong bao loi va khong cap nhat trang thai.

## 6. Rang buoc nghiep vu dang ap dung trong code

- Mat khau toi thieu 6 ky tu
- Username khong duoc trung
- Khong cho dat may neu trung lich
- Khong cho goi mon vuot ton kho
- Khong cho thanh toan booking/don hang cua nguoi khac
- Khong cho thanh toan neu so du khong du
- Moi lan nap tien/thanh toan deu duoc ghi vao lich su giao dich

## 7. Huong mo rong

- Them bang `transactions` de luu lich su nap tien va thanh toan
- Them bao cao doanh thu theo ngay/thang
- Them khuyen mai, giam gia theo khung gio
- Them transaction JDBC da bang khi tru kho va tru so du
