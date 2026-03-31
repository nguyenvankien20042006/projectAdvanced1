package com.cyber.ui;

import com.cyber.dao.BookingDao;
import com.cyber.dao.FoodOrderDao;
import com.cyber.dao.MenuItemDao;
import com.cyber.dao.PcStationDao;
import com.cyber.dao.TransactionHistoryDao;
import com.cyber.dao.UserDao;
import com.cyber.dao.jdbc.JdbcBookingDao;
import com.cyber.dao.jdbc.JdbcFoodOrderDao;
import com.cyber.dao.jdbc.JdbcMenuItemDao;
import com.cyber.dao.jdbc.JdbcPcStationDao;
import com.cyber.dao.jdbc.JdbcTransactionHistoryDao;
import com.cyber.dao.jdbc.JdbcUserDao;
import com.cyber.model.Booking;
import com.cyber.model.MenuItem;
import com.cyber.model.OrderItem;
import com.cyber.model.PcStation;
import com.cyber.model.User;
import com.cyber.model.enums.AreaType;
import com.cyber.model.enums.BookingStatus;
import com.cyber.model.enums.OrderStatus;
import com.cyber.model.enums.PcStatus;
import com.cyber.model.enums.Role;
import com.cyber.service.AdminService;
import com.cyber.service.AuthService;
import com.cyber.service.CustomerService;
import com.cyber.service.StaffService;
import com.cyber.util.ConsoleUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleApplication {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthService authService;
    private final AdminService adminService;
    private final CustomerService customerService;
    private final StaffService staffService;

    public ConsoleApplication() {
        UserDao userDao = new JdbcUserDao();
        PcStationDao pcStationDao = new JdbcPcStationDao();
        MenuItemDao menuItemDao = new JdbcMenuItemDao();
        BookingDao bookingDao = new JdbcBookingDao();
        FoodOrderDao foodOrderDao = new JdbcFoodOrderDao();
        TransactionHistoryDao transactionHistoryDao = new JdbcTransactionHistoryDao();
        this.authService = new AuthService(userDao);
        this.adminService = new AdminService(userDao, pcStationDao, menuItemDao);
        this.customerService = new CustomerService(userDao, pcStationDao, bookingDao, menuItemDao, foodOrderDao, transactionHistoryDao);
        this.staffService = new StaffService(bookingDao, foodOrderDao, pcStationDao);
    }

    public void start() {
        while (true) {
            ConsoleUtil.printMenuTable("HỆ THỐNG QUẢN LÝ CYBER", Arrays.asList(
                    "1. Đăng ký khách hàng",
                    "2. Đăng nhập",
                    "0. Thoát"
            ));

            int choice = ConsoleUtil.readInt(scanner, "Chon: ");
            try {
                switch (choice) {
                    case 1 -> registerCustomer();
                    case 2 -> login();
                    case 0 -> {
                        System.out.println("Tạm biệt.");
                        return;
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (Exception exception) {
                System.out.println("Loi: " + exception.getMessage());
            }
        }
    }

    private void registerCustomer() throws SQLException {
        String fullName = ConsoleUtil.readRequiredString(scanner, "Họ tên: ");
        String phone = ConsoleUtil.readPhoneNumber(scanner, "Số điện thoại: ");
        String username = ConsoleUtil.readRequiredString(scanner, "Username: ");
        String password = ConsoleUtil.readPassword(scanner, "Password: ", 6);
        User user = authService.registerCustomer(fullName, phone, username, password);
        System.out.println("Tạo tài khoản thành công. ID = " + user.getId());
    }

    private void login() throws SQLException {
        String username = ConsoleUtil.readRequiredString(scanner, "Username: ");
        String password = ConsoleUtil.readRequiredString(scanner, "Password: ");
        User user = authService.login(username, password);
        if (user.getRole() == Role.ADMIN) {
            adminMenu();
        } else if (user.getRole() == Role.STAFF) {
            staffMenu();
        } else {
            customerMenu(user);
        }
    }

    private void adminMenu() throws SQLException {
        while (true) {
            ConsoleUtil.printMenuTable("MENU QUẢN TRỊ VIÊN", Arrays.asList(
                    "1. Xem người dùng",
                    "2. Thêm máy trạm",
                    "3. Xem máy trạm",
                    "4. Sửa máy trạm",
                    "5. Xóa máy trạm",
                    "6. Thêm món",
                    "7. Xem menu",
                    "8. Sửa món",
                    "9. Xóa món",
                    "0. Đăng xuất"
            ));

            int choice = ConsoleUtil.readInt(scanner, "Chon: ");
            try {
                switch (choice) {
                    case 1 -> showUsers();
                    case 2 -> createPcStation();
                    case 3 -> showStations();
                    case 4 -> updatePcStation();
                    case 5 -> deletePcStation();
                    case 6 -> createMenuItem();
                    case 7 -> showMenuItems();
                    case 8 -> updateMenuItem();
                    case 9 -> deleteMenuItem();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (Exception exception) {
                System.out.println("Lỗi: " + exception.getMessage());
            }
        }
    }

    private void createPcStation() throws SQLException {
        String code = ConsoleUtil.readRequiredString(scanner, "Mã máy: ");
        AreaType areaType = readAreaType();
        String configuration = ConsoleUtil.readRequiredString(scanner, "Cấu hình: ");
        BigDecimal hourlyRate = ConsoleUtil.readPositiveMoney(scanner, "Giá theo giờ: ");
        PcStation station = new PcStation(0, code, areaType, configuration, hourlyRate, PcStatus.AVAILABLE);
        adminService.addPcStation(station);
        System.out.println("Thêm máy thành công.");
    }

    private void createMenuItem() throws SQLException {
        String name = ConsoleUtil.readRequiredString(scanner, "Tên món: ");
        String description = ConsoleUtil.readRequiredString(scanner, "Mô tả: ");
        BigDecimal price = ConsoleUtil.readPositiveMoney(scanner, "Giá bán: ");
        int stock = ConsoleUtil.readPositiveInt(scanner, "Tồn kho: ");
        adminService.addMenuItem(new MenuItem(0, name, description, price, stock, true));
        System.out.println("Thêm món thành công.");
    }

    private void updatePcStation() throws SQLException {
        long id = ConsoleUtil.readLong(scanner, "Nhập ID máy cần sửa: ");
        PcStation station = adminService.getPcStationById(id);
        station.setStationCode(ConsoleUtil.readOptionalString(scanner, "Mã máy mới", station.getStationCode()));
        System.out.println("Chọn khu mới, nhập 0 nếu giữ nguyên.");
        station.setAreaType(readAreaTypeAllowSkip(station.getAreaType()));
        station.setConfiguration(ConsoleUtil.readOptionalString(scanner, "Cấu hình mới", station.getConfiguration()));
        station.setHourlyRate(ConsoleUtil.readOptionalMoney(scanner, "Giá mới/giờ", station.getHourlyRate()));
        System.out.println("Chọn trạng thái mới, nhập 0 nếu giữ nguyên.");
        station.setStatus(readPcStatusAllowSkip(station.getStatus()));
        adminService.updatePcStation(station);
        System.out.println("Cập nhật máy thành công.");
    }

    private void deletePcStation() throws SQLException {
        long id = ConsoleUtil.readLong(scanner, "Nhập ID máy cần xóa: ");
        adminService.deletePcStation(id);
        System.out.println("Xóa máy thành công.");
    }

    private void updateMenuItem() throws SQLException {
        long id = ConsoleUtil.readLong(scanner, "Nhập ID món cần sửa: ");
        MenuItem item = adminService.getMenuItemById(id);
        item.setItemName(ConsoleUtil.readOptionalString(scanner, "Tên món mới", item.getItemName()));
        item.setDescription(ConsoleUtil.readOptionalString(scanner, "Mô tả mới", item.getDescription()));
        item.setPrice(ConsoleUtil.readOptionalMoney(scanner, "Giá mới", item.getPrice()));
        item.setStockQuantity(ConsoleUtil.readOptionalInt(scanner, "Tồn kho mới", item.getStockQuantity()));
        adminService.updateMenuItem(item);
        System.out.println("Cập nhật món thành công.");
    }

    private void deleteMenuItem() throws SQLException {
        long id = ConsoleUtil.readLong(scanner, "Nhập ID món cần xóa: ");
        adminService.deleteMenuItem(id);
        System.out.println("Xóa món thành công.");
    }

    private void customerMenu(User user) throws SQLException {
        while (true) {
            ConsoleUtil.printMenuTable("MENU KHÁCH HÀNG", Arrays.asList(
                    "1. Xem số dư",
                    "2. Nạp tiền",
                    "3. Xem máy trống theo khu",
                    "4. Đặt máy",
                    "5. Xem menu F&B",
                    "6. Gọi món",
                    "7. Lịch sử đặt máy",
                    "8. Lịch sử đơn hàng",
                    "9. Thanh toán booking",
                    "10. Thanh toán đơn F&B",
                    "11. Lịch sử giao dịch",
                    "0. Đăng xuất"
            ));

            int choice = ConsoleUtil.readInt(scanner, "Chon: ");
            try {
                switch (choice) {
                    case 1 -> System.out.println("Số dư hiện tại: " + user.getBalance());
                    case 2 -> {
                        BigDecimal amount = ConsoleUtil.readPositiveMoney(scanner, "Số tiền nạp: ");
                        customerService.topUp(user.getId(), amount);
                        user.setBalance(user.getBalance().add(amount));
                        System.out.println("Nạp tiền thành công.");
                    }
                    case 3 -> showAvailableStations();
                    case 4 -> createBooking(user);
                    case 5 -> showFoodMenu();
                    case 6 -> createOrder(user);
                    case 7 -> showBookingHistory(user);
                    case 8 -> showOrderHistory(user);
                    case 9 -> payBooking(user);
                    case 10 -> payFoodOrder(user);
                    case 11 -> showTransactionHistory(user);
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (Exception exception) {
                System.out.println("Lỗi: " + exception.getMessage());
            }
        }
    }

    private void createBooking(User user) throws SQLException {
        AreaType areaType = readAreaType();
        List<PcStation> availableStations = customerService.getAvailableStations(areaType);
        if (availableStations.isEmpty()) {
            System.out.println("Không còn máy trống trong khu vực đã chọn.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "MÃ MÁY", "GIÁ/GIỜ", "TRẠNG THÁI"),
                availableStations.stream()
                        .map(station -> Arrays.asList(
                                String.valueOf(station.getId()),
                                station.getStationCode(),
                                station.getHourlyRate().toString(),
                                formatPcStatus(station.getStatus())
                        ))
                        .toList()
        );
        long pcId = ConsoleUtil.readLong(scanner, "Nhập ID máy: ");
        LocalDateTime startTime = ConsoleUtil.readDateTime(scanner, "Bắt đầu");
        LocalDateTime endTime = ConsoleUtil.readDateTime(scanner, "Kết thúc");
        Booking booking = customerService.createBooking(user.getId(), pcId, startTime, endTime);
        System.out.println("Đặt máy thành công. Booking ID = " + booking.getId() + ", tổng tạm tính = " + booking.getEstimatedAmount());
    }

    private void createOrder(User user) throws SQLException {
        List<MenuItem> menuItems = customerService.getMenu();
        if (menuItems.isEmpty()) {
            System.out.println("Hiện tại chưa có món nào trong menu.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "TÊN MÓN", "MÔ TẢ", "GIÁ", "TỒN KHO"),
                menuItems.stream()
                        .map(item -> Arrays.asList(
                                String.valueOf(item.getId()),
                                item.getItemName(),
                                item.getDescription(),
                                item.getPrice().toString(),
                                String.valueOf(item.getStockQuantity())
                        ))
                        .toList()
        );
        long bookingId = ConsoleUtil.readLong(scanner, "Nhập booking ID: ");
        int itemCount = ConsoleUtil.readPositiveInt(scanner, "Số loại món muốn gọi: ");
        List<OrderItem> items = new ArrayList<>();
        for (int i = 0; i < itemCount; i++) {
            long menuItemId = ConsoleUtil.readLong(scanner, "ID món #" + (i + 1) + ": ");
            int quantity = ConsoleUtil.readPositiveInt(scanner, "Số lượng: ");
            items.add(new OrderItem(0, 0, menuItemId, quantity, BigDecimal.ZERO));
        }
        var order = customerService.createFoodOrder(user.getId(), bookingId, items);
        System.out.println("Tạo đơn hàng thành công. Order ID = " + order.getId() + ", tổng tiền = " + order.getTotalAmount());
    }

    private void payBooking(User user) throws SQLException {
        long bookingId = ConsoleUtil.readLong(scanner, "Nhập booking ID cần thanh toán: ");
        Booking booking = customerService.getBookingHistory(user.getId()).stream()
                .filter(currentBooking -> currentBooking.getId() == bookingId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking trong lịch sử của bạn."));
        customerService.payBooking(user.getId(), bookingId);
        user.setBalance(user.getBalance().subtract(booking.getEstimatedAmount()));
        System.out.println("Thanh toán booking thành công. Số dư còn lại: " + user.getBalance());
    }

    private void payFoodOrder(User user) throws SQLException {
        long orderId = ConsoleUtil.readLong(scanner, "Nhập order ID cần thanh toán: ");
        var order = customerService.getOrderHistory(user.getId()).stream()
                .filter(currentOrder -> currentOrder.getId() == orderId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng trong lịch sử của bạn."));
        customerService.payFoodOrder(user.getId(), orderId);
        user.setBalance(user.getBalance().subtract(order.getTotalAmount()));
        System.out.println("Thanh toán đơn hàng thành công. Số dư còn lại: " + user.getBalance());
    }

    private void staffMenu() throws SQLException {
        while (true) {
            ConsoleUtil.printMenuTable("MENU NHÂN VIÊN", Arrays.asList(
                    "1. Xem booking",
                    "2. Cập nhật trạng thái booking",
                    "3. Xem đơn F&B",
                    "4. Cập nhật trạng thái đơn",
                    "5. Cập nhật trạng thái máy",
                    "0. Đăng xuất"
            ));

            int choice = ConsoleUtil.readInt(scanner, "Chon: ");
            try {
                switch (choice) {
                    case 1 -> showAllBookingsForStaff();
                    case 2 -> {
                        long bookingId = ConsoleUtil.readLong(scanner, "Booking ID: ");
                        BookingStatus status = readBookingStatus();
                        staffService.updateBookingStatus(bookingId, status);
                        System.out.println("Cập nhật booking thành công.");
                    }
                    case 3 -> showAllOrdersForStaff();
                    case 4 -> {
                        long orderId = ConsoleUtil.readLong(scanner, "Order ID: ");
                        OrderStatus status = readOrderStatus();
                        staffService.updateOrderStatus(orderId, status);
                        System.out.println("Cập nhật đơn hàng thành công.");
                    }
                    case 5 -> {
                        long pcId = ConsoleUtil.readLong(scanner, "PC ID: ");
                        PcStatus status = readPcStatus();
                        staffService.updatePcStatus(pcId, status);
                        System.out.println("Cập nhật máy thành công.");
                    }
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (Exception exception) {
                System.out.println("Lỗi: " + exception.getMessage());
            }
        }
    }

    private void showAvailableStations() throws SQLException {
        AreaType areaType = readAreaType();
        List<PcStation> stations = customerService.getAvailableStations(areaType);
        if (stations.isEmpty()) {
            System.out.println("Không còn máy trống trong khu vực đã chọn.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "MÃ MÁY", "GIÁ/GIỜ", "KHU VỰC"),
                stations.stream()
                        .map(station -> Arrays.asList(
                                String.valueOf(station.getId()),
                                station.getStationCode(),
                                station.getHourlyRate().toString(),
                                formatAreaType(station.getAreaType())
                        ))
                        .toList()
        );
    }

    private void showUsers() throws SQLException {
        List<User> users = adminService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Chưa có người dùng nào trong hệ thống.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "HỌ TÊN", "TÊN ĐĂNG NHẬP", "VAI TRÒ", "SỐ DƯ"),
                users.stream()
                        .map(user -> Arrays.asList(
                                String.valueOf(user.getId()),
                                user.getFullName(),
                                user.getUsername(),
                                formatRole(user.getRole()),
                                user.getBalance().toString()
                        ))
                        .toList()
        );
    }

    private void showStations() throws SQLException {
        List<PcStation> stations = adminService.getAllStations();
        if (stations.isEmpty()) {
            System.out.println("Chưa có máy trạm nào.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "MÃ MÁY", "KHU VỰC", "TRẠNG THÁI", "GIÁ/GIỜ"),
                stations.stream()
                        .map(station -> Arrays.asList(
                                String.valueOf(station.getId()),
                                station.getStationCode(),
                                formatAreaType(station.getAreaType()),
                                formatPcStatus(station.getStatus()),
                                station.getHourlyRate().toString()
                        ))
                        .toList()
        );
    }

    private void showMenuItems() throws SQLException {
        List<MenuItem> menuItems = adminService.getAllMenuItems();
        if (menuItems.isEmpty()) {
            System.out.println("Chưa có món nào trong menu.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "TÊN MÓN", "MÔ TẢ", "GIÁ", "TỒN KHO"),
                menuItems.stream()
                        .map(item -> Arrays.asList(
                                String.valueOf(item.getId()),
                                item.getItemName(),
                                item.getDescription(),
                                item.getPrice().toString(),
                                String.valueOf(item.getStockQuantity())
                        ))
                        .toList()
        );
    }

    private void showFoodMenu() throws SQLException {
        List<MenuItem> menuItems = customerService.getMenu();
        if (menuItems.isEmpty()) {
            System.out.println("Hiện tại chưa có món nào trong menu.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "TÊN MÓN", "MÔ TẢ", "GIÁ", "TỒN KHO"),
                menuItems.stream()
                        .map(item -> Arrays.asList(
                                String.valueOf(item.getId()),
                                item.getItemName(),
                                item.getDescription(),
                                item.getPrice().toString(),
                                String.valueOf(item.getStockQuantity())
                        ))
                        .toList()
        );
    }

    private void showBookingHistory(User user) throws SQLException {
        List<Booking> bookings = customerService.getBookingHistory(user.getId());
        if (bookings.isEmpty()) {
            System.out.println("Bạn chưa có lịch sử đặt máy.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "ID MÁY", "BẮT ĐẦU", "KẾT THÚC", "TRẠNG THÁI", "TẠM TÍNH"),
                bookings.stream()
                        .map(booking -> Arrays.asList(
                                String.valueOf(booking.getId()),
                                String.valueOf(booking.getPcStationId()),
                                booking.getStartTime().toString(),
                                booking.getEndTime().toString(),
                                formatBookingStatus(booking.getStatus()),
                                booking.getEstimatedAmount().toString()
                        ))
                        .toList()
        );
    }

    private void showOrderHistory(User user) throws SQLException {
        List<com.cyber.model.FoodOrder> orders = customerService.getOrderHistory(user.getId());
        if (orders.isEmpty()) {
            System.out.println("Bạn chưa có lịch sử đơn hàng.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "BOOKING ID", "TỔNG TIỀN", "TRẠNG THÁI", "THỜI GIAN"),
                orders.stream()
                        .map(order -> Arrays.asList(
                                String.valueOf(order.getId()),
                                String.valueOf(order.getBookingId()),
                                order.getTotalAmount().toString(),
                                formatOrderStatus(order.getStatus()),
                                order.getCreatedAt().toString()
                        ))
                        .toList()
        );
    }

    private void showTransactionHistory(User user) throws SQLException {
        List<com.cyber.model.TransactionHistory> histories = customerService.getTransactionHistory(user.getId());
        if (histories.isEmpty()) {
            System.out.println("Bạn chưa có giao dịch nào.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "LOẠI", "SỐ TIỀN", "SỐ DƯ TRƯỚC", "SỐ DƯ SAU", "MÔ TẢ", "THỜI GIAN"),
                histories.stream()
                        .map(history -> Arrays.asList(
                                String.valueOf(history.getId()),
                                formatTransactionType(history.getTransactionType().name()),
                                history.getAmount().toString(),
                                history.getBalanceBefore().toString(),
                                history.getBalanceAfter().toString(),
                                history.getDescription(),
                                history.getCreatedAt().toString()
                        ))
                        .toList()
        );
    }

    private void showAllBookingsForStaff() throws SQLException {
        List<Booking> bookings = staffService.getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("Hiện tại chưa có booking nào.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "KHÁCH HÀNG", "MÁY", "BẮT ĐẦU", "KẾT THÚC", "TRẠNG THÁI"),
                bookings.stream()
                        .map(booking -> Arrays.asList(
                                String.valueOf(booking.getId()),
                                String.valueOf(booking.getCustomerId()),
                                String.valueOf(booking.getPcStationId()),
                                booking.getStartTime().toString(),
                                booking.getEndTime().toString(),
                                formatBookingStatus(booking.getStatus())
                        ))
                        .toList()
        );
    }

    private void showAllOrdersForStaff() throws SQLException {
        List<com.cyber.model.FoodOrder> orders = staffService.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("Hiện tại chưa có đơn hàng nào.");
            return;
        }
        ConsoleUtil.printDataTable(
                Arrays.asList("ID", "KHÁCH HÀNG", "BOOKING", "TRẠNG THÁI", "TỔNG TIỀN", "THỜI GIAN"),
                orders.stream()
                        .map(order -> Arrays.asList(
                                String.valueOf(order.getId()),
                                String.valueOf(order.getCustomerId()),
                                String.valueOf(order.getBookingId()),
                                formatOrderStatus(order.getStatus()),
                                order.getTotalAmount().toString(),
                                order.getCreatedAt().toString()
                        ))
                        .toList()
        );
    }

    private AreaType readAreaType() {
        System.out.println("1. KHU THƯỜNG");
        System.out.println("2. KHU VIP");
        System.out.println("3. PHÒNG STREAM");
        int choice = ConsoleUtil.readInt(scanner, "Chọn khu: ");
        return switch (choice) {
            case 1 -> AreaType.STANDARD;
            case 2 -> AreaType.VIP;
            case 3 -> AreaType.STREAM_ROOM;
            default -> throw new IllegalArgumentException("Khu vực không hợp lệ.");
        };
    }

    private AreaType readAreaTypeAllowSkip(AreaType currentValue) {
        System.out.println("0. Giữ nguyên (" + formatAreaType(currentValue) + ")");
        System.out.println("1. KHU THƯỜNG");
        System.out.println("2. KHU VIP");
        System.out.println("3. PHÒNG STREAM");
        int choice = ConsoleUtil.readInt(scanner, "Chọn khu: ");
        return switch (choice) {
            case 0 -> currentValue;
            case 1 -> AreaType.STANDARD;
            case 2 -> AreaType.VIP;
            case 3 -> AreaType.STREAM_ROOM;
            default -> throw new IllegalArgumentException("Khu vực không hợp lệ.");
        };
    }

    private BookingStatus readBookingStatus() {
        System.out.println("1. CHỜ XỬ LÝ");
        System.out.println("2. ĐÃ XÁC NHẬN");
        System.out.println("3. ĐANG PHỤC VỤ");
        System.out.println("4. HOÀN THÀNH");
        System.out.println("5. ĐÃ HỦY");
        int choice = ConsoleUtil.readInt(scanner, "Chọn trạng thái: ");
        return switch (choice) {
            case 1 -> BookingStatus.PENDING;
            case 2 -> BookingStatus.CONFIRMED;
            case 3 -> BookingStatus.SERVING;
            case 4 -> BookingStatus.COMPLETED;
            case 5 -> BookingStatus.CANCELLED;
            default -> throw new IllegalArgumentException("Trạng thái booking không hợp lệ.");
        };
    }

    private OrderStatus readOrderStatus() {
        System.out.println("1. CHỜ XỬ LÝ");
        System.out.println("2. ĐÃ XÁC NHẬN");
        System.out.println("3. ĐANG CHUẨN BỊ");
        System.out.println("4. ĐÃ PHỤC VỤ");
        System.out.println("5. ĐÃ THANH TOÁN");
        System.out.println("6. ĐÃ HỦY");
        int choice = ConsoleUtil.readInt(scanner, "Chọn trạng thái: ");
        return switch (choice) {
            case 1 -> OrderStatus.PENDING;
            case 2 -> OrderStatus.CONFIRMED;
            case 3 -> OrderStatus.PREPARING;
            case 4 -> OrderStatus.SERVED;
            case 5 -> OrderStatus.PAID;
            case 6 -> OrderStatus.CANCELLED;
            default -> throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ.");
        };
    }

    private PcStatus readPcStatus() {
        System.out.println("1. CÒN TRỐNG");
        System.out.println("2. ĐANG SỬ DỤNG");
        System.out.println("3. BẢO TRÌ");
        int choice = ConsoleUtil.readInt(scanner, "Chọn trạng thái máy: ");
        return switch (choice) {
            case 1 -> PcStatus.AVAILABLE;
            case 2 -> PcStatus.IN_USE;
            case 3 -> PcStatus.MAINTENANCE;
            default -> throw new IllegalArgumentException("Trạng thái máy không hợp lệ.");
        };
    }

    private PcStatus readPcStatusAllowSkip(PcStatus currentValue) {
        System.out.println("0. Giữ nguyên (" + formatPcStatus(currentValue) + ")");
        System.out.println("1. CÒN TRỐNG");
        System.out.println("2. ĐANG SỬ DỤNG");
        System.out.println("3. BẢO TRÌ");
        int choice = ConsoleUtil.readInt(scanner, "Chọn trạng thái máy: ");
        return switch (choice) {
            case 0 -> currentValue;
            case 1 -> PcStatus.AVAILABLE;
            case 2 -> PcStatus.IN_USE;
            case 3 -> PcStatus.MAINTENANCE;
            default -> throw new IllegalArgumentException("Trạng thái máy không hợp lệ.");
        };
    }

    private String formatAreaType(AreaType areaType) {
        return switch (areaType) {
            case STANDARD -> "Khu thường";
            case VIP -> "Khu VIP";
            case STREAM_ROOM -> "Phòng stream";
        };
    }

    private String formatPcStatus(PcStatus pcStatus) {
        return switch (pcStatus) {
            case AVAILABLE -> "Còn trống";
            case IN_USE -> "Đang sử dụng";
            case MAINTENANCE -> "Bảo trì";
        };
    }

    private String formatRole(Role role) {
        return switch (role) {
            case ADMIN -> "Quản trị viên";
            case STAFF -> "Nhân viên";
            case CUSTOMER -> "Khách hàng";
        };
    }

    private String formatBookingStatus(BookingStatus status) {
        return switch (status) {
            case PENDING -> "Chờ xử lý";
            case CONFIRMED -> "Đã xác nhận";
            case SERVING -> "Đang phục vụ";
            case COMPLETED -> "Hoàn thành";
            case CANCELLED -> "Đã hủy";
        };
    }

    private String formatOrderStatus(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Chờ xử lý";
            case CONFIRMED -> "Đã xác nhận";
            case PREPARING -> "Đang chuẩn bị";
            case SERVED -> "Đã phục vụ";
            case PAID -> "Đã thanh toán";
            case CANCELLED -> "Đã hủy";
        };
    }

    private String formatTransactionType(String type) {
        return switch (type) {
            case "TOP_UP" -> "Nạp tiền";
            case "BOOKING_PAYMENT" -> "Thanh toán máy";
            case "FOOD_ORDER_PAYMENT" -> "Thanh toán F&B";
            default -> type;
        };
    }
}
