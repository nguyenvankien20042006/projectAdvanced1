package com.cyber.service;

import com.cyber.dao.BookingDao;
import com.cyber.dao.FoodOrderDao;
import com.cyber.dao.MenuItemDao;
import com.cyber.dao.PcStationDao;
import com.cyber.dao.TransactionHistoryDao;
import com.cyber.dao.UserDao;
import com.cyber.model.Booking;
import com.cyber.model.FoodOrder;
import com.cyber.model.MenuItem;
import com.cyber.model.OrderItem;
import com.cyber.model.PcStation;
import com.cyber.model.TransactionHistory;
import com.cyber.model.User;
import com.cyber.model.enums.AreaType;
import com.cyber.model.enums.BookingStatus;
import com.cyber.model.enums.OrderStatus;
import com.cyber.model.enums.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustomerService {
    private final UserDao userDao;
    private final PcStationDao pcStationDao;
    private final BookingDao bookingDao;
    private final MenuItemDao menuItemDao;
    private final FoodOrderDao foodOrderDao;
    private final TransactionHistoryDao transactionHistoryDao;

    public CustomerService(UserDao userDao, PcStationDao pcStationDao, BookingDao bookingDao, MenuItemDao menuItemDao,
                           FoodOrderDao foodOrderDao, TransactionHistoryDao transactionHistoryDao) {
        this.userDao = userDao;
        this.pcStationDao = pcStationDao;
        this.bookingDao = bookingDao;
        this.menuItemDao = menuItemDao;
        this.foodOrderDao = foodOrderDao;
        this.transactionHistoryDao = transactionHistoryDao;
    }

    public void topUp(long userId, BigDecimal amount) throws SQLException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền nạp phải lớn hơn 0.");
        }
        User user = userDao.findById(userId).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        BigDecimal balanceBefore = user.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);
        userDao.updateBalance(userId, balanceAfter);
        transactionHistoryDao.create(buildTransaction(
                userId,
                TransactionType.TOP_UP,
                amount,
                balanceBefore,
                balanceAfter,
                "Nap tien vao tai khoan"
        ));
    }

    public List<PcStation> getAvailableStations(AreaType areaType) throws SQLException {
        return pcStationDao.findAvailableByArea(areaType);
    }

    public Booking createBooking(long customerId, long pcStationId, LocalDateTime startTime, LocalDateTime endTime) throws SQLException {
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Thời gian kết thúc phải sau thời gian bắt đầu.");
        }
        if (bookingDao.existsConflict(pcStationId, startTime, endTime)) {
            throw new IllegalArgumentException("Máy đã có lịch đặt trong khoảng thời gian này.");
        }

        PcStation station = pcStationDao.findById(pcStationId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy máy trạm."));
        BigDecimal hours = BigDecimal.valueOf(Duration.between(startTime, endTime).toMinutes())
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.UP);
        BigDecimal estimatedAmount = station.getHourlyRate().multiply(hours);

        Booking booking = new Booking();
        booking.setCustomerId(customerId);
        booking.setPcStationId(pcStationId);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus(BookingStatus.PENDING);
        booking.setEstimatedAmount(estimatedAmount);
        return bookingDao.create(booking);
    }

    public FoodOrder createFoodOrder(long customerId, long bookingId, List<OrderItem> items) throws SQLException {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Đơn hàng phải có ít nhất 1 món.");
        }
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking."));
        if (booking.getCustomerId() != customerId) {
            throw new IllegalArgumentException("Bạn không được gọi món cho booking của người khác.");
        }
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> validatedItems = new ArrayList<>();
        for (OrderItem item : items) {
            MenuItem menuItem = menuItemDao.findById(item.getMenuItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy món ăn ID " + item.getMenuItemId()));
            if (menuItem.getStockQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException("Món " + menuItem.getItemName() + " không đủ tồn kho.");
            }
            item.setUnitPrice(menuItem.getPrice());
            validatedItems.add(item);
            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            menuItemDao.updateStock(menuItem.getId(), menuItem.getStockQuantity() - item.getQuantity());
        }

        FoodOrder order = new FoodOrder();
        order.setBookingId(bookingId);
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(total);
        order.setCreatedAt(LocalDateTime.now());
        return foodOrderDao.createOrder(order, validatedItems);
    }

    public List<Booking> getBookingHistory(long customerId) throws SQLException {
        return bookingDao.findByCustomerId(customerId);
    }

    public List<FoodOrder> getOrderHistory(long customerId) throws SQLException {
        return foodOrderDao.findByCustomerId(customerId);
    }

    public List<MenuItem> getMenu() throws SQLException {
        return menuItemDao.findAllActive();
    }

    public List<TransactionHistory> getTransactionHistory(long customerId) throws SQLException {
        return transactionHistoryDao.findByUserId(customerId);
    }

    public void payBooking(long customerId, long bookingId) throws SQLException {
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking."));
        if (booking.getCustomerId() != customerId) {
            throw new IllegalArgumentException("Bạn không được thanh toán booking của người khác.");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalArgumentException("Booking đã được thanh toán.");
        }

        User user = userDao.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        if (user.getBalance().compareTo(booking.getEstimatedAmount()) < 0) {
            throw new IllegalArgumentException("Số dư không đủ để thanh toán booking.");
        }

        BigDecimal balanceBefore = user.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(booking.getEstimatedAmount());
        userDao.updateBalance(customerId, balanceAfter);
        bookingDao.updateStatus(bookingId, BookingStatus.COMPLETED);
        transactionHistoryDao.create(buildTransaction(
                customerId,
                TransactionType.BOOKING_PAYMENT,
                booking.getEstimatedAmount(),
                balanceBefore,
                balanceAfter,
                "Thanh toán booking ID " + bookingId
        ));
    }

    public void payFoodOrder(long customerId, long orderId) throws SQLException {
        FoodOrder order = foodOrderDao.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng."));
        if (order.getCustomerId() != customerId) {
            throw new IllegalArgumentException("Bạn không được thanh toán đơn của người khác.");
        }
        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalArgumentException("Đơn hàng đã được thanh toán.");
        }

        User user = userDao.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        if (user.getBalance().compareTo(order.getTotalAmount()) < 0) {
            throw new IllegalArgumentException("Số dư không đủ để thanh toán đơn hàng.");
        }

        BigDecimal balanceBefore = user.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(order.getTotalAmount());
        userDao.updateBalance(customerId, balanceAfter);
        foodOrderDao.updateStatus(orderId, OrderStatus.PAID);
        transactionHistoryDao.create(buildTransaction(
                customerId,
                TransactionType.FOOD_ORDER_PAYMENT,
                order.getTotalAmount(),
                balanceBefore,
                balanceAfter,
                "Thanh toán đơn F&B ID " + orderId
        ));
    }

    private TransactionHistory buildTransaction(long userId, TransactionType type, BigDecimal amount,
                                                BigDecimal balanceBefore, BigDecimal balanceAfter, String description) {
        TransactionHistory transactionHistory = new TransactionHistory();
        transactionHistory.setUserId(userId);
        transactionHistory.setTransactionType(type);
        transactionHistory.setAmount(amount);
        transactionHistory.setBalanceBefore(balanceBefore);
        transactionHistory.setBalanceAfter(balanceAfter);
        transactionHistory.setDescription(description);
        transactionHistory.setCreatedAt(LocalDateTime.now());
        return transactionHistory;
    }
}
