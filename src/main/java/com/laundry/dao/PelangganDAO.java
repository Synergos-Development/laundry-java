package com.laundry.dao;

import com.laundry.model.Pelanggan;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface PelangganDAO {
    List<Pelanggan> findAll() throws IOException, SQLException;

    Pelanggan findById(int id) throws IOException, SQLException;

    boolean insert(Pelanggan pelanggan) throws IOException, SQLException;

    boolean update(Pelanggan pelanggan) throws IOException, SQLException;

    boolean delete(int id) throws IOException, SQLException;
}
