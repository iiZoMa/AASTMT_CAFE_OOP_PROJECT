package com.cafe.Repositories;

import java.sql.*;
import com.cafe.Database.DatabaseConnection;

public abstract class BaseRepository {
    public Connection connection;

    public BaseRepository() throws SQLException {
        this.connection = DatabaseConnection.getConnection();
    }

    public void close() {
        if (connection == null) {
            return;
        }

        try{
            if (connection.isClosed() == false) {
                connection.close();

            }
        }
            catch(SQLException e){
                throw new RuntimeException("Failed to close database connection", e);
            }
    }
}
