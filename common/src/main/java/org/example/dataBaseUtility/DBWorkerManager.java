package org.example.dataBaseUtility;

import org.example.models.*;
import org.example.workers.WorkerValidator;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.LinkedList;

public class DBWorkerManager {
    private final DBConnector dbConnector;
    private final WorkerValidator validator = new WorkerValidator();

    private java.sql.Timestamp toTimestamp(Date date) {
        return date != null ? new java.sql.Timestamp(date.getTime()) : null;
    }

    public final class WorkerAndUserID {
        public Worker w;
        public long u;

        public WorkerAndUserID(Worker w, long u) {
            this.w = w;
            this.u = u;
        }
    }

    public DBWorkerManager(DBConnector dbConnector) {
        this.dbConnector = dbConnector;
    }

    public LinkedList<WorkerAndUserID> select() {
        LinkedList<WorkerAndUserID> llw = new LinkedList<>();
        try {
            ResultSet rs = dbConnector.getStatement().executeQuery(
                    "SELECT " +
                            "Tworker.id AS id, " +
                            "Tworker.name AS name, " +
                            "Tcoordinates.x AS coordinatesx, " +
                            "Tcoordinates.y AS coordinatesy, " +
                            "Tworker.creationdate AS creationdate, " +
                            "Tworker.salary AS salary, " +
                            "Tworker.startdate AS startdate, " +
                            "Tworker.enddate AS enddate, " +
                            "Tstatus.name AS status, " +
                            "Torganization.employeescount AS org_employeescount, " +
                            "Torganizationtype.name AS org_type, " +
                            "Taddress.street AS address_street, " +
                            "Taddress.zipcode AS address_zipcode, " +
                            "Tworker.id_user AS id_user " +
                            "FROM Tworker " +
                            "JOIN Tcoordinates ON Tcoordinates.id = Tworker.id_coordinates " +
                            "JOIN Tstatus ON Tstatus.id = Tworker.status_id " +
                            "JOIN Torganization ON Torganization.id = Tworker.id_organization " +
                            "JOIN Torganizationtype ON Torganizationtype.id = Torganization.type_id " +
                            "JOIN Taddress ON Taddress.id = Torganization.address_id"
            );

            while (rs.next()) {
                Coordinates coord = new Coordinates(
                        rs.getFloat("coordinatesx"),
                        rs.getDouble("coordinatesy")
                );

                Status status = null;
                try {
                    status = Status.valueOf(rs.getString("status").toUpperCase());
                } catch (NullPointerException | IllegalArgumentException e) {
                    System.out.println("Error parsing status: " + e);
                }

                Address address = new Address(
                        rs.getString("address_street"),
                        rs.getString("address_zipcode")
                );

                OrganizationType orgType = null;
                try {
                    orgType = OrganizationType.valueOf(rs.getString("org_type").toUpperCase());
                } catch (NullPointerException | IllegalArgumentException e) {
                    System.out.println("Error parsing organization type: " + e);
                }

                Organization organization = new Organization(
                        rs.getLong("org_employeescount"),
                        orgType,
                        address
                );

                Worker worker = new Worker(
                        rs.getLong("id"),
                        rs.getString("name"),
                        coord,
                        rs.getObject("creationdate", Date.class),
                        rs.getDouble("salary"),
                        rs.getObject("startdate", Date.class),
                        rs.getObject("enddate", LocalDateTime.class),
                        status,
                        organization
                );

                WorkerValidator.ValidationResult validationResult = validator.validateWorker(worker, llw.size() + 1);
                if (validationResult.isValid()) {
                    llw.add(new WorkerAndUserID(worker, rs.getLong("id_user")));
                } else {
                    System.out.println("Worker validation failed: " + validationResult.getErrors());
                }
            }
            rs.close();
            return llw;
        } catch (SQLException e) {
            System.out.println(e.toString());
            return llw;
        }
    }

    private long getCoordinatesId(Coordinates coord) throws SQLException {
        String sql = "SELECT id FROM Tcoordinates WHERE x = ? AND y = ?";
        try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
            stmt.setFloat(1, coord.getX());
            stmt.setDouble(2, coord.getY());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return insertCoordinates(coord);
    }

    private long insertCoordinates(Coordinates coord) throws SQLException {
        String sql = "INSERT INTO Tcoordinates(x, y) VALUES (?, ?)";
        try (PreparedStatement stmt = dbConnector.getPreparedStatementRGK(sql)) {
            stmt.setFloat(1, coord.getX());
            stmt.setDouble(2, coord.getY());
            stmt.executeUpdate();

            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    return gk.getLong(1);
                }
                throw new SQLException("Failed to get Coordinates ID");
            }
        }
    }

    private long getAddressId(Address address) throws SQLException {
        String sql = "SELECT id FROM Taddress WHERE street = ? AND (zipcode = ? OR (zipcode IS NULL AND ? IS NULL))";
        try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
            stmt.setString(1, address.getStreet());
            stmt.setString(2, address.getZipCode());
            stmt.setString(3, address.getZipCode());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return insertAddress(address);
    }

    private long insertAddress(Address address) throws SQLException {
        String sql = "INSERT INTO Taddress(street, zipcode) VALUES (?, ?)";
        try (PreparedStatement stmt = dbConnector.getPreparedStatementRGK(sql)) {
            stmt.setString(1, address.getStreet());
            stmt.setString(2, address.getZipCode());
            stmt.executeUpdate();

            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    return gk.getLong(1);
                }
                throw new SQLException("Failed to get Address ID");
            }
        }
    }

    private long getOrganizationId(Organization org) throws SQLException {
        long addressId = getAddressId(org.getOfficialAddress());
        int typeId = org.getType().ordinal() + 1;

        String sql = "SELECT id FROM Torganization WHERE employeescount = ? AND type_id = ? AND address_id = ?";
        try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
            stmt.setLong(1, org.getEmployeesCount());
            stmt.setInt(2, typeId);
            stmt.setLong(3, addressId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return insertOrganization(org, addressId, typeId);
    }

    private long insertOrganization(Organization org, long addressId, int typeId) throws SQLException {
        String sql = "INSERT INTO Torganization(employeescount, type_id, address_id) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = dbConnector.getPreparedStatementRGK(sql)) {
            stmt.setLong(1, org.getEmployeesCount());
            stmt.setInt(2, typeId);
            stmt.setLong(3, addressId);
            stmt.executeUpdate();

            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    return gk.getLong(1);
                }
                throw new SQLException("Failed to get Organization ID");
            }
        }
    }

    private long getStatusId(Status status) throws SQLException {
        String sql = "SELECT id FROM Tstatus WHERE UPPER(name) = UPPER(?)";
        try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
            stmt.setString(1, status.name());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            throw new SQLException("Status not found: " + status.name());
        }
    }

    public boolean insert(Worker worker, long userID) {
        try {
            long coordId = getCoordinatesId(worker.getCoordinates());
            long orgId = getOrganizationId(worker.getOrganization());
            long statusId = getStatusId(worker.getStatus());

            String sql = "INSERT INTO Tworker(name, id_coordinates, creationdate, salary, startdate, enddate, status_id, id_organization, id_user) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement stmt = dbConnector.getPreparedStatementRGK(sql)) {
                stmt.setString(1, worker.getName());
                stmt.setLong(2, coordId);
                stmt.setTimestamp(3, toTimestamp(worker.getCreationDate()));
                stmt.setDouble(4, worker.getSalary());
                stmt.setTimestamp(5, toTimestamp(worker.getStartDate()));

                if (worker.getEndDate() != null) {
                    stmt.setTimestamp(6, java.sql.Timestamp.valueOf(worker.getEndDate()));
                } else {
                    stmt.setNull(6, java.sql.Types.TIMESTAMP);
                }

                stmt.setLong(7, statusId);
                stmt.setLong(8, orgId);
                stmt.setLong(9, userID);

                stmt.executeUpdate();

                try (ResultSet gk = stmt.getGeneratedKeys()) {
                    if (gk.next()) {
                        long generatedId = gk.getLong(1);
                        worker.setId(generatedId);
                        return true;
                    }
                    return false;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Worker worker) {
        try {
            long coordId = getCoordinatesId(worker.getCoordinates());
            long orgId = getOrganizationId(worker.getOrganization());
            long statusId = getStatusId(worker.getStatus());

            String sql = "UPDATE Tworker SET name = ?, id_coordinates = ?, salary = ?, startdate = ?, enddate = ?, status_id = ?, id_organization = ? WHERE id = ?";

            try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
                stmt.setString(1, worker.getName());
                stmt.setLong(2, coordId);
                stmt.setDouble(3, worker.getSalary());

                if (worker.getStartDate() != null) {
                    stmt.setTimestamp(4, new java.sql.Timestamp(worker.getStartDate().getTime()));
                } else {
                    stmt.setNull(4, java.sql.Types.TIMESTAMP);
                }

                if (worker.getEndDate() != null) {
                    stmt.setTimestamp(5, java.sql.Timestamp.valueOf(worker.getEndDate()));
                } else {
                    stmt.setNull(5, java.sql.Types.TIMESTAMP);
                }

                stmt.setLong(6, statusId);
                stmt.setLong(7, orgId);
                stmt.setLong(8, worker.getId());

                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean remove(long id) {
        try {
            String sql = "DELETE FROM Tworker WHERE id = ?";
            try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
                stmt.setLong(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean clearAll() {
        try {
            String sql = "DELETE FROM Tworker";
            try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
                return stmt.executeUpdate() >= 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}