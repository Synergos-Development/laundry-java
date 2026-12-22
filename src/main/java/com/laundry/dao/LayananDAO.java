package com.laundry.dao;

import com.laundry.model.Layanan;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface LayananDAO {
    List<Layanan> findAll() throws IOException, SQLException;

    Layanan findById(int id) throws IOException, SQLException;

    boolean insert(Layanan layanan) throws IOException, SQLException;

    boolean update(Layanan layanan) throws IOException, SQLException;

    boolean delete(int id) throws IOException, SQLException;
}
