package com.mewb.database;

import com.mewb.HCCore;
import com.mewb.enums.DeathbanType;
import com.mewb.enums.PlayerState;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Location;

import java.io.File;
import java.sql.*;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class DatabaseManager {

    private final HCCore plugin;
    private HikariDataSource dataSource;
    private final String type;

    // there is 100% a better way to do this, do we care? apparently not

    public DatabaseManager(HCCore plugin) {
        this.plugin = plugin;
        this.type = plugin.getConfig().getString("database.type", "sqlite");
    }

    public boolean initialize() {
        try {
            setupDataSource();
            createTables();
            return true;
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private void setupDataSource() {
        HikariConfig config = new HikariConfig();

        if (type.equalsIgnoreCase("mysql")) {
            String host = plugin.getConfig().getString("database.mysql.host");
            int port = plugin.getConfig().getInt("database.mysql.port");
            String database = plugin.getConfig().getString("database.mysql.database");
            String username = plugin.getConfig().getString("database.mysql.username");
            String password = plugin.getConfig().getString("database.mysql.password");

            config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database);
            config.setUsername(username);
            config.setPassword(password);
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");
            config.addDataSourceProperty("useLocalSessionState", "true");
            config.addDataSourceProperty("rewriteBatchedStatements", "true");
            config.addDataSourceProperty("cacheResultSetMetadata", "true");
            config.addDataSourceProperty("cacheServerConfiguration", "true");
            config.addDataSourceProperty("elideSetAutoCommits", "true");
            config.addDataSourceProperty("maintainTimeStats", "false");
        } else {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }

            config.setJdbcUrl("jdbc:sqlite:" + dataFolder + "/data.db");
            config.setDriverClassName("org.sqlite.JDBC");
        }
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setPoolName("HCCore-Pool");

        dataSource = new HikariDataSource(config);
        plugin.getLogger().info("Database connection pool initialized (" + type + ")");
    }

    private void createTables() throws SQLException {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            if (type.equalsIgnoreCase("mysql")) {
                String playerTable = """
                    CREATE TABLE IF NOT EXISTS player_data (
                        uuid VARCHAR(36) PRIMARY KEY,
                        username VARCHAR(16) NOT NULL,
                        state VARCHAR(20) NOT NULL,
                        death_time BIGINT DEFAULT 0,
                        deathban_expiry BIGINT DEFAULT 0,
                        deathban_type VARCHAR(20) DEFAULT 'NORMAL',
                        spectator_expiry BIGINT DEFAULT 0,
                        death_x DOUBLE DEFAULT 0,
                        death_y DOUBLE DEFAULT 0,
                        death_z DOUBLE DEFAULT 0,
                        death_world VARCHAR(50),
                        deaths INT DEFAULT 0,
                        kills INT DEFAULT 0,
                        last_seen BIGINT,
                        INDEX idx_state (state),
                        INDEX idx_deathban (deathban_expiry)
                    )
                    """;
                stmt.execute(playerTable);

                String beaconTable = """
                    CREATE TABLE IF NOT EXISTS respawn_beacons (
                        id INTEGER PRIMARY KEY AUTO_INCREMENT,
                        world VARCHAR(50) NOT NULL,
                        x DOUBLE NOT NULL,
                        y DOUBLE NOT NULL,
                        z DOUBLE NOT NULL,
                        active BOOLEAN DEFAULT 1,
                        capturer VARCHAR(36),
                        capture_start BIGINT DEFAULT 0,
                        created_at BIGINT NOT NULL,
                        INDEX idx_active (active)
                    )
                    """;
                stmt.execute(beaconTable);
            } else {
                String playerTable = """
                    CREATE TABLE IF NOT EXISTS player_data (
                        uuid VARCHAR(36) PRIMARY KEY,
                        username VARCHAR(16) NOT NULL,
                        state VARCHAR(20) NOT NULL,
                        death_time BIGINT DEFAULT 0,
                        deathban_expiry BIGINT DEFAULT 0,
                        deathban_type VARCHAR(20) DEFAULT 'NORMAL',
                        spectator_expiry BIGINT DEFAULT 0,
                        death_x DOUBLE DEFAULT 0,
                        death_y DOUBLE DEFAULT 0,
                        death_z DOUBLE DEFAULT 0,
                        death_world VARCHAR(50),
                        deaths INT DEFAULT 0,
                        kills INT DEFAULT 0,
                        last_seen BIGINT
                    )
                    """;
                stmt.execute(playerTable);
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_state ON player_data(state)");
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_deathban ON player_data(deathban_expiry)");

                String beaconTable = """
                    CREATE TABLE IF NOT EXISTS respawn_beacons (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        world VARCHAR(50) NOT NULL,
                        x DOUBLE NOT NULL,
                        y DOUBLE NOT NULL,
                        z DOUBLE NOT NULL,
                        active BOOLEAN DEFAULT 1,
                        capturer VARCHAR(36),
                        capture_start BIGINT DEFAULT 0,
                        created_at BIGINT NOT NULL
                    )
                    """;
                stmt.execute(beaconTable);
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_active ON respawn_beacons(active)");
            }
        }
    }
    public CompletableFuture<PlayerData> getPlayerDataAsync(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM player_data WHERE uuid = ?";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, uuid.toString());
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    return new PlayerData(
                            UUID.fromString(rs.getString("uuid")),
                            rs.getString("username"),
                            PlayerState.valueOf(rs.getString("state")),
                            rs.getLong("death_time"),
                            rs.getLong("deathban_expiry"),
                            DeathbanType.valueOf(rs.getString("deathban_type")),
                            rs.getLong("spectator_expiry"),
                            rs.getDouble("death_x"),
                            rs.getDouble("death_y"),
                            rs.getDouble("death_z"),
                            rs.getString("death_world"),
                            rs.getInt("deaths"),
                            rs.getInt("kills"),
                            rs.getLong("last_seen")
                    );
                }
            } catch (SQLException e) {
                plugin.getLogger().severe("Error loading player data for " + uuid + ": " + e.getMessage());
                e.printStackTrace();
            }

            return null;
        });
    }

    public CompletableFuture<Void> savePlayerDataAsync(PlayerData data) {
        return CompletableFuture.runAsync(() -> {
            String sql = type.equalsIgnoreCase("mysql")
                    ? """
                    REPLACE INTO player_data 
                    (uuid, username, state, death_time, deathban_expiry, deathban_type, spectator_expiry, 
                     death_x, death_y, death_z, death_world, deaths, kills, last_seen)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """
                    : """
                    INSERT OR REPLACE INTO player_data 
                    (uuid, username, state, death_time, deathban_expiry, deathban_type, spectator_expiry, 
                     death_x, death_y, death_z, death_world, deaths, kills, last_seen)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, data.getUuid().toString());
                stmt.setString(2, data.getUsername());
                stmt.setString(3, data.getState().name());
                stmt.setLong(4, data.getDeathTime());
                stmt.setLong(5, data.getDeathbanExpiry());
                stmt.setString(6, data.getDeathbanType().name());
                stmt.setLong(7, data.getSpectatorExpiry());
                stmt.setDouble(8, data.getDeathX());
                stmt.setDouble(9, data.getDeathY());
                stmt.setDouble(10, data.getDeathZ());
                stmt.setString(11, data.getDeathWorld());
                stmt.setInt(12, data.getDeaths());
                stmt.setInt(13, data.getKills());
                stmt.setLong(14, data.getLastSeen());
                stmt.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().severe("Error saving player data: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    public CompletableFuture<Void> createPlayerDataAsync(UUID uuid, String username) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT INTO player_data (uuid, username, state, last_seen) VALUES (?, ?, ?, ?)";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, uuid.toString());
                stmt.setString(2, username);
                stmt.setString(3, PlayerState.ALIVE.name());
                stmt.setLong(4, System.currentTimeMillis());
                stmt.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().severe("Error creating player data: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // === SYNCHRONOUS METHODS (for backwards compatibility) ===

    public PlayerData getPlayerData(UUID uuid) {
        try {
            return getPlayerDataAsync(uuid).join();
        } catch (Exception e) {
            plugin.getLogger().severe("Error in sync getPlayerData: " + e.getMessage());
            return null;
        }
    }

    public void savePlayerData(PlayerData data) {
        savePlayerDataAsync(data).join();
    }

    public void createPlayerData(UUID uuid, String username) {
        createPlayerDataAsync(uuid, username).join();
    }


    public CompletableFuture<Integer> createBeaconAsync(Location location) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "INSERT INTO respawn_beacons (world, x, y, z, created_at) VALUES (?, ?, ?, ?, ?)";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, location.getWorld().getName());
                stmt.setDouble(2, location.getX());
                stmt.setDouble(3, location.getY());
                stmt.setDouble(4, location.getZ());
                stmt.setLong(5, System.currentTimeMillis());
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            } catch (SQLException e) {
                plugin.getLogger().severe("Error creating beacon: " + e.getMessage());
                e.printStackTrace();
            }

            return -1;
        });
    }

    public int createBeacon(Location location) {
        return createBeaconAsync(location).join();
    }

    public CompletableFuture<Void> updateBeaconCaptureAsync(int beaconId, UUID capturer, long captureStart) {
        return CompletableFuture.runAsync(() -> {
            String sql = "UPDATE respawn_beacons SET capturer = ?, capture_start = ? WHERE id = ?";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, capturer != null ? capturer.toString() : null);
                stmt.setLong(2, captureStart);
                stmt.setInt(3, beaconId);
                stmt.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().severe("Error updating beacon: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    public void updateBeaconCapture(int beaconId, UUID capturer, long captureStart) {
        updateBeaconCaptureAsync(beaconId, capturer, captureStart).join();
    }

    public CompletableFuture<Void> deactivateBeaconAsync(int beaconId) {
        return CompletableFuture.runAsync(() -> {
            String sql = "UPDATE respawn_beacons SET active = 0 WHERE id = ?";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, beaconId);
                stmt.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().severe("Error deactivating beacon: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    public void deactivateBeacon(int beaconId) {
        deactivateBeaconAsync(beaconId).join();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            plugin.getLogger().info("Database connection pool closed");
        }
    }
}