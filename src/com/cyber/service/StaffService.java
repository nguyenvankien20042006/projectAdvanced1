package com.cyber.service;

import com.cyber.dao.BookingDao;
import com.cyber.dao.FoodOrderDao;
import com.cyber.dao.PcStationDao;
import com.cyber.model.Booking;
import com.cyber.model.FoodOrder;
import com.cyber.model.enums.BookingStatus;
import com.cyber.model.enums.OrderStatus;
import com.cyber.model.enums.PcStatus;

import java.sql.SQLException;
import java.util.List;

public class StaffService {
    private final BookingDao bookingDao;
    private final FoodOrderDao foodOrderDao;
    private final PcStationDao pcStationDao;

    public StaffService(BookingDao bookingDao, FoodOrderDao foodOrderDao, PcStationDao pcStationDao) {
        this.bookingDao = bookingDao;
        this.foodOrderDao = foodOrderDao;
        this.pcStationDao = pcStationDao;
    }

    public List<Booking> getAllBookings() throws SQLException {
        return bookingDao.findAll();
    }

    public List<FoodOrder> getAllOrders() throws SQLException {
        return foodOrderDao.findAll();
    }

    public void updateBookingStatus(long bookingId, BookingStatus status) throws SQLException {
        bookingDao.updateStatus(bookingId, status);
    }

    public void updateOrderStatus(long orderId, OrderStatus status) throws SQLException {
        foodOrderDao.updateStatus(orderId, status);
    }

    public void updatePcStatus(long pcId, PcStatus status) throws SQLException {
        pcStationDao.updateStatus(pcId, status);
    }
}
