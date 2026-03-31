package com.cyber.service;

import com.cyber.dao.MenuItemDao;
import com.cyber.dao.PcStationDao;
import com.cyber.dao.UserDao;
import com.cyber.model.MenuItem;
import com.cyber.model.PcStation;
import com.cyber.model.User;

import java.sql.SQLException;
import java.util.List;

public class AdminService {
    private final UserDao userDao;
    private final PcStationDao pcStationDao;
    private final MenuItemDao menuItemDao;

    public AdminService(UserDao userDao, PcStationDao pcStationDao, MenuItemDao menuItemDao) {
        this.userDao = userDao;
        this.pcStationDao = pcStationDao;
        this.menuItemDao = menuItemDao;
    }

    public List<User> getAllUsers() throws SQLException {
        return userDao.findAll();
    }

    public PcStation addPcStation(PcStation pcStation) throws SQLException {
        return pcStationDao.create(pcStation);
    }

    public List<PcStation> getAllStations() throws SQLException {
        return pcStationDao.findAll();
    }

    public PcStation getPcStationById(long id) throws SQLException {
        return pcStationDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy máy trạm."));
    }

    public void updatePcStation(PcStation pcStation) throws SQLException {
        pcStationDao.update(pcStation);
    }

    public void deletePcStation(long id) throws SQLException {
        pcStationDao.delete(id);
    }

    public MenuItem addMenuItem(MenuItem menuItem) throws SQLException {
        return menuItemDao.create(menuItem);
    }

    public List<MenuItem> getAllMenuItems() throws SQLException {
        return menuItemDao.findAllActive();
    }

    public MenuItem getMenuItemById(long id) throws SQLException {
        return menuItemDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy món."));
    }

    public void updateMenuItem(MenuItem menuItem) throws SQLException {
        menuItemDao.update(menuItem);
    }

    public void deleteMenuItem(long id) throws SQLException {
        menuItemDao.delete(id);
    }
}
